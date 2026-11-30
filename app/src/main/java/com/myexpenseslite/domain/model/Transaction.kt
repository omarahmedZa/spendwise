package com.myexpenseslite.domain.model

import java.time.LocalDate

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,
}

data class Transaction(
    val id: Long = 0L,
    val type: TransactionType,
    val amountMinor: MoneyMinor,
    val date: LocalDate,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val recurringRuleId: Long? = null,
    val recurringScheduledDate: LocalDate? = null,
)
