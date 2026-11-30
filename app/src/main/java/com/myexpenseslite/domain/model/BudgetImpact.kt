package com.myexpenseslite.domain.model

data class BudgetImpact(
    val remainingNow: MoneyMinor,
    val remainingAfter: MoneyMinor,
    val isOverBudget: Boolean,
    val overBy: MoneyMinor,
)
