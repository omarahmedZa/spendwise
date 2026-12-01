package com.myexpenseslite.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.backup.BackupResult
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.export.CsvExportRow
import com.myexpenseslite.data.export.CsvExporter
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
    private val budgetRepository: BudgetRepository,
    private val recurringRuleRepository: RecurringRuleRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val database: AppDatabase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val csvExporter = CsvExporter()
    private val backupManager = BackupManager(context, database)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            restartRequired = RestoreRestartState.isRestartRequired(),
            currencyCode = userPreferencesRepository.getCurrencyCode(),
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeCurrencyLock()
    }

    private fun observeCurrencyLock() {
        viewModelScope.launch {
            // Currency is locked once any user data exists. Current data sources:
            // accounts, transactions, budgets, recurring rules. When Templates land (T5),
            // include TemplateRepository.observeTemplates() in this check as well.
            combine(
                accountRepository.observeAccounts(),
                transactionRepository.observeTransactions(),
                budgetRepository.observeBudgets(),
                recurringRuleRepository.observeRecurringRules(),
            ) { accounts, transactions, budgets, recurringRules ->
                accounts.isNotEmpty() || transactions.isNotEmpty() || budgets.isNotEmpty() || recurringRules.isNotEmpty()
            }.collect { hasData ->
                _uiState.update {
                    it.copy(
                        currencyCode = userPreferencesRepository.getCurrencyCode(),
                        currencyChangeLocked = hasData,
                        currencyChangeLockReason = if (hasData) {
                            // Keep this list in sync with the hasData sources above (T5: add templates).
                            "Currency cannot be changed after accounts, transactions, budgets, or recurring rules exist. " +
                                "Create a backup and start fresh to use a different currency."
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
                val categories = categoryRepository.observeCategories().first().associateBy { it.id }
                val rows = transactions.map { tx ->
                    CsvExportRow(
                        date = tx.date,
                        type = tx.type.name,
                        amountMinor = tx.amountMinor.cents,
                        category = tx.categoryId?.let { categories[it]?.name }.orEmpty(),
                        account = accounts[tx.accountId]?.name.orEmpty(),
                    )
                }
                val csv = csvExporter.export(rows)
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
