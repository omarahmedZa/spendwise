package com.myexpenseslite.presentation.template

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

data class TemplateEditApplyRequest(
    val type: TransactionType,
    val amountMinor: MoneyMinor,
    val amountInput: String,
    val accountId: Long,
    val categoryId: Long?,
    val transferToAccountId: Long?,
    val note: String?,
)

data class TemplatesUiState(
    val templates: List<Template> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val currencyCode: String = "USD",
    // form
    val isFormOpen: Boolean = false,
    val editingTemplateId: Long? = null,
    val editingLastGeneratedDate: LocalDate? = null,
    val titleInput: String = "",
    val amountInput: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val selectedAccountId: Long? = null,
    val selectedCategoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val noteInput: String = "",
    val defaultAction: TemplateDefaultAction = TemplateDefaultAction.SAVE,
    val repeatPlan: TemplateRepeatPlan = TemplateRepeatPlan.NONE,
    val frequency: RecurrenceFrequency? = null,
    val isActive: Boolean = true,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val categoryError: String? = null,
    val formError: String? = null,
    val dateRangeError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
    // apply
    val applyWarning: String? = null,
    val editApplyRequest: TemplateEditApplyRequest? = null,
    val actionError: String? = null,
)
