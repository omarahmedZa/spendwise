package com.myexpenseslite.domain.model

import java.time.LocalDate

data class SavingsGoal(
    val id: Long = 0L,
    val name: String,
    val targetAmountMinor: MoneyMinor,
    val savedAmountMinor: MoneyMinor = MoneyMinor.ZERO,
    val deadline: LocalDate? = null,
    val note: String? = null,
)
