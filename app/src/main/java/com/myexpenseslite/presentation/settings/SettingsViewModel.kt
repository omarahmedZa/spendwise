package com.myexpenseslite.presentation.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.myexpenseslite.data.backup.BackupFileNames
import com.myexpenseslite.data.backup.BackupFrequency
import com.myexpenseslite.data.backup.BackupIntervalUnit
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.backup.BackupPreferences
import com.myexpenseslite.data.backup.BackupResult
import com.myexpenseslite.data.backup.BackupRetention
import com.myexpenseslite.data.backup.BackupRunner
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.backup.ScheduledBackupScheduler
import com.myexpenseslite.data.export.CsvExportRow
import com.myexpenseslite.data.export.CsvExporter
import com.myexpenseslite.data.export.CsvImporter
import com.myexpenseslite.data.imports.CategoryHierarchy
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.SavingsGoalRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.ui.components.categoryLabels
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val savingsGoalRepository: SavingsGoalRepository,
    private val budgetRepository: BudgetRepository,
    private val templateRepository: TemplateRepository,
    private val database: AppDatabase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val backupManager: BackupManager,
    private val backupPreferences: BackupPreferences,
    private val backupRunner: BackupRunner,
    private val backupScheduler: ScheduledBackupScheduler,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val csvExporter = CsvExporter()
    private val csvImporter = CsvImporter()

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            restartRequired = RestoreRestartState.isRestartRequired(),
            currencyCode = userPreferencesRepository.getCurrencyCode(),
            // Stay locked until the first data emission; avoids a brief window where the
            // currency picker is tappable even though data exists.
            currencyChangeLocked = true,
            currencyChangeLockReason = "Checking existing data...",
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeCurrencyLock()
        refreshBackupState()
    }

    private fun observeCurrencyLock() {
        viewModelScope.launch {
            // Currency is locked once any user data exists. Current data sources:
            // accounts, transactions, budgets, templates.
            combine(
                accountRepository.observeAccounts(),
                transactionRepository.observeTransactions(),
                budgetRepository.observeBudgets(),
                templateRepository.observeTemplates(),
                savingsGoalRepository.observeGoals(),
            ) { accounts, transactions, budgets, templates, goals ->
                accounts.isNotEmpty() || transactions.isNotEmpty() || budgets.isNotEmpty() ||
                    templates.isNotEmpty() || goals.isNotEmpty()
            }.collect { hasData ->
                _uiState.update {
                    it.copy(
                        currencyCode = userPreferencesRepository.getCurrencyCode(),
                        currencyChangeLocked = hasData,
                        currencyChangeLockReason = if (hasData) {
                            // Keep this list in sync with the hasData sources above.
                            "Currency cannot be changed after accounts, transactions, budgets, templates, or " +
                                "savings goals exist. Keep this currency for the existing data or restore a " +
                                "backup that was made in the currency you need."
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    fun onCurrencySelect(currencyCode: String) {
        val state = _uiState.value
        if (state.currencyChangeLocked) return
        userPreferencesRepository.setCurrencyCode(currencyCode)
        _uiState.update {
            it.copy(
                currencyCode = currencyCode,
                currencySearchQuery = "",
                availableCurrencies = CurrencyCatalog.all(),
            )
        }
    }

    fun onCurrencySearchQueryChange(query: String) {
        if (_uiState.value.currencyChangeLocked) return
        _uiState.update {
            it.copy(
                currencySearchQuery = query,
                availableCurrencies = CurrencyCatalog.search(query),
            )
        }
    }

    fun onBackupEnabledChange(enabled: Boolean) {
        backupPreferences.enabled = enabled
        if (enabled) backupPreferences.resetAnchor()
        backupScheduler.reschedule()
        refreshBackupState()
        _uiState.update {
            it.copy(
                message = if (enabled) "Automatic backups enabled." else "Automatic backups disabled.",
                isError = false,
            )
        }
    }

    fun onBackupFrequencyChange(frequency: BackupFrequency) {
        backupPreferences.frequency = frequency
        backupPreferences.resetAnchor()
        backupScheduler.reschedule()
        refreshBackupState()
    }

    fun onBackupCustomIntervalChange(value: String) {
        val interval = value.toIntOrNull() ?: return
        if (interval <= 0) return
        backupPreferences.customInterval = interval
        backupPreferences.resetAnchor()
        backupScheduler.reschedule()
        refreshBackupState()
    }

    fun onBackupCustomUnitChange(unit: BackupIntervalUnit) {
        backupPreferences.customUnit = unit
        backupPreferences.resetAnchor()
        backupScheduler.reschedule()
        refreshBackupState()
    }

    fun onBackupTimeChange(hour: Int, minute: Int) {
        backupPreferences.hour = hour
        backupPreferences.minute = minute
        backupPreferences.resetAnchor()
        backupScheduler.reschedule()
        refreshBackupState()
    }

    fun onBackupRetentionChange(retention: Int) {
        backupPreferences.retention = retention
        refreshBackupState()
    }

    fun onBackupFolderSelected(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
        backupPreferences.folderUri = uri.toString()
        refreshBackupState()
        _uiState.update {
            it.copy(
                message = if (it.backupFolderName != null) {
                    "Backup folder set to ${it.backupFolderName}."
                } else {
                    "Backup folder set."
                },
                isError = false,
            )
        }
    }

    fun onClearBackupFolder() {
        backupPreferences.folderUri = null
        refreshBackupState()
        _uiState.update {
            it.copy(message = "Backup folder cleared. Backups stay in app storage.", isError = false)
        }
    }

    fun backupNow() {
        if (_uiState.value.isBackingUp || _uiState.value.restartRequired) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackingUp = true, message = null, isError = false) }
            val result = backupRunner.run()
            _uiState.update {
                it.copy(isBackingUp = false, message = result.message, isError = result.failed)
            }
            refreshBackupState()
        }
    }

    fun prepareRestoreFromFolder(treeUri: Uri) {
        if (_uiState.value.isRestoring || _uiState.value.restartRequired) return
        viewModelScope.launch {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(treeUri, flags) }
            backupPreferences.folderUri = treeUri.toString()
            val folder = withContext(Dispatchers.IO) {
                runCatching { DocumentFile.fromTreeUri(context, treeUri) }.getOrNull()
            }
            if (folder == null) {
                refreshBackupState()
                _uiState.update {
                    it.copy(message = "The selected backup folder is not available.", isError = true)
                }
                return@launch
            }
            val candidate = withContext(Dispatchers.IO) {
                folder.listFiles()
                    .filter {
                        it.isFile &&
                            it.name?.startsWith(BackupRetention.FILE_PREFIX) == true &&
                            it.name?.endsWith(BackupRetention.FILE_SUFFIX) == true
                    }
                    .maxByOrNull { it.name.orEmpty() }
            }
            refreshBackupState()
            if (candidate == null) {
                _uiState.update {
                    it.copy(
                        message = "No Spendwise backup found in that folder.",
                        isError = true,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        pendingFolderRestoreName = candidate.name,
                        pendingFolderRestoreUri = candidate.uri.toString(),
                    )
                }
            }
        }
    }

    fun confirmRestoreFromFolder() {
        val uri = _uiState.value.pendingFolderRestoreUri ?: return
        _uiState.update {
            it.copy(pendingFolderRestoreName = null, pendingFolderRestoreUri = null)
        }
        restoreBackup(Uri.parse(uri))
    }

    fun cancelRestoreFromFolder() {
        _uiState.update {
            it.copy(pendingFolderRestoreName = null, pendingFolderRestoreUri = null)
        }
    }

    fun restoreLatestPrivateBackup() {
        if (_uiState.value.isRestoring || _uiState.value.restartRequired) return
        val file = BackupFileNames.latestPrivateBackup(context.filesDir)
        if (file == null) {
            _uiState.update {
                it.copy(message = "No app backup found to restore.", isError = true)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true, message = null, isError = false) }
            val result = withContext(Dispatchers.IO) { backupManager.restoreBackup(file) }
            when (result) {
                BackupResult.Success -> {
                    userPreferencesRepository.categorySymbolVersion = 0
                    userPreferencesRepository.categoryRepairVersion = 0
                    RestoreRestartState.markRestartRequired()
                    _uiState.update {
                        it.copy(
                            isRestoring = false,
                            message = "Backup restored. Restart is required before using the app.",
                            isError = false,
                            restartRequired = true,
                        )
                    }
                }
                is BackupResult.Error -> {
                    val restartRequired = RestoreRestartState.isRestartRequired()
                    _uiState.update {
                        it.copy(
                            isRestoring = false,
                            message = result.message,
                            isError = !restartRequired,
                            restartRequired = restartRequired,
                        )
                    }
                }
            }
        }
    }

    private fun refreshBackupState() {
        val lastAt = backupPreferences.lastBackupAtMillis
        val lastLabel = if (lastAt > 0L) {
            Instant.ofEpochMilli(lastAt)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
        } else {
            null
        }
        val latest = BackupFileNames.latestPrivateBackup(context.filesDir)
        val folderName = backupPreferences.folderUri?.let { raw ->
            runCatching { DocumentFile.fromTreeUri(context, Uri.parse(raw))?.name }.getOrNull()
        }
        _uiState.update {
            it.copy(
                backupEnabled = backupPreferences.enabled,
                backupFrequency = backupPreferences.frequency,
                backupCustomInterval = backupPreferences.customInterval,
                backupCustomUnit = backupPreferences.customUnit,
                backupHour = backupPreferences.hour,
                backupMinute = backupPreferences.minute,
                backupRetention = backupPreferences.retention,
                backupFolderName = folderName,
                backupLastRunLabel = lastLabel,
                backupLastMessage = backupPreferences.lastBackupMessage,
                backupLastFailed = backupPreferences.lastBackupFailed,
                hasPrivateBackup = latest != null,
                latestPrivateBackupLabel = latest?.name,
            )
        }
    }

    fun clearMessage() {
        if (_uiState.value.restartRequired) return
        _uiState.update { it.copy(message = null, isError = false) }
    }

    fun restartApp() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
        if (intent != null) {
            context.startActivity(intent)
        }
        Runtime.getRuntime().exit(0)
    }

    fun exportCsv(uri: Uri) {
        if (_uiState.value.isExporting || _uiState.value.restartRequired) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, message = null, isError = false) }
            try {
                val transactions = transactionRepository.observeTransactions().first()
                val accounts = accountRepository.observeAccounts().first().associateBy { it.id }
                val allCategories = categoryRepository.observeCategories().first()
                val categories = allCategories.associateBy { it.id }
                val labels = categoryLabels(allCategories)
                val rows = transactions.map { tx ->
                    CsvExportRow(
                        date = tx.date,
                        time = tx.time,
                        type = tx.type.name,
                        amountMinor = tx.amountMinor.cents,
                        category = tx.categoryId?.let { labels[it] ?: categories[it]?.name }.orEmpty(),
                        account = accounts[tx.accountId]?.name.orEmpty(),
                        note = tx.note,
                        transferToAccount = tx.transferToAccountId?.let { accounts[it]?.name },
                    )
                }
                val csv = csvExporter.export(rows, userPreferencesRepository.getCurrencyCode())
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open export destination.")
                }
                _uiState.update {
                    it.copy(isExporting = false, message = "CSV export completed.", isError = false)
                }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        message = t.message?.takeIf { msg -> msg.isNotBlank() } ?: "Failed to export CSV.",
                        isError = true,
                    )
                }
            }
        }
    }

    fun importCsv(uri: Uri) {
        if (_uiState.value.isImporting || _uiState.value.restartRequired) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, message = null, isError = false) }
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        ?: error("Unable to open the CSV file.")
                }
                val parsed = csvImporter.parse(text)
                if (parsed.rows.isEmpty()) {
                    val detail = parsed.errors.take(3).joinToString(" ")
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            message = "No valid rows found. $detail".trim(),
                            isError = true,
                        )
                    }
                    return@launch
                }

                val currentCurrency = userPreferencesRepository.getCurrencyCode()
                val csvCurrency = parsed.currencyCode
                if (csvCurrency != null && csvCurrency != currentCurrency) {
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            message = "This CSV uses $csvCurrency but the app currency is " +
                                "$currentCurrency. Change the currency before importing.",
                            isError = true,
                        )
                    }
                    return@launch
                }

                val accountsByName = accountRepository.observeAccounts()
                    .first()
                    .associateBy { it.name.trim().lowercase() }
                    .toMutableMap()
                val categories = CategoryHierarchy(categoryRepository)
                val fingerprints = transactionRepository.observeTransactions()
                    .first()
                    .map { transactionFingerprint(it) }
                    .toMutableSet()

                var imported = 0
                var duplicates = 0
                database.withTransaction {
                    parsed.rows.forEach { row ->
                        val accountKey = row.accountName.trim().lowercase()
                        val account = accountsByName[accountKey] ?: run {
                            val name = row.accountName.trim()
                            val id = accountRepository.upsert(Account(name = name))
                            Account(id = id, name = name).also { accountsByName[accountKey] = it }
                        }
                        val transferToId = row.transferToAccountName?.trim()?.takeIf { it.isNotEmpty() }?.let { name ->
                            val key = name.lowercase()
                            accountsByName[key] ?: run {
                                val id = accountRepository.upsert(Account(name = name))
                                Account(id = id, name = name).also { accountsByName[key] = it }
                            }
                        }?.id
                        val categoryId = row.categoryName
                            ?.trim()
                            ?.takeIf { it.isNotEmpty() }
                            ?.let { categories.ensure(it) }
                        val transaction = Transaction(
                            type = row.type,
                            amountMinor = MoneyMinor(row.amountMinor),
                            date = row.date,
                            time = row.time,
                            accountId = account.id,
                            categoryId = categoryId,
                            transferToAccountId = transferToId,
                            note = row.note,
                        )
                        if (!fingerprints.add(transactionFingerprint(transaction))) {
                            duplicates++
                            return@forEach
                        }
                        transactionRepository.upsert(transaction)
                        imported++
                    }
                }

                val skipped = parsed.errors.size
                val errorDetail = parsed.errors.take(3).joinToString(" ")
                val message = buildString {
                    append("Imported $imported transactions.")
                    if (duplicates > 0) append(" Skipped $duplicates duplicate rows.")
                    if (skipped > 0) append(" Skipped $skipped invalid rows. $errorDetail")
                }
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        message = message,
                        isError = false,
                    )
                }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        message = t.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Failed to import CSV.",
                        isError = true,
                    )
                }
            }
        }
    }

    private fun transactionFingerprint(transaction: Transaction): String = listOf(
        transaction.type.name,
        transaction.amountMinor.cents.toString(),
        transaction.date.toString(),
        transaction.time?.toString().orEmpty(),
        transaction.accountId.toString(),
        transaction.categoryId?.toString().orEmpty(),
        transaction.transferToAccountId?.toString().orEmpty(),
        transaction.note.orEmpty(),
    ).joinToString("|")

    fun createBackup(uri: Uri) {
        if (_uiState.value.isBackingUp || _uiState.value.restartRequired) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackingUp = true, message = null, isError = false) }
            val result = withContext(Dispatchers.IO) { backupManager.createBackup(uri) }
            _uiState.update {
                when (result) {
                    BackupResult.Success -> it.copy(
                        isBackingUp = false,
                        message = "Backup created.",
                        isError = false,
                    )
                    is BackupResult.Error -> it.copy(
                        isBackingUp = false,
                        message = result.message,
                        isError = true,
                    )
                }
            }
        }
    }

    fun restoreBackup(uri: Uri) {
        if (_uiState.value.isRestoring || _uiState.value.restartRequired) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true, message = null, isError = false) }
            val result = withContext(Dispatchers.IO) { backupManager.restoreBackup(uri) }
            _uiState.update {
                when (result) {
                    BackupResult.Success -> {
                        userPreferencesRepository.categorySymbolVersion = 0
                        userPreferencesRepository.categoryRepairVersion = 0
                        RestoreRestartState.markRestartRequired()
                        it.copy(
                            isRestoring = false,
                            message = "Backup restored. Restart is required before using the app.",
                            isError = false,
                            restartRequired = true,
                        )
                    }
                    is BackupResult.Error -> {
                        val restartRequired = RestoreRestartState.isRestartRequired()
                        it.copy(
                            isRestoring = false,
                            message = result.message,
                            isError = !restartRequired,
                            restartRequired = restartRequired,
                        )
                    }
                }
            }
        }
    }
}
