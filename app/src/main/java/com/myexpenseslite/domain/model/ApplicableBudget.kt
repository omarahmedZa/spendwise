package com.myexpenseslite.domain.model

import com.myexpenseslite.domain.service.BudgetCalculator

enum class BudgetScope {
    DIRECT,
    ANCESTOR_ROLLUP,
}

data class ApplicableBudget(
    val budget: Budget,
    val category: Category,
    val scope: BudgetScope,
    val summary: BudgetPeriodSummary,
) {
    fun impactFor(draftExpense: MoneyMinor): BudgetImpact =
        BudgetCalculator().impact(summary, draftExpense)
}
