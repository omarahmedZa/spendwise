package com.myexpenseslite.presentation.recurring

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

data class RecurringRulesUiState(
    val rules: List<RecurringRule> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val editingRuleId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val noteInput: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val frequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY,
    val isActive: Boolean = true,
    val amountError: String? = null,
    val accountError: String? = null,
    val categoryError: String? = null,
    val transferError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
)
