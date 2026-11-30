package com.myexpenseslite.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.RoomDatabase
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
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
            checkpoint()
            val dbFile = context.getDatabasePath(dbName)
            if (!dbFile.exists()) {
                return BackupResult.Error("Database file not found.")
            }
            val metadata = BackupMetadata(
                schemaVersion = database.openHelper.readableDatabase.version,
                exportedAt = Instant.now().toString(),
            )
            context.contentResolver.openOutputStream(outputUri)?.use { rawOut ->
                ZipOutputStream(BufferedOutputStream(rawOut)).use { zip ->
                    zip.putNextEntry(ZipEntry(METADATA_ENTRY))
                    zip.write(encodeMetadata(metadata).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    writeFileEntry(zip, DB_ENTRY, dbFile)
                    writeOptionalFileEntry(zip, DB_WAL_ENTRY, File(dbFile.path + "-wal"))
                    writeOptionalFileEntry(zip, DB_SHM_ENTRY, File(dbFile.path + "-shm"))
                }
            } ?: return BackupResult.Error("Unable to open backup destination.")
            BackupResult.Success
        } catch (t: Throwable) {
            BackupResult.Error(userMessage("Failed to create backup", t))
        }
    }

    fun restoreBackup(inputUri: Uri): BackupResult {
        return try {
            val extracted = extractBackup(inputUri)
                ?: return BackupResult.Error("Unable to open backup file.")
            val metadata = extracted.metadata
                ?: return BackupResult.Error("Backup metadata is missing or invalid.")
            val dbBytes = extracted.databaseBytes
                ?: return BackupResult.Error("Backup database is missing.")

            val supportedVersion = database.openHelper.readableDatabase.version
            if (metadata.schemaVersion != supportedVersion) {
                return BackupResult.Error(
                    "Unsupported backup schema version ${metadata.schemaVersion}. Expected $supportedVersion."
                )
            }

            checkpoint()
            database.close()

            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()
            FileOutputStream(dbFile).use { it.write(dbBytes) }

            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            if (extracted.walBytes != null) {
                FileOutputStream(walFile).use { it.write(extracted.walBytes) }
            } else {
                walFile.delete()
            }
            if (extracted.shmBytes != null) {
                FileOutputStream(shmFile).use { it.write(extracted.shmBytes) }
            } else {
                shmFile.delete()
            }

            BackupResult.Success
        } catch (t: Throwable) {
            BackupResult.Error(userMessage("Failed to restore backup", t))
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
    }
}
