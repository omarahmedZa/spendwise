package com.myexpenseslite.presentation.account

import com.myexpenseslite.domain.model.MoneyMinor

/** Per-account roll-up used by the expandable account rows. */
data class AccountBalance(
    val accountId: Long,
    val opening: MoneyMinor,
    val income: MoneyMinor,
    val expense: MoneyMinor,
    val transferredNet: MoneyMinor,
    val current: MoneyMinor,
    val transactionCount: Int = 0,
    val templateCount: Int = 0,
)
