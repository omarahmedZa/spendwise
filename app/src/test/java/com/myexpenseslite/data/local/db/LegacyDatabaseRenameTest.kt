package com.myexpenseslite.data.local.db

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LegacyDatabaseRenameTest {

    @Test
    fun `renames the legacy database and its sidecar files`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getDatabasePath(LegacyDatabaseRename.LEGACY_DB_NAME)
        val current = context.getDatabasePath(LegacyDatabaseRename.CURRENT_DB_NAME)
        legacy.parentFile?.mkdirs()
        current.delete()
        legacy.writeText("legacy-db")
        File(legacy.path + "-wal").writeText("legacy-wal")
        File(legacy.path + "-shm").writeText("legacy-shm")

        assertTrue(LegacyDatabaseRename.migrate(context))

        assertFalse(legacy.exists())
        assertTrue(current.exists())
        assertTrue(File(current.path + "-wal").exists())
        assertTrue(File(current.path + "-shm").exists())

        current.delete()
        File(current.path + "-wal").delete()
        File(current.path + "-shm").delete()
    }

    @Test
    fun `does not touch an existing current database`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getDatabasePath(LegacyDatabaseRename.LEGACY_DB_NAME)
        val current = context.getDatabasePath(LegacyDatabaseRename.CURRENT_DB_NAME)
        legacy.parentFile?.mkdirs()
        legacy.writeText("legacy-db")
        current.writeText("current-db")

        assertFalse(LegacyDatabaseRename.migrate(context))
        assertTrue(legacy.exists())
        assertTrue(current.exists())

        legacy.delete()
        current.delete()
    }
}
