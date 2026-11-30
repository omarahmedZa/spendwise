package com.myexpenseslite.presentation.expense

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.Category
import java.time.LocalDate

data class AddExpenseUiState(
    val amountInput: String = "",
    val selectedCategoryId: Long? = null,
    val selectedAccountId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val applicableBudgets: List<ApplicableBudget> = emptyList(),
    val primaryImpact: BudgetImpact? = null,
    val secondaryParentImpact: BudgetImpact? = null,
    val overBudgetWarning: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
    val saveCompleted: Boolean = false,
)
