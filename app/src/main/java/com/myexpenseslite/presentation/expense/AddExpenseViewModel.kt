package com.myexpenseslite.presentation.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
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
    private val userPreferencesRepository: UserPreferencesRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
        saveTransactionUseCase: SaveTransactionUseCase,
        accountRepository: AccountRepository,
        categoryRepository: CategoryRepository,
        userPreferencesRepository: UserPreferencesRepository,
    ) : this(
        getApplicableBudgetsUseCase,
        saveTransactionUseCase,
        accountRepository,
        categoryRepository,
        userPreferencesRepository,
        { LocalDate.now() },
    )

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(
        AddExpenseUiState(
            date = today(),
            dateInput = today().toString(),
            currencyCode = currencyCode,
        ),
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
            "Over budget by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        } ?: secondaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Parent budget over by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        }

        return copy(
            primaryImpact = primaryImpact,
            secondaryParentImpact = secondaryImpact,
            overBudgetWarning = warning,
            canSave = draft != null && draft.cents > 0 && selectedCategoryId != null && selectedAccountId != null && dateError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? =
        MoneyFormatter.parseToMinor(input, fractionDigits)
}
