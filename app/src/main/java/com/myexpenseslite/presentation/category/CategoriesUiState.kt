package com.myexpenseslite.presentation.category

import com.myexpenseslite.domain.model.Category

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val blockedCategoryIds: Set<Long> = emptySet(),
    val isEditorOpen: Boolean = false,
    val editingCategoryId: Long? = null,
    val nameInput: String = "",
    val parentId: Long? = null,
    val iconInput: String? = null,
    val nameError: String? = null,
    val actionError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
)
