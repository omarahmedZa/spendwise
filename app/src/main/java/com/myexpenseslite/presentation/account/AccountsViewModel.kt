package com.myexpenseslite.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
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
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { it.copy(accounts = accounts).validated() }
            }
        }
    }

    fun startCreate() {
        _uiState.update {
            it.copy(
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
                editingAccountId = account.id,
                nameInput = account.name,
                initialBalanceInput = MoneyFormatter.formatPlain(account.initialBalanceMinor, CurrencyCatalog.get(currencyCode)),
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
                        editingAccountId = null,
                        nameInput = "",
                        initialBalanceInput = MoneyFormatter.formatPlain(MoneyMinor.ZERO, CurrencyCatalog.get(currencyCode)),
                        nameError = null,
                        balanceError = null,
                    ).validated()
                }
            } catch (t: Throwable) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onArchive(account: Account) {
        viewModelScope.launch { accountRepository.upsert(account.copy(isArchived = true)) }
    }

    fun onUnarchive(account: Account) {
        viewModelScope.launch { accountRepository.upsert(account.copy(isArchived = false)) }
    }

    fun onDelete(account: Account) {
        viewModelScope.launch { accountRepository.delete(account) }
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
