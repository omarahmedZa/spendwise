package com.myexpenseslite.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.presentation.settings.SettingsUiState
import com.myexpenseslite.presentation.settings.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri -> if (uri != null) viewModel.exportCsv(uri) }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri -> if (uri != null) viewModel.createBackup(uri) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) pendingRestoreUri = uri }

    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Restore backup") },
            text = {
                Text("Restoring a backup will replace current local data. Continue?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingRestoreUri
                        pendingRestoreUri = null
                        if (uri != null) viewModel.restoreBackup(uri)
                    },
                ) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("Cancel") }
            },
        )
    }

    SettingsContent(
        state = state,
        onExportCsv = { exportLauncher.launch("myexpenses-export.csv") },
        onCreateBackup = { backupLauncher.launch("myexpenses-backup.zip") },
        onRestoreBackup = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
        onDismissMessage = viewModel::clearMessage,
        onRestartApp = viewModel::restartApp,
    )
}

@Composable
fun SettingsContent(
    state: SettingsUiState,
    onExportCsv: () -> Unit,
    onCreateBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onDismissMessage: () -> Unit,
    onRestartApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        val selectedCurrency = CurrencyCatalog.get(state.currencyCode)
        Text("Currency", style = MaterialTheme.typography.titleMedium)
        Text(
            "${selectedCurrency.code} - ${selectedCurrency.displayName} (${selectedCurrency.symbol})",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (state.currencyChangeLocked) {
            state.currencyChangeLockReason?.let { reason ->
                Text(
                    reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.restartRequired) {
            Text(
                "Restart required",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                "A backup was restored and the local database was replaced. Restart the app before using any data to avoid inconsistent state.",
                color = MaterialTheme.colorScheme.error,
            )
            Button(
                onClick = onRestartApp,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restart app") }
            return@Column
        }

        Text("Export & backup", style = MaterialTheme.typography.titleMedium)
        Button(
            onClick = onExportCsv,
            enabled = !state.isExporting,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state.isExporting) "Exporting CSV..." else "Export CSV") }

        Button(
            onClick = onCreateBackup,
            enabled = !state.isBackingUp,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state.isBackingUp) "Creating backup..." else "Create backup") }

        OutlinedButton(
            onClick = onRestoreBackup,
            enabled = !state.isRestoring,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state.isRestoring) "Restoring backup..." else "Restore backup") }

        state.message?.let { message ->
            val color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Text(message, color = color)
            TextButton(onClick = onDismissMessage) { Text("Dismiss") }
        }
    }
}
