package com.myexpenseslite.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.usecase.ObserveBudgetOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class BudgetOverviewViewModel(
    private val observeBudgetOverviewUseCase: ObserveBudgetOverviewUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        observeBudgetOverviewUseCase: ObserveBudgetOverviewUseCase,
        userPreferencesRepository: UserPreferencesRepository,
    ) : this(observeBudgetOverviewUseCase, userPreferencesRepository, { LocalDate.now() })

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()

    private val _uiState = MutableStateFlow(BudgetOverviewUiState(currencyCode = currencyCode))
    val uiState: StateFlow<BudgetOverviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeBudgetOverviewUseCase.execute(today()).collectLatest { items ->
                _uiState.value = BudgetOverviewUiState(
                    items = items,
                    itemsByStatus = items.groupBy { it.status },
                    currencyCode = currencyCode,
                )
            }
        }
    }
}
