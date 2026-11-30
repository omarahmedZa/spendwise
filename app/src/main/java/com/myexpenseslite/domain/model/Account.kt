package com.myexpenseslite.domain.model

data class Account(
    val id: Long = 0L,
    val name: String,
    val initialBalanceMinor: MoneyMinor = MoneyMinor.ZERO,
    val isArchived: Boolean = false,
)
