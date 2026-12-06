package com.myexpenseslite.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.myexpenseslite.ui.LocalRestartApp
import com.myexpenseslite.ui.components.GlassCard
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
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
    onSavings: () -> Unit = {},
    onAppearance: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val restartApp = LocalRestartApp.current
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri -> if (uri != null) viewModel.exportCsv(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.importCsv(uri) }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) viewModel.onBackupFolderSelected(uri) }

    SettingsContent(
        state = state,
        onCurrencySelect = { code ->
            val changed = code != state.currencyCode
            viewModel.onCurrencySelect(code)
            // Every tab ViewModel snapshots the currency at construction. Restart so amount
            // parsing, fraction digits, and formatting all use the new currency.
            if (changed) restartApp()
        },
        onCurrencySearchQueryChange = viewModel::onCurrencySearchQueryChange,
        onExportCsv = { exportLauncher.launch("spendwise-export.csv") },
        onImportCsv = {
            importLauncher.launch(
                arrayOf("text/csv", "text/comma-separated-values", "text/*", "*/*"),
            )
        },
        onBackupEnabledChange = viewModel::onBackupEnabledChange,
        onBackupFrequencyChange = viewModel::onBackupFrequencyChange,
        onBackupCustomIntervalChange = viewModel::onBackupCustomIntervalChange,
        onBackupCustomUnitChange = viewModel::onBackupCustomUnitChange,
        onBackupTimeChange = viewModel::onBackupTimeChange,
        onBackupRetentionChange = viewModel::onBackupRetentionChange,
        onChooseBackupFolder = { folderLauncher.launch(null) },
        onClearBackupFolder = viewModel::onClearBackupFolder,
        onBackupNow = viewModel::backupNow,
        onAppearance = onAppearance,
        onRestoreBackup = onRestoreBackup,
        onDismissMessage = viewModel::clearMessage,
        onRestartApp = viewModel::restartApp,
        onCategories = onCategories,
        onSavings = onSavings,
        onResetData = { showResetDialog = true },
    )
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all data?") },
            text = {
                Text(
                    "This permanently deletes accounts, transactions, categories, budgets, " +
                        "templates, and savings goals from this device. Backup files are not deleted.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetAllData()
                    },
                ) { Text("Reset data") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onCurrencySelect: (String) -> Unit,
    onCurrencySearchQueryChange: (String) -> Unit,
    onExportCsv: () -> Unit,
    onImportCsv: () -> Unit,
    onBackupEnabledChange: (Boolean) -> Unit,
    onBackupFrequencyChange: (BackupFrequency) -> Unit,
    onBackupCustomIntervalChange: (String) -> Unit,
    onBackupCustomUnitChange: (BackupIntervalUnit) -> Unit,
    onBackupTimeChange: (Int, Int) -> Unit,
    onBackupRetentionChange: (Int) -> Unit,
    onChooseBackupFolder: () -> Unit,
    onClearBackupFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onAppearance: () -> Unit,
    onRestoreBackup: () -> Unit,
    onDismissMessage: () -> Unit,
    onRestartApp: () -> Unit,
    modifier: Modifier = Modifier,
    onCategories: () -> Unit = {},
    onSavings: () -> Unit = {},
    onResetData: () -> Unit = {},
) {
    var currencyExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("More", style = MaterialTheme.typography.headlineSmall)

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

        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = onAppearance, modifier = Modifier.fillMaxWidth()) {
            Text("Theme & colors")
        }

        Text("Manage", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = onCategories, modifier = Modifier.fillMaxWidth()) { Text("Categories") }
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
            onRestoreBackup = onRestoreBackup,
        )

        Text("Export & import", style = MaterialTheme.typography.titleMedium)
        Button(
            onClick = onExportCsv,
            enabled = !state.isExporting,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state.isExporting) "Exporting CSV..." else "Export CSV") }

        OutlinedButton(
            onClick = onImportCsv,
            enabled = !state.isImporting,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state.isImporting) "Importing CSV..." else "Import CSV") }

        state.message?.let { message ->
            val container = if (state.isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val content = if (state.isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(message, style = MaterialTheme.typography.bodyMedium)
                    TextButton(
                        onClick = onDismissMessage,
                        colors = ButtonDefaults.textButtonColors(contentColor = content),
                    ) { Text("Dismiss") }
                }
            }
        }
        TextButton(
            onClick = onResetData,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text("Reset all app data")
        }
        Spacer(Modifier.height(120.dp).navigationBarsPadding())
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
    onRestoreBackup: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth().animateContentSize()) {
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

                Text(
                    "Android may delay a scheduled backup while the phone is asleep or the app is force-stopped.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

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

            Button(
                onClick = onBackupNow,
                enabled = !state.isBackingUp && !state.restartRequired,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (state.isBackingUp) "Backing up..." else "Back up now") }

            OutlinedButton(
                onClick = onRestoreBackup,
                enabled = !state.restartRequired,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restore backup") }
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
