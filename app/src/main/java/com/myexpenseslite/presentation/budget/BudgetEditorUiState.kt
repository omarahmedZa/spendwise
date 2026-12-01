package com.myexpenseslite.presentation.budget

import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.RolloverMode
import java.time.LocalDate

data class BudgetEditorUiState(
    val budgetId: Long? = null,
    val amountInput: String = "",
    val selectedCategoryId: Long? = null,
    val periodType: BudgetPeriodType = BudgetPeriodType.MONTHLY,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val rolloverMode: RolloverMode = RolloverMode.NONE,
    val categories: List<Category> = emptyList(),
    val amountError: String? = null,
    val categoryError: String? = null,
    val dateRangeError: String? = null,
    val saveError: String? = null,
    val currencyCode: String = "USD",
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
    val saveCompleted: Boolean = false,
)
