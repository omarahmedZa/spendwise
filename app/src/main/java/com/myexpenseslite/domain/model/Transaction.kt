package com.myexpenseslite.domain.model

import java.time.LocalDate
import java.time.LocalTime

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
    val time: LocalTime? = null,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val templateId: Long? = null,
    val templateScheduledDate: LocalDate? = null,
)
