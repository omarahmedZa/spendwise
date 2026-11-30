package com.myexpenseslite.domain.model

import java.time.LocalDate

data class BudgetPeriod(
    val start: LocalDate,
    val end: LocalDate,
    val label: String,
)
