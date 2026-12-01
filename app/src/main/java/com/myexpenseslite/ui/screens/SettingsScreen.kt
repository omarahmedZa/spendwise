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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
    onCategories: () -> Unit = {},
    onBudgets: () -> Unit = {},
    onSavings: () -> Unit = {},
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
        onCurrencySelect = viewModel::onCurrencySelect,
        onCurrencySearchQueryChange = viewModel::onCurrencySearchQueryChange,
        onExportCsv = { exportLauncher.launch("myexpenses-export.csv") },
        onCreateBackup = { backupLauncher.launch("myexpenses-backup.zip") },
        onRestoreBackup = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
        onDismissMessage = viewModel::clearMessage,
        onRestartApp = viewModel::restartApp,
        onCategories = onCategories,
        onBudgets = onBudgets,
        onSavings = onSavings,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onCurrencySelect: (String) -> Unit,
    onCurrencySearchQueryChange: (String) -> Unit,
    onExportCsv: () -> Unit,
    onCreateBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onDismissMessage: () -> Unit,
    onRestartApp: () -> Unit,
    onCategories: () -> Unit = {},
    onBudgets: () -> Unit = {},
    onSavings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var currencyExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Text("Currency", style = MaterialTheme.typography.titleMedium)
        val selectedCurrency = CurrencyCatalog.get(state.currencyCode)
        val currencyLabel = "${selectedCurrency.code} - ${selectedCurrency.displayName} (${selectedCurrency.symbol})"
        if (state.currencyChangeLocked) {
            Text(currencyLabel, style = MaterialTheme.typography.bodyLarge)
            state.currencyChangeLockReason?.let { reason ->
                Text(
                    reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            ExposedDropdownMenuBox(
                expanded = currencyExpanded,
                onExpandedChange = { expanded ->
                    currencyExpanded = expanded
                    if (expanded) onCurrencySearchQueryChange("")
                },
            ) {
                OutlinedTextField(
                    value = if (currencyExpanded) state.currencySearchQuery else currencyLabel,
                    onValueChange = { if (currencyExpanded) onCurrencySearchQueryChange(it) },
                    readOnly = !currencyExpanded,
                    label = { Text("Currency") },
                    placeholder = { if (currencyExpanded) Text("Search by code or name") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                    modifier = Modifier
                        .menuAnchor(
                            if (currencyExpanded) MenuAnchorType.PrimaryEditable else MenuAnchorType.PrimaryNotEditable
                        )
                        .fillMaxWidth(),
                    singleLine = true,
                )
                ExposedDropdownMenu(
                    expanded = currencyExpanded,
                    onDismissRequest = {
                        currencyExpanded = false
                        onCurrencySearchQueryChange("")
                    },
                ) {
                    state.availableCurrencies.forEach { currency ->
                        DropdownMenuItem(
                            text = { Text("${currency.code} - ${currency.displayName} (${currency.symbol})") },
                            onClick = {
                                onCurrencySelect(currency.code)
                                onCurrencySearchQueryChange("")
                                currencyExpanded = false
                            },
                        )
                    }
                }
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

        Text("Manage", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = onCategories, modifier = Modifier.fillMaxWidth()) { Text("Categories") }
        OutlinedButton(onClick = onBudgets, modifier = Modifier.fillMaxWidth()) { Text("Budgets") }
        OutlinedButton(onClick = onSavings, modifier = Modifier.fillMaxWidth()) { Text("Savings goals") }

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
