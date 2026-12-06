package com.myexpenseslite.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.room.RoomDatabase
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.local.db.MIGRATION_1_2
import com.myexpenseslite.data.local.db.MIGRATION_2_3
import com.myexpenseslite.data.local.db.MIGRATION_3_4
import com.myexpenseslite.data.local.db.MIGRATION_4_5
import com.myexpenseslite.data.local.db.MIGRATION_5_6
import com.myexpenseslite.data.local.db.MIGRATION_6_7
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.CurrencyCatalog
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(
    private val context: Context,
    private val database: RoomDatabase,
    private val preferences: UserPreferencesRepository,
    private val dbName: String = "spendwise.db",
) {

    fun createBackup(outputUri: Uri): BackupResult {
        return try {
            val stream = context.contentResolver.openOutputStream(outputUri)
                ?: return BackupResult.Error("Unable to open backup destination.")
            stream.use { createBackupToStream(it) }
        } catch (t: Throwable) {
            BackupResult.Error(userMessage("Failed to create backup", t))
        }
    }

    fun createBackup(file: File): BackupResult {
        return try {
            file.parentFile?.mkdirs()
            FileOutputStream(file).use { createBackupToStream(it) }
        } catch (t: Throwable) {
            BackupResult.Error(userMessage("Failed to create backup", t))
        }
    }

    fun restoreBackup(file: File): BackupResult = restoreBackup(Uri.fromFile(file))

    private fun createBackupToStream(output: OutputStream): BackupResult {
        checkpoint()
        val dbFile = context.getDatabasePath(dbName)
        if (!dbFile.exists()) {
            return BackupResult.Error("Database file not found.")
        }
        val sqlite = database.openHelper.writableDatabase
        val locked = runCatching {
            // Hold a write transaction while copying so no other writer can
            // commit between the DB and WAL reads.
            sqlite.beginTransactionNonExclusive()
        }.isSuccess
        if (!locked) {
            return BackupResult.Error("Database is busy. Try the backup again.")
        }
        return try {
            val metadata = BackupMetadata(
                schemaVersion = sqlite.version,
                exportedAt = Instant.now().toString(),
                currencyCode = preferences.getCurrencyCode(),
            )
            ZipOutputStream(BufferedOutputStream(output)).use { zip ->
                zip.putNextEntry(ZipEntry(METADATA_ENTRY))
                zip.write(encodeMetadata(metadata).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                writeFileEntry(zip, DB_ENTRY, dbFile)
                writeOptionalFileEntry(zip, DB_WAL_ENTRY, File(dbFile.path + "-wal"))
                writeOptionalFileEntry(zip, DB_SHM_ENTRY, File(dbFile.path + "-shm"))
            }
            sqlite.setTransactionSuccessful()
            BackupResult.Success
        } finally {
            sqlite.endTransaction()
        }
    }

    fun restoreBackup(inputUri: Uri): BackupResult {
        var currentBackups: DbFiles? = null
        return try {
            val extracted = extractBackup(inputUri)
                ?: return BackupResult.Error("Unable to open backup file.")
            val metadata = extracted.metadata
                ?: return BackupResult.Error("Backup metadata is missing or invalid.")
            val dbBytes = extracted.databaseBytes
                ?: return BackupResult.Error("Backup database is missing.")

            val supportedVersion = database.openHelper.readableDatabase.version
            if (metadata.schemaVersion > supportedVersion) {
                return BackupResult.Error(
                    "Unsupported backup schema version ${metadata.schemaVersion}. " +
                        "This backup was created by a newer app version (supported: $supportedVersion)."
                )
            }
            validateDatabase(extracted, supportedVersion)?.let { problem ->
                return BackupResult.Error("Backup database is invalid: $problem")
            }
            val requestedCurrency = metadata.currencyCode?.takeIf { it.isNotBlank() }
            val adoptedCurrency = requestedCurrency?.let { raw ->
                runCatching { CurrencyCatalog.get(raw.trim().uppercase()) }.getOrNull()
            }
            if (requestedCurrency != null && adoptedCurrency == null) {
                return BackupResult.Error(
                    "Backup uses an unsupported currency code (${requestedCurrency.trim()}).",
                )
            }

            val dbFile = context.getDatabasePath(dbName)
            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            dbFile.parentFile?.mkdirs()

            checkpoint()
            currentBackups = backupCurrentFiles(dbFile, walFile, shmFile, preferences.getCurrencyCode())
            try {
                database.close()
            } finally {
                RestoreRestartState.markRestartRequired()
            }

            val previousCurrency = preferences.getCurrencyCode()
            try {
                writeRestoreFiles(dbFile, walFile, shmFile, extracted)
                // The backup owns the currency of the amounts it contains. Adopt it before
                // the restored DB is used so nothing is silently reinterpreted.
                adoptedCurrency?.let { preferences.setCurrencyCode(it.code) }
                // Keep .before-restore copies until the restored DB has opened successfully
                // on the next launch. cleanupRestoreBackups() removes them there.
                BackupResult.Success
            } catch (t: Throwable) {
                runCatching { preferences.setCurrencyCode(previousCurrency) }
                val rollbackError = runCatching { rollbackRestore(dbFile, walFile, shmFile, currentBackups) }.exceptionOrNull()
                val rollbackMsg = if (rollbackError == null) {
                    "Previous database files were restored."
                } else {
                    "Rollback also failed: ${rollbackError.message ?: "unexpected error"}."
                }
                BackupResult.Error(
                    userMessage("Failed to restore backup", t) + " " + rollbackMsg +
                        " Restart the app before using any data."
                )
            }
        } catch (t: Throwable) {
            if (currentBackups != null) {
                runCatching {
                    val dbFile = context.getDatabasePath(dbName)
                    rollbackRestore(dbFile, File(dbFile.path + "-wal"), File(dbFile.path + "-shm"), currentBackups)
                }
            }
            val restartMsg = if (RestoreRestartState.isRestartRequired()) {
                " Restart the app before using any data."
            } else {
                ""
            }
            BackupResult.Error(userMessage("Failed to restore backup", t) + restartMsg)
        }
    }

    /**
     * Opens the restored database (including its WAL) with the production Room migrations in a
     * throwaway location. This validates the schema, Room identity hash, migrations, and
     * integrity before the live database is touched.
     */
    private fun validateDatabase(extracted: ExtractedBackup, supportedVersion: Int): String? {
        val bytes = extracted.databaseBytes ?: return "the database entry is missing"
        if (bytes.size < SQLITE_HEADER.size || !bytes.copyOfRange(0, SQLITE_HEADER.size).contentEquals(SQLITE_HEADER)) {
            return "the file is not a SQLite database"
        }
        val name = "restore-validate-${System.nanoTime()}.db"
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        var validationDb: AppDatabase? = null
        var problem: String? = null
        try {
            file.writeBytes(bytes)
            extracted.walBytes?.let { File(file.path + "-wal").writeBytes(it) }
            extracted.shmBytes?.let { File(file.path + "-shm").writeBytes(it) }
            val inspection = runCatching {
                SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { sqlite ->
                    val version = sqlite.version
                    if (version < 1) return@use "the database has no schema version"
                    val tables = sqlite.rawQuery(
                        "SELECT name FROM sqlite_master WHERE type='table'",
                        null,
                    ).use { cursor ->
                        buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
                    }
                    when {
                        "room_master_table" !in tables -> "the database is not a Spendwise Room database"
                        "accounts" !in tables -> "the database is missing the accounts table"
                        else -> null
                    }
                }
            }.getOrElse { "the database is unreadable: ${it.message ?: "unknown error"}" }
            if (inspection != null) return inspection
            validationDb = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                )
                .allowMainThreadQueries()
                .build()
            val sqlite = validationDb.openHelper.writableDatabase
            if (sqlite.version != supportedVersion) {
                problem = "schema version ${sqlite.version} does not match the expected $supportedVersion"
            } else {
                val integrity = sqlite.query("PRAGMA integrity_check").use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else "no result"
                }
                if (integrity != "ok") problem = "integrity check failed: $integrity"
            }
        } catch (t: Throwable) {
            problem = t.message?.takeIf { it.isNotBlank() } ?: "Room could not open the database"
        } finally {
            runCatching { validationDb?.close() }
            context.deleteDatabase(name)
        }
        return problem
    }

    /** Removes restore working/rollback copies once the app has launched on the restored data. */
    fun cleanupRestoreBackups() {
        val dbFile = context.getDatabasePath(dbName)
        // Consume the marker first. If cleanup is interrupted, a later maintenance failure must
        // not roll back data that has already been accepted and used.
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX).toPath())
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX + ".tmp").toPath())
        listOf(dbFile, File(dbFile.path + "-wal"), File(dbFile.path + "-shm")).forEach { file ->
            Files.deleteIfExists(File(file.path + RESTORE_BACKUP_SUFFIX).toPath())
            Files.deleteIfExists(File(file.path + RESTORE_BACKUP_SUFFIX + ".tmp").toPath())
            Files.deleteIfExists(File(file.path + RESTORE_NEW_SUFFIX).toPath())
            Files.deleteIfExists(File(file.path + RESTORE_ROLLBACK_NEW_SUFFIX).toPath())
        }
    }

    fun hasPendingRollback(): Boolean {
        val dbFile = context.getDatabasePath(dbName)
        return File(dbFile.path + RESTORE_MARKER_SUFFIX).exists() &&
            File(dbFile.path + RESTORE_BACKUP_SUFFIX).exists()
    }

    /**
     * Restores the pre-restore database after a failed first launch on the restored data.
     * Only runs when the snapshot marker and a valid main DB copy exist. Returns true when the
     * database files were replaced; cleanup failures do not undo a successful rollback.
     */
    fun rollbackLastRestore(): Boolean {
        val dbFile = context.getDatabasePath(dbName)
        val walFile = File(dbFile.path + "-wal")
        val shmFile = File(dbFile.path + "-shm")
        val dbBackup = File(dbFile.path + RESTORE_BACKUP_SUFFIX)
        val walBackup = File(dbFile.path + "-wal" + RESTORE_BACKUP_SUFFIX)
        val shmBackup = File(dbFile.path + "-shm" + RESTORE_BACKUP_SUFFIX)
        val marker = File(dbFile.path + RESTORE_MARKER_SUFFIX)
        if (!dbBackup.exists() || !marker.exists()) return false
        if (!isValidSnapshot(dbBackup, walBackup, shmBackup)) return false
        runCatching { database.close() }
        val stagedMain = File(dbFile.path + RESTORE_ROLLBACK_NEW_SUFFIX)
        val stagedWal = File(walFile.path + RESTORE_ROLLBACK_NEW_SUFFIX)
        val stagedShm = File(shmFile.path + RESTORE_ROLLBACK_NEW_SUFFIX)
        val restored = runCatching {
            stageSnapshot(dbBackup, stagedMain)
            if (walBackup.exists()) stageSnapshot(walBackup, stagedWal)
            if (shmBackup.exists()) stageSnapshot(shmBackup, stagedShm)
            // Move sidecars first, main last. The marker remains until all moves succeed.
            if (stagedWal.exists()) moveAtomically(stagedWal, walFile) else Files.deleteIfExists(walFile.toPath())
            if (stagedShm.exists()) moveAtomically(stagedShm, shmFile) else Files.deleteIfExists(shmFile.toPath())
            moveAtomically(stagedMain, dbFile)
            true
        }.getOrDefault(false)
        listOf(stagedMain, stagedWal, stagedShm).forEach { runCatching { Files.deleteIfExists(it.toPath()) } }
        if (!restored) return false
        runCatching {
            val currency = marker.readText()
                .lineSequence()
                .firstOrNull { it.startsWith("currency=") }
                ?.removePrefix("currency=")
                ?.trim()
            if (!currency.isNullOrBlank()) preferences.setCurrencyCode(currency)
        }
        // Consume the marker first; cleanup is best-effort and must not undo the rollback.
        runCatching { cleanupRestoreBackups() }
        return true
    }

    private fun stageSnapshot(source: File, target: File) {
        Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        FileOutputStream(target, true).use { it.fd.sync() }
    }

    private fun isValidSnapshot(dbFile: File, walFile: File, shmFile: File): Boolean {
        val temp = File.createTempFile("restore-check-", ".db", context.cacheDir)
        return try {
            val header = ByteArray(SQLITE_HEADER.size)
            val read = dbFile.inputStream().use { it.read(header) }
            if (read != header.size || !header.contentEquals(SQLITE_HEADER)) return false
            temp.writeBytes(dbFile.readBytes())
            if (walFile.exists()) Files.copy(walFile.toPath(), File(temp.path + "-wal").toPath(), StandardCopyOption.REPLACE_EXISTING)
            if (shmFile.exists()) Files.copy(shmFile.toPath(), File(temp.path + "-shm").toPath(), StandardCopyOption.REPLACE_EXISTING)
            SQLiteDatabase.openDatabase(temp.path, null, SQLiteDatabase.OPEN_READONLY).use { sqlite ->
                if (sqlite.version < 1) return false
                val integrity = sqlite.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else "no result"
                }
                if (integrity != "ok") return false
                sqlite.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='room_master_table'",
                    null,
                ).use { cursor -> cursor.moveToFirst() }
            }
        } catch (_: Throwable) {
            false
        } finally {
            Files.deleteIfExists(temp.toPath())
            Files.deleteIfExists(File(temp.path + "-wal").toPath())
            Files.deleteIfExists(File(temp.path + "-shm").toPath())
        }
    }

    private fun checkpoint() {
        try {
            val db = database.openHelper.writableDatabase
            db.query("PRAGMA wal_checkpoint(FULL)").close()
        } catch (_: Throwable) {
            // Best effort; backup/restore still attempts file copy.
        }
    }

    private fun writeFileEntry(zip: ZipOutputStream, name: String, file: File) {
        zip.putNextEntry(ZipEntry(name))
        FileInputStream(file).use { input -> input.copyTo(zip) }
        zip.closeEntry()
    }

    private fun writeOptionalFileEntry(zip: ZipOutputStream, name: String, file: File) {
        if (file.exists()) writeFileEntry(zip, name, file)
    }

    private fun extractBackup(inputUri: Uri): ExtractedBackup? {
        context.contentResolver.openInputStream(inputUri)?.use { rawIn ->
            ZipInputStream(BufferedInputStream(rawIn)).use { zip ->
                var metadata: BackupMetadata? = null
                var dbBytes: ByteArray? = null
                var walBytes: ByteArray? = null
                var shmBytes: ByteArray? = null
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        when (entry.name) {
                            METADATA_ENTRY -> metadata = decodeMetadata(zip.readBytes().toString(Charsets.UTF_8))
                            DB_ENTRY -> dbBytes = zip.readBytes()
                            DB_WAL_ENTRY -> walBytes = zip.readBytes()
                            DB_SHM_ENTRY -> shmBytes = zip.readBytes()
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                return ExtractedBackup(metadata, dbBytes, walBytes, shmBytes)
            }
        }
        return null
    }

    private fun encodeMetadata(metadata: BackupMetadata): String {
        val exportedAt = metadata.exportedAt
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        val currency = metadata.currencyCode
            ?.replace("\\", "\\\\")
            ?.replace("\"", "\\\"")
            ?.takeIf { it.isNotBlank() }
        val currencyField = currency?.let { ""","currencyCode":"$it"""" }.orEmpty()
        return """{"schemaVersion":${metadata.schemaVersion},"exportedAt":"$exportedAt"$currencyField}"""
    }

    private fun decodeMetadata(json: String): BackupMetadata? {
        return try {
            val version = Regex("\"schemaVersion\"\\s*:\\s*(\\d+)").find(json)?.groupValues?.get(1)?.toIntOrNull()
                ?: return null
            val exportedAt = Regex("\"exportedAt\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"")
                .find(json)?.groupValues?.get(1)
                ?.replace("\\\"", "\"")
                ?.replace("\\\\", "\\")
                ?: return null
            val currencyCode = Regex("\"currencyCode\"\\s*:\\s*\"([^\"]*)\"")
                .find(json)?.groupValues?.get(1)
                ?.takeIf { it.isNotBlank() }
            BackupMetadata(schemaVersion = version, exportedAt = exportedAt, currencyCode = currencyCode)
        } catch (_: Throwable) {
            null
        }
    }

    private fun userMessage(prefix: String, t: Throwable): String {
        val detail = t.message?.takeIf { it.isNotBlank() } ?: "Unexpected error."
        return "$prefix: $detail"
    }

    private fun backupCurrentFiles(
        dbFile: File,
        walFile: File,
        shmFile: File,
        previousCurrency: String,
    ): DbFiles {
        val created = mutableListOf<File>()
        return try {
            deleteRollbackSnapshotFiles()
            val db = snapshotFile(dbFile)?.also(created::add)
            val wal = snapshotFile(walFile)?.also(created::add)
            val shm = snapshotFile(shmFile)?.also(created::add)
            writeRollbackMarker(previousCurrency)
            DbFiles(db = db, wal = wal, shm = shm)
        } catch (t: Throwable) {
            created.forEach { runCatching { Files.deleteIfExists(it.toPath()) } }
            runCatching { deleteRollbackMarker() }
            throw t
        }
    }

    private fun deleteRollbackSnapshotFiles() {
        val dbFile = context.getDatabasePath(dbName)
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX).toPath())
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX + ".tmp").toPath())
        listOf(dbFile, File(dbFile.path + "-wal"), File(dbFile.path + "-shm")).forEach { file ->
            Files.deleteIfExists(File(file.path + RESTORE_BACKUP_SUFFIX).toPath())
            Files.deleteIfExists(File(file.path + RESTORE_BACKUP_SUFFIX + ".tmp").toPath())
        }
    }

    private fun snapshotFile(file: File): File? {
        if (!file.exists()) return null
        val backup = File(file.path + RESTORE_BACKUP_SUFFIX)
        val temp = File(file.path + RESTORE_BACKUP_SUFFIX + ".tmp")
        Files.copy(file.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING)
        FileOutputStream(temp, true).use { it.fd.sync() }
        moveAtomically(temp, backup)
        return backup
    }

    private fun writeRollbackMarker(currency: String) {
        val dbFile = context.getDatabasePath(dbName)
        val marker = File(dbFile.path + RESTORE_MARKER_SUFFIX)
        val temp = File(dbFile.path + RESTORE_MARKER_SUFFIX + ".tmp")
        FileOutputStream(temp).use { output ->
            output.write("currency=$currency\n".toByteArray(Charsets.UTF_8))
            output.fd.sync()
        }
        moveAtomically(temp, marker)
    }

    private fun deleteRollbackMarker() {
        val dbFile = context.getDatabasePath(dbName)
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX).toPath())
        Files.deleteIfExists(File(dbFile.path + RESTORE_MARKER_SUFFIX + ".tmp").toPath())
    }

    private fun moveAtomically(source: File, target: File) {
        try {
            Files.move(
                source.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun writeRestoreFiles(
        dbFile: File,
        walFile: File,
        shmFile: File,
        extracted: ExtractedBackup,
    ) {
        val dbBytes = extracted.databaseBytes ?: throw IOException("Backup database is missing.")
        writeFileAtomically(dbFile, dbBytes)
        writeOptionalOrDelete(walFile, extracted.walBytes)
        writeOptionalOrDelete(shmFile, extracted.shmBytes)
    }

    private fun writeOptionalOrDelete(target: File, bytes: ByteArray?) {
        if (bytes != null) {
            writeFileAtomically(target, bytes)
        } else {
            Files.deleteIfExists(target.toPath())
            Files.deleteIfExists(File(target.path + RESTORE_NEW_SUFFIX).toPath())
        }
    }

    private fun writeFileAtomically(target: File, bytes: ByteArray) {
        val tmp = File(target.path + RESTORE_NEW_SUFFIX)
        tmp.parentFile?.mkdirs()
        try {
            FileOutputStream(tmp).use { output ->
                output.write(bytes)
                output.fd.sync()
            }
            try {
                Files.move(
                    tmp.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } catch (t: Throwable) {
            Files.deleteIfExists(tmp.toPath())
            throw t
        }
    }

    private fun rollbackRestore(dbFile: File, walFile: File, shmFile: File, backups: DbFiles) {
        restoreBackupFile(dbFile, backups.db)
        restoreBackupFile(walFile, backups.wal)
        restoreBackupFile(shmFile, backups.shm)
        cleanupRestoreNewFiles(dbFile, walFile, shmFile)
    }

    private fun cleanupRestoreNewFiles(dbFile: File, walFile: File, shmFile: File) {
        listOf(dbFile, walFile, shmFile).forEach { file ->
            Files.deleteIfExists(File(file.path + RESTORE_NEW_SUFFIX).toPath())
        }
    }

    private fun restoreBackupFile(target: File, backup: File?) {
        if (backup != null && backup.exists()) {
            Files.copy(backup.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } else {
            Files.deleteIfExists(target.toPath())
        }
    }

    private data class DbFiles(
        val db: File?,
        val wal: File?,
        val shm: File?,
    )

    private data class ExtractedBackup(
        val metadata: BackupMetadata?,
        val databaseBytes: ByteArray?,
        val walBytes: ByteArray?,
        val shmBytes: ByteArray?,
    )

    companion object {
        private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.UTF_8)

        const val METADATA_ENTRY = "metadata.json"
        const val DB_ENTRY = "database.db"
        const val DB_WAL_ENTRY = "database.db-wal"
        const val DB_SHM_ENTRY = "database.db-shm"
        private const val RESTORE_BACKUP_SUFFIX = ".before-restore"
        private const val RESTORE_MARKER_SUFFIX = ".before-restore.ok"
        private const val RESTORE_ROLLBACK_NEW_SUFFIX = ".rollback-new"
        private const val RESTORE_NEW_SUFFIX = ".restore-new"
    }
}
