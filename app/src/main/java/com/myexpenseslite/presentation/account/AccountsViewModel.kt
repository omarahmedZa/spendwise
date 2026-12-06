package com.myexpenseslite.presentation.account

import android.util.Log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val templateRepository: TemplateRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(
        AccountsUiState(
            currencyCode = currencyCode,
            initialBalanceInput = MoneyFormatter.formatPlain(MoneyMinor.ZERO, CurrencyCatalog.get(currencyCode)),
        ),
    )
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                accountRepository.observeAccounts(),
                transactionRepository.observeTransactions(),
                templateRepository.observeTemplates(),
            ) { accounts, transactions, templates -> Triple(accounts, transactions, templates) }
                .collect { (accounts, transactions, templates) ->
                    _uiState.update {
                        it.copy(
                            accounts = accounts,
                            accountBalances = accounts.map { account ->
                                account.balanceFrom(transactions, templates)
                            },
                        ).validated()
                    }
                }
        }
    }

    fun startCreate() {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingAccountId = null,
                nameInput = "",
                initialBalanceInput = MoneyFormatter.formatPlain(MoneyMinor.ZERO, CurrencyCatalog.get(currencyCode)),
                nameError = null,
                balanceError = null,
            ).validated()
        }
    }

    fun startEdit(account: Account) {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingAccountId = account.id,
                nameInput = account.name,
                initialBalanceInput = MoneyFormatter.formatPlain(account.initialBalanceMinor, CurrencyCatalog.get(currencyCode)),
                nameError = null,
                balanceError = null,
            ).validated()
        }
    }

    fun onCancel() {
        _uiState.update {
            it.copy(
                isEditorOpen = false,
                editingAccountId = null,
                nameInput = "",
                initialBalanceInput = MoneyFormatter.formatPlain(MoneyMinor.ZERO, CurrencyCatalog.get(currencyCode)),
                nameError = null,
                balanceError = null,
            ).validated()
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(nameInput = value, nameError = null).validated() }
    }

    fun onInitialBalanceChange(value: String) {
        _uiState.update { it.copy(initialBalanceInput = value, balanceError = null).validated() }
    }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val balance = parseAmount(validated.initialBalanceInput) ?: return
        val existing = validated.accounts.firstOrNull { it.id == validated.editingAccountId }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                accountRepository.upsert(
                    Account(
                        id = validated.editingAccountId ?: 0L,
                        name = validated.nameInput.trim(),
                        initialBalanceMinor = balance,
                        isArchived = existing?.isArchived ?: false,
                    ),
                )
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isEditorOpen = false,
                        editingAccountId = null,
                        nameInput = "",
                        initialBalanceInput = MoneyFormatter.formatPlain(MoneyMinor.ZERO, CurrencyCatalog.get(currencyCode)),
                        nameError = null,
                        balanceError = null,
                    ).validated()
                }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        nameError = "Could not save account: ${t.message ?: "unexpected error"}",
                    )
                }
            }
        }
    }

    fun onArchive(account: Account) {
        viewModelScope.launch { archive(account, true) }
    }

    fun onUnarchive(account: Account) {
        viewModelScope.launch { archive(account, false) }
    }

    private suspend fun archive(account: Account, archived: Boolean) {
        try {
            accountRepository.upsert(account.copy(isArchived = archived))
            _uiState.update { it.copy(actionError = null) }
        } catch (t: kotlinx.coroutines.CancellationException) {
            throw t
        } catch (t: Throwable) {
            Log.e("Spendwise", "Could not change account archive state", t)
            _uiState.update {
                it.copy(actionError = "Could not update account: ${t.message ?: "unexpected error"}")
            }
        }
    }

    fun onDelete(account: Account) {
        val balance = _uiState.value.accountBalances.firstOrNull { it.accountId == account.id }
        if ((balance?.transactionCount ?: 0) > 0 || (balance?.templateCount ?: 0) > 0) return
        viewModelScope.launch {
            try {
                accountRepository.delete(account)
                _uiState.update { it.copy(actionError = null) }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                Log.e("Spendwise", "Could not delete account", t)
                _uiState.update {
                    it.copy(actionError = "Could not delete account: ${t.message ?: "unexpected error"}")
                }
            }
        }
    }

    private fun Account.balanceFrom(
        transactions: List<Transaction>,
        templates: List<com.myexpenseslite.domain.model.Template>,
    ): AccountBalance {
        fun List<Transaction>.sumOfType(type: TransactionType): MoneyMinor =
            filter { it.type == type && it.accountId == id }
                .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }

        val transfersIn = transactions
            .filter { it.type == TransactionType.TRANSFER && it.transferToAccountId == id }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }
        val transfersOut = transactions.sumOfType(TransactionType.TRANSFER)
        val income = transactions.sumOfType(TransactionType.INCOME)
        val expense = transactions.sumOfType(TransactionType.EXPENSE)
        val transfersNet = transfersIn - transfersOut
        return AccountBalance(
            accountId = id,
            opening = initialBalanceMinor,
            income = income,
            expense = expense,
            transferredNet = transfersNet,
            current = initialBalanceMinor + income - expense + transfersNet,
            transactionCount = transactions.count {
                it.accountId == id || (it.type == TransactionType.TRANSFER && it.transferToAccountId == id)
            },
            templateCount = templates.count {
                it.accountId == id || (it.type == TransactionType.TRANSFER && it.transferToAccountId == id)
            },
        )
    }

    private fun AccountsUiState.validated(): AccountsUiState {
        val nameOk = nameInput.trim().isNotEmpty()
        val balance = parseAmount(initialBalanceInput)
        return copy(canSave = nameOk && balance != null)
    }

    private fun AccountsUiState.withValidationErrors(): AccountsUiState {
        val nameError = if (nameInput.trim().isEmpty()) "Name is required" else null
        val balance = parseAmount(initialBalanceInput)
        val balanceError = if (balance == null) "Invalid amount" else null
        return copy(
            nameError = nameError,
            balanceError = balanceError,
            canSave = nameError == null && balanceError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? =
        MoneyFormatter.parseToMinor(input, fractionDigits)
}
