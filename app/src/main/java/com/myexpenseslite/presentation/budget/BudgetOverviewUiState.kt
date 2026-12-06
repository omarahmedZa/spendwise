package com.myexpenseslite.presentation.budget

import com.myexpenseslite.domain.model.BudgetOverviewItem
import com.myexpenseslite.domain.model.BudgetStatus

data class BudgetOverviewUiState(
    val items: List<BudgetOverviewItem> = emptyList(),
    val itemsByStatus: Map<BudgetStatus, List<BudgetOverviewItem>> = emptyMap(),
    val currencyCode: String = "USD",
    val deletingBudgetId: Long? = null,
    val deleteError: String? = null,
)
