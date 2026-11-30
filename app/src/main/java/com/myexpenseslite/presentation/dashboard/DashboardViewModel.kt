package com.myexpenseslite.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.usecase.ObserveBudgetOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class DashboardViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    observeBudgetOverviewUseCase: ObserveBudgetOverviewUseCase,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.observeTransactions(),
        accountRepository.observeAccounts(),
        categoryRepository.observeCategories(),
        observeBudgetOverviewUseCase.execute(today),
    ) { transactions, accounts, categories, budgetItems ->
        val accountsById = accounts.associateBy { it.id }
        val categoriesById = categories.associateBy { it.id }
        val monthStart = today.withDayOfMonth(1)
        val monthEnd = today.withDayOfMonth(today.lengthOfMonth())

        val monthTransactions = transactions.filter { !it.date.isBefore(monthStart) && !it.date.isAfter(monthEnd) }
        val monthExpenseTotal = monthTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }
        val monthIncomeTotal = monthTransactions
            .filter { it.type == TransactionType.INCOME }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }

        val recent = transactions
            .sortedWith(compareByDescending<com.myexpenseslite.domain.model.Transaction> { it.date }.thenByDescending { it.id })
            .take(5)
            .map { tx ->
                DashboardRecentTransaction(
                    transaction = tx,
                    accountName = accountsById[tx.accountId]?.name ?: "Unknown account",
                    categoryName = tx.categoryId?.let { categoriesById[it]?.name },
                )
            }

        DashboardUiState(
            recentTransactions = recent,
            budgetItems = budgetItems,
            monthExpenseTotal = monthExpenseTotal,
            monthIncomeTotal = monthIncomeTotal,
            currencyCode = userPreferencesRepository.getCurrencyCode(),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(currencyCode = userPreferencesRepository.getCurrencyCode()),
    )
}
