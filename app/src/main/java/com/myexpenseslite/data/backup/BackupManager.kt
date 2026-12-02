package com.myexpenseslite.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.RoomDatabase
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
    private val dbName: String = "myexpenses-lite.db",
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

            val dbFile = context.getDatabasePath(dbName)
            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            dbFile.parentFile?.mkdirs()

            checkpoint()
            currentBackups = backupCurrentFiles(dbFile, walFile, shmFile)
            try {
                database.close()
            } finally {
                RestoreRestartState.markRestartRequired()
            }

            try {
                writeRestoreFiles(dbFile, walFile, shmFile, extracted)
                cleanupBackupFiles(currentBackups)
                BackupResult.Success
            } catch (t: Throwable) {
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
        return """{"schemaVersion":${metadata.schemaVersion},"exportedAt":"$exportedAt"}"""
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
            BackupMetadata(schemaVersion = version, exportedAt = exportedAt)
        } catch (_: Throwable) {
            null
        }
    }

    private fun userMessage(prefix: String, t: Throwable): String {
        val detail = t.message?.takeIf { it.isNotBlank() } ?: "Unexpected error."
        return "$prefix: $detail"
    }

    private fun backupCurrentFiles(dbFile: File, walFile: File, shmFile: File): DbFiles {
        return DbFiles(
            db = backupFile(dbFile),
            wal = backupFile(walFile),
            shm = backupFile(shmFile),
        )
    }

    private fun backupFile(file: File): File? {
        if (!file.exists()) return null
        val backup = File(file.path + RESTORE_BACKUP_SUFFIX)
        Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING)
        return backup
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

    private fun cleanupBackupFiles(backups: DbFiles) {
        listOfNotNull(backups.db, backups.wal, backups.shm).forEach { file ->
            Files.deleteIfExists(file.toPath())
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
        const val METADATA_ENTRY = "metadata.json"
        const val DB_ENTRY = "database.db"
        const val DB_WAL_ENTRY = "database.db-wal"
        const val DB_SHM_ENTRY = "database.db-shm"
        private const val RESTORE_BACKUP_SUFFIX = ".before-restore"
        private const val RESTORE_NEW_SUFFIX = ".restore-new"
    }
}
