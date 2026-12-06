package com.myexpenseslite.presentation.savings

import com.myexpenseslite.domain.model.SavingsGoal

data class SavingsUiState(
    val goals: List<SavingsGoal> = emptyList(),
    val isEditorOpen: Boolean = false,
    val editingGoalId: Long? = null,
    val nameInput: String = "",
    val targetInput: String = "",
    val savedInput: String = "",
    val deadlineInput: String = "",
    val noteInput: String = "",
    val nameError: String? = null,
    val targetError: String? = null,
    val savedError: String? = null,
    val deadlineError: String? = null,
    val currencyCode: String = "USD",
    val actionError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
)
