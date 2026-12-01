package com.myexpenseslite.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BudgetEditorViewModel(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        budgetRepository: BudgetRepository,
        categoryRepository: CategoryRepository,
        userPreferencesRepository: UserPreferencesRepository,
    ) : this(budgetRepository, categoryRepository, userPreferencesRepository, { LocalDate.now() })

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(
        BudgetEditorUiState(startDate = defaultStart(today()), currencyCode = currencyCode),
    )
    val uiState: StateFlow<BudgetEditorUiState> = _uiState.asStateFlow()

    init {
        observeCategories()
    }

    fun startEdit(budget: Budget) {
        _uiState.update {
            it.copy(
                budgetId = budget.id,
                amountInput = MoneyFormatter.formatPlain(budget.amountMinor, CurrencyCatalog.get(currencyCode)),
                selectedCategoryId = budget.categoryId,
                periodType = budget.periodType,
                startDate = budget.startDate,
                endDate = budget.endDate,
                rolloverMode = budget.rolloverMode,
                amountError = null,
                categoryError = null,
                dateRangeError = null,
                saveCompleted = false,
            ).validated()
        }
    }

    fun loadBudget(budgetId: Long) {
        if (_uiState.value.budgetId == budgetId) return
        viewModelScope.launch {
            val budget = budgetRepository.observeBudgets()
                .mapNotNull { budgets -> budgets.firstOrNull { it.id == budgetId } }
                .first()
            startEdit(budget)
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amountInput = value, amountError = null).validated() }
    }

    fun onCategorySelect(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, categoryError = null).validated() }
    }

    fun onPeriodTypeSelect(periodType: BudgetPeriodType) {
        _uiState.update { state ->
            val endDate = if (periodType == BudgetPeriodType.CUSTOM_RANGE) {
                state.endDate ?: state.startDate
            } else {
                null
            }
            state.copy(periodType = periodType, endDate = endDate, dateRangeError = null).validated()
        }
    }

    fun onStartDateChange(date: LocalDate) {
        _uiState.update { state ->
            val endDate = if (state.periodType == BudgetPeriodType.CUSTOM_RANGE) {
                val currentEnd = state.endDate ?: date
                if (currentEnd.isBefore(date)) date else currentEnd
            } else {
                state.endDate
            }
            state.copy(startDate = date, endDate = endDate, dateRangeError = null).validated()
        }
    }

    fun onEndDateChange(date: LocalDate) {
        _uiState.update { it.copy(endDate = date, dateRangeError = null).validated() }
    }

    fun onRolloverModeSelect(mode: RolloverMode) {
        _uiState.update { it.copy(rolloverMode = mode).validated() }
    }

    fun onSave() {
        val current = _uiState.value.validated()
        val validated = current.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return

        val amount = parseAmount(validated.amountInput) ?: return
        val categoryId = validated.selectedCategoryId ?: return
        val endDate = if (validated.periodType == BudgetPeriodType.CUSTOM_RANGE) validated.endDate else null

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                budgetRepository.upsert(
                    Budget(
                        id = validated.budgetId ?: 0L,
                        categoryId = categoryId,
                        amountMinor = amount,
                        periodType = validated.periodType,
                        startDate = validated.startDate,
                        endDate = endDate,
                        rolloverMode = validated.rolloverMode,
                    ),
                )
                _uiState.update { it.copy(isSaving = false, saveCompleted = true) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveCompleted = false,
                        saveError = t.message ?: "Failed to save budget",
                    )
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { it.copy(categories = categories).validated() }
            }
        }
    }

    private fun BudgetEditorUiState.validated(): BudgetEditorUiState {
        val amount = parseAmount(amountInput)
        val hasAmount = amount != null && amount.cents > 0
        val hasCategory = selectedCategoryId != null
        val validRange = if (periodType == BudgetPeriodType.CUSTOM_RANGE) {
            val end = endDate
            end != null && !end.isBefore(startDate)
        } else {
            true
        }
        return copy(canSave = hasAmount && hasCategory && validRange)
    }

    private fun BudgetEditorUiState.withValidationErrors(): BudgetEditorUiState {
        val amount = parseAmount(amountInput)
        val amountError = when {
            amountInput.trim().isEmpty() -> "Amount is required"
            amount == null || amount.cents <= 0 -> "Amount must be greater than 0"
            else -> null
        }
        val categoryError = if (selectedCategoryId == null) "Category is required" else null
        val dateRangeError = if (periodType == BudgetPeriodType.CUSTOM_RANGE) {
            val end = endDate
            when {
                end == null -> "End date is required"
                end.isBefore(startDate) -> "End date must be on or after start date"
                else -> null
            }
        } else {
            null
        }
        return copy(
            amountError = amountError,
            categoryError = categoryError,
            dateRangeError = dateRangeError,
            canSave = amountError == null && categoryError == null && dateRangeError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? =
        MoneyFormatter.parseToMinor(input, fractionDigits)

    companion object {
        private fun defaultStart(today: LocalDate): LocalDate = today.withDayOfMonth(1)
    }
}
