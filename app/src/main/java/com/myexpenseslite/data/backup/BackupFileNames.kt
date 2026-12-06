package com.myexpenseslite.data.backup

import java.io.File
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object BackupFileNames {
    private val Stamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

    fun fileName(now: ZonedDateTime): String =
        "${BackupRetention.FILE_PREFIX}${now.format(Stamp)}${BackupRetention.FILE_SUFFIX}"

    fun privateDirectory(root: File): File = File(root, "backups")

    fun latestPrivateBackup(root: File): File? =
        privateDirectory(root)
            .listFiles()
            ?.filter { it.isFile && it.name.startsWith(BackupRetention.FILE_PREFIX) && it.name.endsWith(BackupRetention.FILE_SUFFIX) }
            ?.maxByOrNull { it.name }
}
