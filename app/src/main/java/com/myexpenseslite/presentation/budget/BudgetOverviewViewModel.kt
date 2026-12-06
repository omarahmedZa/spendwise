package com.myexpenseslite.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.usecase.ObserveBudgetOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class BudgetOverviewViewModel(
    private val observeBudgetOverviewUseCase: ObserveBudgetOverviewUseCase,
    private val budgetRepository: BudgetRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        observeBudgetOverviewUseCase: ObserveBudgetOverviewUseCase,
        budgetRepository: BudgetRepository,
        userPreferencesRepository: UserPreferencesRepository,
    ) : this(observeBudgetOverviewUseCase, budgetRepository, userPreferencesRepository, { LocalDate.now() })

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()

    private val _uiState = MutableStateFlow(BudgetOverviewUiState(currencyCode = currencyCode))
    val uiState: StateFlow<BudgetOverviewUiState> = _uiState.asStateFlow()

    fun deleteBudget(id: Long) {
        if (_uiState.value.deletingBudgetId != null) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(deletingBudgetId = id, deleteError = null)
            try {
                val budget = observeBudgetOverviewUseCase.execute(today()).first()
                    .firstOrNull { it.budget.id == id }
                    ?.budget
                    ?: budgetRepository.observeBudgets().first().firstOrNull { it.id == id }
                if (budget != null) budgetRepository.delete(budget)
                _uiState.value = _uiState.value.copy(deletingBudgetId = null, deleteError = null)
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(
                    deletingBudgetId = null,
                    deleteError = "Could not delete budget: ${t.message ?: "unexpected error"}",
                )
            }
        }
    }

    init {
        viewModelScope.launch {
            observeBudgetOverviewUseCase.execute(today()).collectLatest { items ->
                _uiState.update {
                    it.copy(
                        items = items,
                        itemsByStatus = items.groupBy { item -> item.status },
                        currencyCode = currencyCode,
                    )
                }
            }
        }
    }
}
