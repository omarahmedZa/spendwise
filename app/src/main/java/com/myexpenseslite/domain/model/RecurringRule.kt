package com.myexpenseslite.domain.model

import java.time.LocalDate

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY,
}

data class RecurringRule(
    val id: Long = 0L,
    val type: TransactionType,
    val amountMinor: MoneyMinor,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val frequency: RecurrenceFrequency,
    val lastGeneratedDate: LocalDate? = null,
    val isActive: Boolean = true,
)
