package com.myexpenseslite

import android.os.Bundle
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.presentation.recurring.RecurringGenerationViewModel
import com.myexpenseslite.ui.navigation.AppNavGraph
import com.myexpenseslite.ui.theme.MyExpensesLiteTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val recurringGenerationViewModel: RecurringGenerationViewModel by viewModels()

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private fun restartApp() {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
        if (intent != null) {
            startActivity(intent)
        }
        Runtime.getRuntime().exit(0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyExpensesLiteTheme {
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
                                recurringGenerationViewModel.generateDue()
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        AppNavGraph(
                            modifier = Modifier.padding(innerPadding),
                            onboardingCompleted = onboardingCompleted,
                        )
                    }
                }
            }
        }
    }
}
