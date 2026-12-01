package com.myexpenseslite.presentation.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import com.myexpenseslite.domain.usecase.SaveTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddExpenseViewModel(
    private val getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
    private val saveTransactionUseCase: SaveTransactionUseCase,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
        saveTransactionUseCase: SaveTransactionUseCase,
        accountRepository: AccountRepository,
        categoryRepository: CategoryRepository,
    ) : this(
        getApplicableBudgetsUseCase,
        saveTransactionUseCase,
        accountRepository,
        categoryRepository,
        { LocalDate.now() },
    )

    private val _uiState = MutableStateFlow(
        AddExpenseUiState(date = today(), dateInput = today().toString()),
    )
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    private var budgetsJob: Job? = null

    init {
        observeAccounts()
        observeCategories()
    }

    fun onAmountChange(value: String) {
        _uiState.update { state ->
            val draft = parseAmount(value)
            state.copy(amountInput = value).withImpacts(draft)
        }
    }

    fun onDateChange(value: String) {
        val parsed = runCatching { LocalDate.parse(value.trim()) }.getOrNull()
        if (parsed == null) {
            _uiState.update {
                it.copy(
                    dateInput = value,
                    dateError = "Invalid date (YYYY-MM-DD)",
                    applicableBudgets = emptyList(),
                    primaryImpact = null,
                    secondaryParentImpact = null,
                    overBudgetWarning = null,
                ).withImpacts(parseAmount(it.amountInput))
            }
            budgetsJob?.cancel()
            return
        }
        _uiState.update { it.copy(dateInput = value, date = parsed, dateError = null) }
        val categoryId = _uiState.value.selectedCategoryId
        if (categoryId != null) subscribeBudgets(categoryId, parsed)
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(noteInput = value) }
    }

    fun onCategorySelect(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        val date = _uiState.value.date
        subscribeBudgets(categoryId, date)
    }

    fun onAccountSelect(accountId: Long) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun setInitialAccountId(accountId: Long?) {
        if (accountId == null) return
        _uiState.update { state ->
            if (state.accounts.any { it.id == accountId }) {
                state.copy(selectedAccountId = accountId)
            } else {
                state.copy(selectedAccountId = accountId)
            }
        }
    }

    fun onSave() {
        val state = _uiState.value
        val amount = parseAmount(state.amountInput) ?: return
        val categoryId = state.selectedCategoryId ?: return
        val accountId = state.selectedAccountId ?: return
        if (state.dateError != null || state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            saveTransactionUseCase(
                Transaction(
                    type = TransactionType.EXPENSE,
                    amountMinor = amount,
                    date = state.date,
                    accountId = accountId,
                    categoryId = categoryId,
                    note = state.noteInput.trim().ifEmpty { null },
                ),
            )
            _uiState.update { it.copy(isSaving = false, saveCompleted = true) }
        }
    }

    private fun subscribeBudgets(categoryId: Long, date: LocalDate) {
        budgetsJob?.cancel()
        budgetsJob = viewModelScope.launch {
            getApplicableBudgetsUseCase.execute(categoryId, date).collectLatest { budgets ->
                _uiState.update { state ->
                    val draft = parseAmount(state.amountInput)
                    state.copy(applicableBudgets = budgets).withImpacts(draft)
                }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { state ->
                    val selected = state.selectedAccountId?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull { !it.isArchived }?.id
                    state.copy(accounts = accounts, selectedAccountId = selected)
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
    }

    private fun AddExpenseUiState.withImpacts(draft: MoneyMinor?): AddExpenseUiState {
        val primary = applicableBudgets.firstOrNull { it.scope == BudgetScope.DIRECT }
            ?: applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        val secondary = if (primary?.scope == BudgetScope.DIRECT) {
            applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        } else {
            null
        }
        val primaryImpact = draft?.let { primary?.impactFor(it) }
        val secondaryImpact = draft?.let { secondary?.impactFor(it) }
        val warning = primaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Over budget by ${impact.overBy.formatPlain()}"
        } ?: secondaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Parent budget over by ${impact.overBy.formatPlain()}"
        }

        return copy(
            primaryImpact = primaryImpact,
            secondaryParentImpact = secondaryImpact,
            overBudgetWarning = warning,
            canSave = draft != null && draft.cents > 0 && selectedCategoryId != null && selectedAccountId != null && dateError == null,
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
        val cents = whole * 100 + frac
        return MoneyMinor(cents)
    }
}
