package com.myexpenseslite.domain.model

import java.time.LocalDate

enum class BudgetPeriodType {
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY,
    CUSTOM_RANGE,
}

enum class RolloverMode {
    NONE,
    CARRY_UNUSED,
    CARRY_OVERSPEND,
    BOTH,
}

data class Budget(
    val id: Long = 0L,
    val categoryId: Long,
    val amountMinor: MoneyMinor,
    val periodType: BudgetPeriodType,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val rolloverMode: RolloverMode = RolloverMode.NONE,
) {
    init {
        if (periodType == BudgetPeriodType.CUSTOM_RANGE) {
            val end = requireNotNull(endDate) { "Custom range budget requires endDate" }
            require(!end.isBefore(startDate)) {
                "Custom range budget endDate must be on or after startDate"
            }
        }
    }
}
