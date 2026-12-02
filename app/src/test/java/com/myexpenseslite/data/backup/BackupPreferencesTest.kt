package com.myexpenseslite.data.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupPreferencesTest {

    @Test
    fun `automatic backups are enabled by default`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("spendwise_backup", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val preferences = BackupPreferences(context)

        assertTrue(preferences.enabled)
    }

    @Test
    fun `an explicitly disabled setting is respected`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = BackupPreferences(context)
        preferences.enabled = false

        assertFalse(BackupPreferences(context).enabled)
    }
}
