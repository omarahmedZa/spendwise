package com.myexpenseslite.presentation.category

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
            } catch (_: Throwable) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onArchive(category: Category) {
        viewModelScope.launch { categoryRepository.upsert(category.copy(isArchived = true)) }
    }

    fun onUnarchive(category: Category) {
        viewModelScope.launch { categoryRepository.upsert(category.copy(isArchived = false)) }
    }

    fun onDelete(category: Category) {
        if (category.id in _uiState.value.blockedCategoryIds) return
        viewModelScope.launch { categoryRepository.delete(category) }
    }

    private fun CategoriesUiState.validated(): CategoriesUiState {
        val nameMissing = nameInput.trim().isEmpty()
        val parentIsSelf = parentId != null && parentId == editingCategoryId
        return copy(canSave = !nameMissing && !parentIsSelf)
    }

    private fun CategoriesUiState.withValidationErrors(): CategoriesUiState {
        val nameError = if (nameInput.trim().isEmpty()) "Name is required" else null
        val parentError = if (parentId != null && parentId == editingCategoryId) "Category cannot be its own parent" else null
        return copy(
            nameError = nameError ?: parentError,
            canSave = nameError == null && parentError == null,
        )
    }
}
