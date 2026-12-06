package com.myexpenseslite

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.preferences.LauncherIconManager
import com.myexpenseslite.ui.theme.ThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LauncherIconTest {

    @Test
    fun `launcher alias resolves a main activity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(context.packageName)

        val activities = context.packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_DISABLED_COMPONENTS,
        )

        assertTrue(
            activities.any {
                it.activityInfo.name == "${context.packageName}.MainActivityTeal"
            },
        )
    }

    @Test
    fun `ensureEnabled adds the target alias without disabling the running one`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = LauncherIconManager(context)
        val teal = ComponentName(context.packageName, "${context.packageName}.MainActivityTeal")
        val ocean = ComponentName(context.packageName, "${context.packageName}.MainActivityOcean")

        manager.apply(ThemePalette.TEAL)
        manager.ensureEnabled(ThemePalette.OCEAN)

        assertEquals(
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            context.packageManager.getComponentEnabledSetting(ocean),
        )
        assertEquals(
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            context.packageManager.getComponentEnabledSetting(teal),
        )

        manager.apply(ThemePalette.TEAL)
    }

    @Test
    fun `switching palette enables the matching launcher alias`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = LauncherIconManager(context)
        val ocean = ComponentName(context.packageName, "${context.packageName}.MainActivityOcean")
        val teal = ComponentName(context.packageName, "${context.packageName}.MainActivityTeal")

        manager.apply(ThemePalette.OCEAN)

        assertEquals(
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            context.packageManager.getComponentEnabledSetting(ocean),
        )
        assertEquals(
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            context.packageManager.getComponentEnabledSetting(teal),
        )

        manager.apply(ThemePalette.TEAL)
    }
}
