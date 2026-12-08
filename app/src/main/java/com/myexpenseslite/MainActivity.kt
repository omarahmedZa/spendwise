package com.myexpenseslite

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.maintenance.CategoryHierarchyRepair
import com.myexpenseslite.data.maintenance.CategorySymbolMigration
import com.myexpenseslite.data.preferences.LauncherIconManager
import com.myexpenseslite.data.preferences.ThemePreferencesRepository
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.presentation.template.TemplateGenerationViewModel
import com.myexpenseslite.ui.LocalRestartApp
import com.myexpenseslite.ui.performance.FrameMonitor
import com.myexpenseslite.ui.performance.LocalGlassQuality
import com.myexpenseslite.ui.performance.LocalGlassQualityState
import com.myexpenseslite.ui.navigation.AppNavGraph
import com.myexpenseslite.ui.theme.SpendwiseTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val templateGenerationViewModel: TemplateGenerationViewModel by viewModels()
    private val recoveryMessage = MutableStateFlow<String?>(null)

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var themePreferencesRepository: ThemePreferencesRepository

    @Inject
    lateinit var launcherIconManager: LauncherIconManager

    @Inject
    lateinit var categoryHierarchyRepair: CategoryHierarchyRepair

    @Inject
    lateinit var categorySymbolMigration: CategorySymbolMigration

    @Inject
    lateinit var frameMonitor: FrameMonitor

    @Inject
    lateinit var backupManager: BackupManager

    /**
     * Theme restart: create a fresh task on the base activity (never an icon alias), reload the
     * theme from disk, and let the new task apply the palette. The process stays alive.
     */
    private fun softRestart() {
        val intent = android.content.Intent(this, MainActivity::class.java).apply {
            addFlags(
                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                    android.content.Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK,
            )
        }
        startActivity(intent)
        finishAffinity()
    }

    /**
     * Full process restart, used after a backup restore replaces the database. The palette is
     * unchanged in that flow, so relaunching through the current launcher alias is safe.
     */
    private fun restartApp() {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(
                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK,
            )
        if (intent != null) {
            startActivity(intent)
        }
        Runtime.getRuntime().exit(0)
    }

    override fun onResume() {
        super.onResume()
        frameMonitor.start(window)
    }

    override fun onPause() {
        frameMonitor.stop()
        super.onPause()
    }

    private fun requestHighRefreshRate() {
        val display = windowManager.defaultDisplay ?: return
        val best = display.supportedModes.maxByOrNull { it.refreshRate } ?: return
        if (best.refreshRate >= 90f) {
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = best.modeId
            }
            frameMonitor.updateTarget(best.refreshRate)
        } else {
            frameMonitor.updateTarget(display.refreshRate)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themePreferencesRepository.reload()
        requestHighRefreshRate()
        // One-time category tree repair. It is idempotent and safe to call on every launch.
        lifecycleScope.launch(Dispatchers.IO) {
            val maintenance = runCatching {
                categoryHierarchyRepair.repairIfNeeded()
                categorySymbolMigration.migrateIfNeeded()
            }
            if (maintenance.isFailure) {
                val error = maintenance.exceptionOrNull()
                Log.e("Spendwise", "Startup maintenance failed", error)
                if (backupManager.rollbackLastRestore()) {
                    Log.w("Spendwise", "Restored database failed to open; rolled back to previous data.")
                    runOnUiThread { restartApp() }
                } else if (backupManager.hasPendingRollback()) {
                    Log.e("Spendwise", "Rollback failed; keeping the recovery marker.")
                    recoveryMessage.value =
                        "Spendwise could not recover the previous database automatically. " +
                            "Restart the app to try again, or restore a backup file."
                }
                return@launch
            }
            // The restored database opened successfully. Cleanup is best-effort and must not
            // trigger a rollback of valid data.
            runCatching { backupManager.cleanupRestoreBackups() }
                .onFailure { Log.w("Spendwise", "Could not clean restore copies", it) }
        }
        enableEdgeToEdge()
        setContent {
            val recovery by recoveryMessage.collectAsStateWithLifecycle()
            if (recovery != null) {
                MaterialTheme {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Recovery needed", style = MaterialTheme.typography.headlineSmall)
                        Text(recovery.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { restartApp() }) { Text("Restart app") }
                    }
                }
                return@setContent
            }
            val themeSettings by themePreferencesRepository.settings.collectAsStateWithLifecycle()
            val glassQuality by frameMonitor.quality.collectAsStateWithLifecycle()
            val glassQualityState = rememberUpdatedState(glassQuality)
            // Apply the launcher icon once per launch, and only when this activity is
            // already running under the matching alias. Disabling the alias that launched
            // the current task would close it.
            LaunchedEffect(Unit) {
                val target = launcherIconManager.launchComponent(themeSettings.palette)
                val viaBase = intent.component?.className == MainActivity::class.java.name
                // Switching aliases is safe when this task runs on the base activity or
                // on the matching alias. Never disable the alias that launched the task.
                if (viaBase || (target != null && intent.component == target)) {
                    launcherIconManager.apply(themeSettings.palette)
                } else if (target != null) {
                    // Launched through an older alias after "Later": keep the current task
                    // alive but make the saved palette's icon available immediately.
                    launcherIconManager.ensureEnabled(themeSettings.palette)
                }
            }
            CompositionLocalProvider(
                LocalRestartApp provides { softRestart() },
                LocalGlassQuality provides glassQuality,
                LocalGlassQualityState provides glassQualityState,
            ) {
            SpendwiseTheme(settings = themeSettings) {
                val restartRequired by RestoreRestartState.restartRequired.collectAsStateWithLifecycle()
                val onboardingCompleted by userPreferencesRepository.observeOnboardingCompleted()
                    .collectAsStateWithLifecycle(initialValue = userPreferencesRepository.isOnboardingCompleted())
                if (restartRequired) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Column(
                            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                "Restart required",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                "A backup restore replaced the local database. Restart the app before using any data.",
                                color = MaterialTheme.colorScheme.error,
                            )
                            Button(onClick = { restartApp() }) { Text("Restart app") }
                        }
                    }
                } else {
                    val lifecycleOwner = LocalLifecycleOwner.current
                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                templateGenerationViewModel.generateDue()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }
                    AppNavGraph(
                        modifier = Modifier.fillMaxSize(),
                        onboardingCompleted = onboardingCompleted,
                        themeChosen = themeSettings.chosen,
                    )
                }
            }
            }
        }
    }
}
