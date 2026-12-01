package com.myexpenseslite.domain.model

import java.time.LocalDate

enum class TemplateDefaultAction {
    SAVE,
    EDIT,
}

enum class TemplateRepeatPlan {
    NONE,
    PERIODIC,
}

data class Template(
    val id: Long = 0L,
    val title: String,
    val type: TransactionType,
    val amountMinor: MoneyMinor,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val defaultAction: TemplateDefaultAction = TemplateDefaultAction.SAVE,
    val repeatPlan: TemplateRepeatPlan = TemplateRepeatPlan.NONE,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val frequency: RecurrenceFrequency? = null,
    val lastGeneratedDate: LocalDate? = null,
    val isActive: Boolean = true,
)
