package com.myexpenseslite.presentation.category

import android.util.Log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val templateRepository: TemplateRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                categoryRepository.observeCategories(),
                transactionRepository.observeTransactions(),
                budgetRepository.observeBudgets(),
                templateRepository.observeTemplates(),
            ) { categories, transactions, budgets, templates ->
                val referenced = buildSet {
                    addAll(transactions.mapNotNull { it.categoryId })
                    addAll(budgets.map { it.categoryId })
                    addAll(templates.mapNotNull { it.categoryId })
                    addAll(categories.mapNotNull { it.parentId })
                }
                categories to referenced
            }.collect { (categories, blocked) ->
                _uiState.update {
                    it.copy(categories = categories, blockedCategoryIds = blocked).validated()
                }
            }
        }
    }

    fun startCreate(parentId: Long? = null) {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingCategoryId = null,
                nameInput = "",
                parentId = parentId,
                iconInput = null,
                nameError = null,
            ).validated()
        }
    }

    fun startEdit(category: Category) {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingCategoryId = category.id,
                nameInput = category.name,
                parentId = category.parentId,
                iconInput = category.icon,
                nameError = null,
            ).validated()
        }
    }

    fun onCancel() {
        _uiState.update {
            it.copy(
                isEditorOpen = false,
                editingCategoryId = null,
                nameInput = "",
                parentId = null,
                iconInput = null,
                nameError = null,
            ).validated()
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(nameInput = value, nameError = null).validated() }
    }

    fun onParentChange(parentId: Long?) {
        _uiState.update { it.copy(parentId = parentId).validated() }
    }

    fun onIconChange(icon: String?) {
        _uiState.update { it.copy(iconInput = icon).validated() }
    }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val parentId = validated.parentId?.takeIf { it != validated.editingCategoryId }
        val existing = validated.categories.firstOrNull { it.id == validated.editingCategoryId }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                categoryRepository.upsert(
                    Category(
                        id = validated.editingCategoryId ?: 0L,
                        name = validated.nameInput.trim(),
                        parentId = parentId,
                        isArchived = existing?.isArchived ?: false,
                        icon = validated.iconInput,
                    ),
                )
                _uiState.update {
                    it.copy(
                        isEditorOpen = false,
                        editingCategoryId = null,
                        nameInput = "",
                        parentId = null,
                        iconInput = null,
                        nameError = null,
                        isSaving = false,
                    ).validated()
                }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        nameError = "Could not save category: ${t.message ?: "unexpected error"}",
                    )
                }
            }
        }
    }

    fun onArchive(category: Category) {
        viewModelScope.launch { archive(category, true) }
    }

    fun onUnarchive(category: Category) {
        viewModelScope.launch { archive(category, false) }
    }

    private suspend fun archive(category: Category, archived: Boolean) {
        try {
            categoryRepository.upsert(category.copy(isArchived = archived))
            _uiState.update { it.copy(actionError = null) }
        } catch (t: kotlinx.coroutines.CancellationException) {
            throw t
        } catch (t: Throwable) {
            Log.e("Spendwise", "Could not change category archive state", t)
            _uiState.update {
                it.copy(actionError = "Could not update category: ${t.message ?: "unexpected error"}")
            }
        }
    }

    fun onDelete(category: Category) {
        if (category.id in _uiState.value.blockedCategoryIds) return
        viewModelScope.launch {
            try {
                categoryRepository.delete(category)
                _uiState.update { it.copy(actionError = null) }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                Log.e("Spendwise", "Could not delete category", t)
                _uiState.update {
                    it.copy(actionError = "Could not delete category: ${t.message ?: "unexpected error"}")
                }
            }
        }
    }

    private fun CategoriesUiState.validated(): CategoriesUiState {
        val nameMissing = nameInput.trim().isEmpty()
        return copy(canSave = !nameMissing && !parentCreatesCycle())
    }

    private fun CategoriesUiState.parentCreatesCycle(): Boolean {
        val proposed = parentId ?: return false
        val edited = editingCategoryId ?: return false
        if (proposed == edited) return true
        val byId = categories.associateBy { it.id }
        val visited = mutableSetOf<Long>()
        var cursor: Long? = proposed
        while (cursor != null) {
            if (cursor == edited) return true
            if (!visited.add(cursor)) return true
            cursor = byId[cursor]?.parentId
        }
        return false
    }

    private fun CategoriesUiState.withValidationErrors(): CategoriesUiState {
        val nameError = if (nameInput.trim().isEmpty()) "Name is required" else null
        val parentError = when {
            parentId == null -> null
            parentId == editingCategoryId -> "Category cannot be its own parent"
            parentCreatesCycle() -> "Category cannot be moved under its own subcategory"
            else -> null
        }
        return copy(
            nameError = nameError ?: parentError,
            canSave = nameError == null && parentError == null,
        )
    }
}
