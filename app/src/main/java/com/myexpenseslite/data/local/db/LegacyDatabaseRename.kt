package com.myexpenseslite.data.local.db

import android.content.Context
import java.io.File

/**
 * The project started as "MyExpenses Lite" and stored its database under
 * myexpenses-lite.db. The app is now Spendwise; rename the file before Room
 * opens it so existing installations keep their data.
 */
object LegacyDatabaseRename {
    const val LEGACY_DB_NAME = "myexpenses-lite.db"
    const val CURRENT_DB_NAME = "spendwise.db"

    fun migrate(context: Context): Boolean {
        val legacy = context.getDatabasePath(LEGACY_DB_NAME)
        val current = context.getDatabasePath(CURRENT_DB_NAME)
        if (!legacy.exists() || current.exists()) return false

        current.parentFile?.mkdirs()
        if (!legacy.renameTo(current)) return false

        File(legacy.path + "-wal").takeIf { it.exists() }?.renameTo(File(current.path + "-wal"))
        File(legacy.path + "-shm").takeIf { it.exists() }?.renameTo(File(current.path + "-shm"))
        File(legacy.path + "-journal").takeIf { it.exists() }?.renameTo(File(current.path + "-journal"))
        return true
    }
}
