package com.myexpenseslite.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.data.backup.BackupFrequency
import com.myexpenseslite.data.backup.BackupIntervalUnit
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.presentation.settings.SettingsUiState
import com.myexpenseslite.presentation.settings.SettingsViewModel
import com.myexpenseslite.ui.components.SpendwiseTimeField
import java.time.LocalTime

@Composable
fun SettingsScreen(
    onCategories: () -> Unit = {},
    onBudgets: () -> Unit = {},
    onSavings: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingRestoreLatest by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri -> if (uri != null) viewModel.exportCsv(uri) }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri -> if (uri != null) viewModel.createBackup(uri) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) pendingRestoreUri = uri }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) viewModel.onBackupFolderSelected(uri) }

    val restoreFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) viewModel.prepareRestoreFromFolder(uri) }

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

    if (state.pendingFolderRestoreUri != null) {
        AlertDialog(
            onDismissRequest = viewModel::cancelRestoreFromFolder,
            title = { Text("Restore backup") },
            text = {
                Text(
                    "Restore ${state.pendingFolderRestoreName ?: "the selected backup"}? " +
                        "This replaces current local data and requires a restart.",
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestoreFromFolder) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelRestoreFromFolder) { Text("Cancel") }
            },
        )
    }

    if (pendingRestoreLatest) {
        AlertDialog(
            onDismissRequest = { pendingRestoreLatest = false },
            title = { Text("Restore latest app backup") },
            text = {
                Text(
                    "Restore ${state.latestPrivateBackupLabel ?: "the latest backup"}? " +
                        "This replaces current local data and requires a restart.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestoreLatest = false
                    viewModel.restoreLatestPrivateBackup()
                }) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreLatest = false }) { Text("Cancel") }
            },
        )
    }

    SettingsContent(
        state = state,
        onCurrencySelect = viewModel::onCurrencySelect,
        onCurrencySearchQueryChange = viewModel::onCurrencySearchQueryChange,
        onExportCsv = { exportLauncher.launch("spendwise-export.csv") },
        onCreateBackup = { backupLauncher.launch("spendwise-backup.zip") },
        onRestoreBackup = { restoreLauncher.launch(arrayOf("*/*")) },
        onRestoreFromFolder = { restoreFolderLauncher.launch(null) },
        onBackupEnabledChange = viewModel::onBackupEnabledChange,
        onBackupFrequencyChange = viewModel::onBackupFrequencyChange,
        onBackupCustomIntervalChange = viewModel::onBackupCustomIntervalChange,
        onBackupCustomUnitChange = viewModel::onBackupCustomUnitChange,
        onBackupTimeChange = viewModel::onBackupTimeChange,
        onBackupRetentionChange = viewModel::onBackupRetentionChange,
        onChooseBackupFolder = { folderLauncher.launch(null) },
        onClearBackupFolder = viewModel::onClearBackupFolder,
        onBackupNow = viewModel::backupNow,
        onRestoreLatestBackup = { pendingRestoreLatest = true },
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
    onRestoreFromFolder: () -> Unit,
    onBackupEnabledChange: (Boolean) -> Unit,
    onBackupFrequencyChange: (BackupFrequency) -> Unit,
    onBackupCustomIntervalChange: (String) -> Unit,
    onBackupCustomUnitChange: (BackupIntervalUnit) -> Unit,
    onBackupTimeChange: (Int, Int) -> Unit,
    onBackupRetentionChange: (Int) -> Unit,
    onChooseBackupFolder: () -> Unit,
    onClearBackupFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreLatestBackup: () -> Unit,
    onDismissMessage: () -> Unit,
    onRestartApp: () -> Unit,
    modifier: Modifier = Modifier,
    onCategories: () -> Unit = {},
    onBudgets: () -> Unit = {},
    onSavings: () -> Unit = {},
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

        Text("Automatic backups", style = MaterialTheme.typography.titleMedium)
        AutomaticBackupSection(
            state = state,
            onEnabledChange = onBackupEnabledChange,
            onFrequencyChange = onBackupFrequencyChange,
            onCustomIntervalChange = onBackupCustomIntervalChange,
            onCustomUnitChange = onBackupCustomUnitChange,
            onTimeChange = onBackupTimeChange,
            onRetentionChange = onBackupRetentionChange,
            onChooseFolder = onChooseBackupFolder,
            onClearFolder = onClearBackupFolder,
            onBackupNow = onBackupNow,
            onRestoreLatest = onRestoreLatestBackup,
        )

        Text("Export & manual backup", style = MaterialTheme.typography.titleMedium)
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

        OutlinedButton(
            onClick = onRestoreFromFolder,
            enabled = !state.isRestoring,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Restore from backup folder") }

        state.message?.let { message ->
            val color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Text(message, color = color)
            TextButton(onClick = onDismissMessage) { Text("Dismiss") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutomaticBackupSection(
    state: SettingsUiState,
    onEnabledChange: (Boolean) -> Unit,
    onFrequencyChange: (BackupFrequency) -> Unit,
    onCustomIntervalChange: (String) -> Unit,
    onCustomUnitChange: (BackupIntervalUnit) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onRetentionChange: (Int) -> Unit,
    onChooseFolder: () -> Unit,
    onClearFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreLatest: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Scheduled backups", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "App storage + your chosen folder",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = state.backupEnabled, onCheckedChange = onEnabledChange)
            }

            if (state.backupEnabled) {
                DropdownSetting(
                    label = "Frequency",
                    selected = state.backupFrequency,
                    options = BackupFrequency.entries.map { it to it.label },
                    onSelect = onFrequencyChange,
                )

                if (state.backupFrequency == BackupFrequency.CUSTOM) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var intervalText by remember(state.backupCustomInterval) {
                            mutableStateOf(state.backupCustomInterval.toString())
                        }
                        OutlinedTextField(
                            value = intervalText,
                            onValueChange = {
                                intervalText = it
                                onCustomIntervalChange(it)
                            },
                            label = { Text("Every") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        DropdownSetting(
                            label = "Unit",
                            selected = state.backupCustomUnit,
                            options = BackupIntervalUnit.entries.map { it to it.label },
                            onSelect = onCustomUnitChange,
                            modifier = Modifier.weight(1.2f),
                        )
                    }
                }

                SpendwiseTimeField(
                    label = "Backup time",
                    time = LocalTime.of(state.backupHour, state.backupMinute),
                    onTimeChange = { time -> time?.let { onTimeChange(it.hour, it.minute) } },
                    optional = false,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Backup folder", style = MaterialTheme.typography.labelMedium)
                    Text(
                        state.backupFolderName ?: "No folder selected (app storage only)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = onChooseFolder) {
                            Text(if (state.backupFolderName == null) "Choose folder" else "Change folder")
                        }
                        if (state.backupFolderName != null) {
                            TextButton(onClick = onClearFolder) { Text("Clear") }
                        }
                    }
                    if (state.backupFolderName == null) {
                        Text(
                            "Choose a folder so backups survive uninstalling the app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                DropdownSetting(
                    label = "Keep last",
                    selected = state.backupRetention,
                    options = listOf(3, 5, 7, 14, 30).map { it to "$it backups" },
                    onSelect = onRetentionChange,
                )

                if (state.backupLastRunLabel != null) {
                    Text(
                        "Last run: ${state.backupLastRunLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "No scheduled backup has run yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                state.backupLastMessage?.let { message ->
                    Text(
                        message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.backupLastFailed) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onBackupNow,
                        enabled = !state.isBackingUp && !state.restartRequired,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (state.isBackingUp) "Backing up..." else "Back up now") }
                    OutlinedButton(
                        onClick = onRestoreLatest,
                        enabled = state.hasPrivateBackup && !state.isRestoring && !state.restartRequired,
                        modifier = Modifier.weight(1f),
                    ) { Text("Restore latest") }
                }

                Text(
                    "Android may delay a scheduled backup while the phone is asleep or the app is force-stopped.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownSetting(
    label: String,
    selected: T,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: ""
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            singleLine = true,
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(value)
                        expanded = false
                    },
                )
            }
        }
    }
}
