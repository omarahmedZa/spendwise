package com.myexpenseslite.data.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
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
        val privateFile = File(privateDir, BackupFileNames.fileName(now))
        val privateResult = backupManager.createBackup(privateFile)
        val privateOk = privateResult is BackupResult.Success
        if (privateOk) prunePrivate(privateDir)

        var folderOk = false
        var folderName: String? = null
        var folderMessage: String? = null
        val folderUri = preferences.folderUri
        if (folderUri != null) {
            val folder = runCatching { DocumentFile.fromTreeUri(context, Uri.parse(folderUri)) }.getOrNull()
            if (folder != null) {
                folderName = folder.name
                val document = runCatching {
                    folder.createFile("application/zip", privateFile.name)
                }.getOrNull()
                if (document != null) {
                    val result = backupManager.createBackup(document.uri)
                    folderOk = result is BackupResult.Success
                    if (folderOk) {
                        pruneFolder(folder)
                    } else {
                        folderMessage = (result as? BackupResult.Error)?.message
                    }
                } else {
                    folderMessage = "Could not create a backup file in ${folder.name ?: "the selected folder"}."
                }
            } else {
                folderMessage = "The selected backup folder is no longer available."
            }
        }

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
                    (privateResult as? BackupResult.Error)?.message?.let { append(" $it") }
                }
                else -> {
                    append("Backup failed.")
                    (privateResult as? BackupResult.Error)?.message?.let { append(" $it") }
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

    private fun prunePrivate(directory: File) {
        val files = directory.listFiles() ?: return
        val names = files.map { it.name }
        BackupRetention.namesToDelete(names, preferences.retention).forEach { name ->
            File(directory, name).delete()
        }
    }

    private fun pruneFolder(folder: DocumentFile) {
        val files = folder.listFiles()
        val names = files.map { it.name.orEmpty() }
        BackupRetention.namesToDelete(names, preferences.retention).forEach { name ->
            files.firstOrNull { it.name == name }?.delete()
        }
    }
}
