package com.myexpenseslite.presentation.dashboard

import com.myexpenseslite.domain.model.BudgetOverviewItem
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction

data class DashboardRecentTransaction(
    val transaction: Transaction,
    val accountName: String,
    val categoryName: String?,
)

data class DashboardUiState(
    val recentTransactions: List<DashboardRecentTransaction> = emptyList(),
    val budgetItems: List<BudgetOverviewItem> = emptyList(),
    val monthExpenseTotal: MoneyMinor = MoneyMinor.ZERO,
    val monthIncomeTotal: MoneyMinor = MoneyMinor.ZERO,
    val currencyCode: String = "USD",
    val isLoading: Boolean = true,
)
