package com.myexpenseslite.data.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BackupRunResult(
    val message: String,
    val failed: Boolean,
    val privateOnly: Boolean,
)

@Singleton
class BackupRunner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupManager: BackupManager,
    private val preferences: BackupPreferences,
) {

    suspend fun run(now: ZonedDateTime = ZonedDateTime.now()): BackupRunResult = withContext(Dispatchers.IO) {
        val privateDir = BackupFileNames.privateDirectory(context.filesDir)
        cleanupPartialFiles(privateDir)
        val finalName = BackupFileNames.fileName(now)
        val finalPrivate = File(privateDir, finalName)
        val tempPrivate = File(privateDir, "$finalName-${System.nanoTime()}.part")
        var privateFailure: String? = null

        val privateOk = try {
            when (val result = backupManager.createBackup(tempPrivate)) {
                BackupResult.Success -> runCatching {
                    Files.move(
                        tempPrivate.toPath(),
                        finalPrivate.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                    )
                    true
                }.getOrElse {
                    privateFailure = "Could not finalize the app backup file."
                    false
                }
                is BackupResult.Error -> {
                    privateFailure = result.message
                    false
                }
            }
        } finally {
            if (tempPrivate.exists()) tempPrivate.delete()
        }
        if (privateOk) prunePrivate(privateDir)

        var folderOk = false
        var folderName: String? = null
        var folderMessage: String? = null
        var tempDocument: DocumentFile? = null
        val folderUri = preferences.folderUri
        if (folderUri != null) {
            try {
                val folder = runCatching { DocumentFile.fromTreeUri(context, Uri.parse(folderUri)) }.getOrNull()
                if (folder != null) {
                    folderName = folder.name
                    cleanupPartialFiles(folder)
                    val document = runCatching {
                        folder.createFile("application/zip", "$finalName-${System.nanoTime()}.part")
                    }.getOrNull()
                    tempDocument = document
                    if (document != null) {
                        when (val result = backupManager.createBackup(document.uri)) {
                            BackupResult.Success -> {
                                val renamed = runCatching { document.renameTo(finalName) }.getOrDefault(false)
                                if (renamed) {
                                    folderOk = true
                                    tempDocument = null
                                } else {
                                    folderMessage = "Could not finalize the backup file in ${folder.name ?: "the selected folder"}."
                                }
                            }
                            is BackupResult.Error -> folderMessage = result.message
                        }
                    } else {
                        folderMessage = "Could not create a backup file in ${folder.name ?: "the selected folder"}."
                    }
                } else {
                    folderMessage = "The selected backup folder is no longer available."
                }
            } catch (t: Throwable) {
                folderMessage = "Folder backup failed: ${t.message ?: "unexpected error"}"
            } finally {
                if (tempDocument?.exists() == true) tempDocument.delete()
            }
        }
        if (folderOk) folderUri?.let { pruneFolder(it) }

        val message = buildString {
            when {
                privateOk && folderOk -> {
                    append("Backed up to app storage")
                    folderName?.let { append(" and $it") }
                    append(".")
                }
                privateOk -> {
                    append("Backed up to app storage only.")
                    folderMessage?.let { append(" $it") }
                }
                folderOk -> {
                    append("Backed up to ${folderName ?: "the selected folder"} only.")
                    privateFailure?.let { append(" $it") }
                }
                else -> {
                    append("Backup failed.")
                    privateFailure?.let { append(" $it") }
                    folderMessage?.let { append(" $it") }
                }
            }
        }

        val failed = !privateOk && !folderOk
        preferences.recordResult(
            atMillis = now.toInstant().toEpochMilli(),
            message = message,
            failed = failed,
            privateOnly = privateOk && !folderOk,
        )
        BackupRunResult(
            message = message,
            failed = failed,
            privateOnly = privateOk && !folderOk,
        )
    }

    private fun cleanupPartialFiles(directory: File) {
        val cutoff = System.currentTimeMillis() - PARTIAL_MAX_AGE_MILLIS
        directory.listFiles()
            ?.filter {
                it.name.startsWith(BackupRetention.FILE_PREFIX) &&
                    it.name.endsWith(PARTIAL_SUFFIX) &&
                    it.lastModified() in 1 until cutoff
            }
            ?.forEach { it.delete() }
    }

    private fun cleanupPartialFiles(folder: DocumentFile) {
        val cutoff = System.currentTimeMillis() - PARTIAL_MAX_AGE_MILLIS
        folder.listFiles()
            .filter {
                it.name?.startsWith(BackupRetention.FILE_PREFIX) == true &&
                    it.name?.endsWith(PARTIAL_SUFFIX) == true &&
                    it.lastModified() in 1 until cutoff
            }
            .forEach { it.delete() }
    }

    private fun prunePrivate(directory: File) {
        val files = directory.listFiles() ?: return
        val names = files.map { it.name }
        BackupRetention.namesToDelete(names, preferences.retention).forEach { name ->
            File(directory, name).delete()
        }
    }

    private fun pruneFolder(folderUri: String) {
        val folder = runCatching { DocumentFile.fromTreeUri(context, Uri.parse(folderUri)) }.getOrNull() ?: return
        val files = folder.listFiles()
        val names = files.map { it.name.orEmpty() }
        BackupRetention.namesToDelete(names, preferences.retention).forEach { name ->
            files.firstOrNull { it.name == name }?.delete()
        }
    }

    private companion object {
        const val PARTIAL_SUFFIX = ".part"
        const val PARTIAL_MAX_AGE_MILLIS = 60 * 60 * 1000L
    }
}
