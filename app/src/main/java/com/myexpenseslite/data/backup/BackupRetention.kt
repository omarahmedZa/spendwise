package com.myexpenseslite.data.backup

object BackupRetention {

    const val FILE_PREFIX = "spendwise-backup-"
    const val FILE_SUFFIX = ".zip"

    fun namesToDelete(names: List<String>, keep: Int): List<String> =
        names
            .filter { it.startsWith(FILE_PREFIX) && it.endsWith(FILE_SUFFIX) }
            .sorted()
            .dropLast(keep.coerceAtLeast(0))
}
