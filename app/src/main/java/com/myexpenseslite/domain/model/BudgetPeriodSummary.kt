package com.myexpenseslite.domain.model

data class BudgetPeriodSummary(
    val budgetId: Long,
    val categoryId: Long,
    val period: BudgetPeriod,
    val baseMinor: MoneyMinor,
    val rolloverMinor: MoneyMinor,
    val availableMinor: MoneyMinor,
    val spentMinor: MoneyMinor,
    val remainingMinor: MoneyMinor,
)
