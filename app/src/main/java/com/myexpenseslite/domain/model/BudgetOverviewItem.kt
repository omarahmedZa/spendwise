package com.myexpenseslite.domain.model

data class BudgetOverviewItem(
    val budget: Budget,
    val category: Category,
    val period: BudgetPeriod,
    val baseMinor: MoneyMinor,
    val rolloverInMinor: MoneyMinor,
    val availableMinor: MoneyMinor,
    val spentMinor: MoneyMinor,
    val remainingMinor: MoneyMinor,
    val status: BudgetStatus,
)
