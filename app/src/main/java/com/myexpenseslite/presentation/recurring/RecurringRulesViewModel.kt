package com.myexpenseslite.presentation.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecurringRulesViewModel @Inject constructor(
    private val recurringRuleRepository: RecurringRuleRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurringRulesUiState())
    val uiState: StateFlow<RecurringRulesUiState> = _uiState.asStateFlow()

    init {
        observeRules()
        observeAccounts()
        observeCategories()
    }

    fun startCreate() {
        _uiState.update {
            it.copy(
                editingRuleId = null, type = TransactionType.EXPENSE, amountInput = "",
                categoryId = null, transferToAccountId = null, noteInput = "",
                startDate = LocalDate.now(), endDate = null,
                frequency = RecurrenceFrequency.MONTHLY, isActive = true,
                amountError = null, accountError = null, categoryError = null, transferError = null,
            ).withDefaults().validated()
        }
    }

    fun startEdit(rule: RecurringRule) {
        _uiState.update {
            it.copy(
                editingRuleId = rule.id, type = rule.type, amountInput = rule.amountMinor.formatPlain(),
                accountId = rule.accountId, categoryId = rule.categoryId,
                transferToAccountId = rule.transferToAccountId, noteInput = rule.note.orEmpty(),
                startDate = rule.startDate, endDate = rule.endDate,
                frequency = rule.frequency, isActive = rule.isActive,
                amountError = null, accountError = null, categoryError = null, transferError = null,
            ).validated()
        }
    }

    fun onTypeChange(type: TransactionType) { _uiState.update { it.copy(type = type, categoryId = if (type == TransactionType.TRANSFER) null else it.categoryId, transferToAccountId = if (type == TransactionType.TRANSFER) it.transferToAccountId else null).validated() } }
    fun onAmountChange(value: String) { _uiState.update { it.copy(amountInput = value, amountError = null).validated() } }
    fun onAccountChange(id: Long) { _uiState.update { it.copy(accountId = id, accountError = null).validated() } }
    fun onCategoryChange(id: Long?) { _uiState.update { it.copy(categoryId = id, categoryError = null).validated() } }
    fun onTransferToAccountChange(id: Long?) { _uiState.update { it.copy(transferToAccountId = id, transferError = null).validated() } }
    fun onNoteChange(value: String) { _uiState.update { it.copy(noteInput = value) } }
    fun onStartDateChange(value: LocalDate) { _uiState.update { it.copy(startDate = value).validated() } }
    fun onEndDateChange(value: LocalDate?) { _uiState.update { it.copy(endDate = value).validated() } }
    fun onFrequencyChange(value: RecurrenceFrequency) { _uiState.update { it.copy(frequency = value) } }
    fun onActiveChange(value: Boolean) { _uiState.update { it.copy(isActive = value) } }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val amount = parseAmount(validated.amountInput) ?: return
        val accountId = validated.accountId ?: return
        val existingLastGenerated = _uiState.value.rules.firstOrNull { it.id == validated.editingRuleId }?.lastGeneratedDate
        val rule = RecurringRule(
            id = validated.editingRuleId ?: 0L,
            type = validated.type,
            amountMinor = amount,
            accountId = accountId,
            categoryId = if (validated.type == TransactionType.TRANSFER) null else validated.categoryId,
            transferToAccountId = if (validated.type == TransactionType.TRANSFER) validated.transferToAccountId else null,
            note = validated.noteInput.trim().ifEmpty { null },
            startDate = validated.startDate,
            endDate = validated.endDate,
            frequency = validated.frequency,
            lastGeneratedDate = existingLastGenerated,
            isActive = validated.isActive,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                recurringRuleRepository.upsert(rule)
                _uiState.update { it.copy(editingRuleId = null, amountInput = "", noteInput = "", isSaving = false).withDefaults().validated() }
            } catch (_: Throwable) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onDelete(rule: RecurringRule) {
        viewModelScope.launch { recurringRuleRepository.delete(rule) }
    }

    private fun observeRules() {
        viewModelScope.launch {
            recurringRuleRepository.observeRecurringRules().collectLatest { rules ->
                _uiState.update { it.copy(rules = rules) }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { state ->
                    val selected = state.accountId?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull { !it.isArchived }?.id
                    state.copy(accounts = accounts, accountId = selected).validated()
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { state ->
                    val selectedCategory = state.categoryId?.takeIf { id -> categories.any { it.id == id } }
                    state.copy(categories = categories, categoryId = selectedCategory).validated()
                }
            }
        }
    }

    private fun RecurringRulesUiState.withDefaults(): RecurringRulesUiState =
        copy(accountId = accountId ?: accounts.firstOrNull()?.id)

    private fun RecurringRulesUiState.validated(): RecurringRulesUiState {
        val amount = parseAmount(amountInput)
        val hasAmount = amount != null && amount.cents > 0
        val hasAccount = accountId != null
        val categoryOk = type == TransactionType.TRANSFER || categoryId != null
        val transferOk = type != TransactionType.TRANSFER || (transferToAccountId != null && transferToAccountId != accountId)
        return copy(canSave = hasAmount && hasAccount && categoryOk && transferOk)
    }

    private fun RecurringRulesUiState.withValidationErrors(): RecurringRulesUiState {
        val amount = parseAmount(amountInput)
        val amountError = when {
            amountInput.trim().isEmpty() -> "Amount is required"
            amount == null || amount.cents <= 0 -> "Amount must be greater than 0"
            else -> null
        }
        val accountError = if (accountId == null) "Account is required" else null
        val categoryError = if (type != TransactionType.TRANSFER && categoryId == null) "Category is required" else null
        val transferError = if (type == TransactionType.TRANSFER) {
            when {
                transferToAccountId == null -> "Destination account is required"
                transferToAccountId == accountId -> "Destination account must differ"
                else -> null
            }
        } else null
        return copy(
            amountError = amountError, accountError = accountError, categoryError = categoryError, transferError = transferError,
            canSave = amountError == null && accountError == null && categoryError == null && transferError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val match = Regex("""^(\d+)(?:\.(\d{0,2}))?$""").matchEntire(trimmed) ?: return null
        val whole = match.groupValues[1].toLongOrNull() ?: return null
        val fracPart = match.groupValues[2]
        val frac = when (fracPart.length) {
            0 -> 0L
            1 -> (fracPart.toLongOrNull() ?: return null) * 10
            2 -> fracPart.toLongOrNull() ?: return null
            else -> return null
        }
        return MoneyMinor(whole * 100 + frac)
    }
}
