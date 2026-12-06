package com.myexpenseslite.data.preferences

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.myexpenseslite.ui.theme.ThemePalette
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LauncherIconManager @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val packageName = context.packageName
    private val packageManager = context.packageManager

    private val aliases = mapOf(
        ThemePalette.TEAL to ComponentName(packageName, "$packageName.MainActivityTeal"),
        ThemePalette.OCEAN to ComponentName(packageName, "$packageName.MainActivityOcean"),
        ThemePalette.INDIGO to ComponentName(packageName, "$packageName.MainActivityIndigo"),
        ThemePalette.VIOLET to ComponentName(packageName, "$packageName.MainActivityViolet"),
        ThemePalette.AMBER to ComponentName(packageName, "$packageName.MainActivityAmber"),
        ThemePalette.ROSE to ComponentName(packageName, "$packageName.MainActivityRose"),
    )

    fun launchComponent(palette: ThemePalette): ComponentName? = aliases[palette]

    /** Enables the target alias without disabling the alias that launched the current task. */
    fun ensureEnabled(palette: ThemePalette) {
        val target = aliases[palette] ?: return
        runCatching {
            if (isNotEnabled(target)) {
                packageManager.setComponentEnabledSetting(
                    target,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    /** Enable only the target alias, leaving the currently running one enabled. */
    fun apply(palette: ThemePalette) {
        val target = aliases[palette] ?: return
        runCatching {
            if (isNotEnabled(target)) {
                packageManager.setComponentEnabledSetting(
                    target,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
            aliases.values.filter { it != target }.forEach { alias ->
                if (!isDisabled(alias)) {
                    packageManager.setComponentEnabledSetting(
                        alias,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP,
                    )
                }
            }
        }
    }

    private fun isNotEnabled(component: ComponentName): Boolean =
        packageManager.getComponentEnabledSetting(component) !=
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED

    private fun isDisabled(component: ComponentName): Boolean =
        packageManager.getComponentEnabledSetting(component) ==
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
}
