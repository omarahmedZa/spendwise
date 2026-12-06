package com.myexpenseslite.presentation.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import com.myexpenseslite.domain.usecase.SaveTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TemplatesViewModel(
    private val templateRepository: TemplateRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val saveTransactionUseCase: SaveTransactionUseCase,
    private val getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val today: () -> LocalDate,
) : ViewModel() {

    @Inject
    constructor(
        templateRepository: TemplateRepository,
        accountRepository: AccountRepository,
        categoryRepository: CategoryRepository,
        saveTransactionUseCase: SaveTransactionUseCase,
        getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
        userPreferencesRepository: UserPreferencesRepository,
    ) : this(
        templateRepository = templateRepository,
        accountRepository = accountRepository,
        categoryRepository = categoryRepository,
        saveTransactionUseCase = saveTransactionUseCase,
        getApplicableBudgetsUseCase = getApplicableBudgetsUseCase,
        userPreferencesRepository = userPreferencesRepository,
        today = { LocalDate.now() },
    )

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(
        TemplatesUiState(startDate = today(), currencyCode = currencyCode),
    )
    val uiState: StateFlow<TemplatesUiState> = _uiState.asStateFlow()

    init {
        observeTemplates()
        observeAccounts()
        observeCategories()
    }

    private fun observeTemplates() {
        viewModelScope.launch {
            templateRepository.observeTemplates().collectLatest { templates ->
                _uiState.update { it.copy(templates = templates) }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { state ->
                    val selected = state.selectedAccountId?.takeIf { id ->
                        accounts.any {
                            it.id == id && (!it.isArchived || state.editingTemplateId != null)
                        }
                    } ?: accounts.firstOrNull { !it.isArchived }?.id
                        ?: accounts.firstOrNull()?.id
                    state.copy(accounts = accounts, selectedAccountId = selected).validated()
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { it.copy(categories = categories).validated() }
            }
        }
    }

    fun startCreate() {
        _uiState.update { state ->
            state.copy(
                isFormOpen = true,
                editingTemplateId = null,
                editingLastGeneratedDate = null,
                titleInput = "",
                amountInput = "",
                type = TransactionType.EXPENSE,
                selectedCategoryId = null,
                transferToAccountId = null,
                noteInput = "",
                defaultAction = TemplateDefaultAction.SAVE,
                repeatPlan = TemplateRepeatPlan.NONE,
                frequency = null,
                isActive = true,
                startDate = today(),
                endDate = null,
                categoryError = null,
                selectedAccountId = state.accounts.firstOrNull { !it.isArchived }?.id
                    ?: state.accounts.firstOrNull()?.id,
            ).validated()
        }
    }

    fun startEdit(template: Template) {
        _uiState.update { state ->
            state.copy(
                isFormOpen = true,
                editingTemplateId = template.id,
                editingLastGeneratedDate = template.lastGeneratedDate,
                titleInput = template.title,
                amountInput = MoneyFormatter.formatPlain(template.amountMinor, CurrencyCatalog.get(currencyCode)),
                type = template.type,
                selectedAccountId = template.accountId,
                selectedCategoryId = template.categoryId,
                transferToAccountId = template.transferToAccountId,
                noteInput = template.note.orEmpty(),
                defaultAction = template.defaultAction,
                repeatPlan = template.repeatPlan,
                frequency = template.frequency,
                isActive = template.isActive,
                startDate = template.startDate ?: today(),
                endDate = template.endDate,
                categoryError = null,
            ).validated()
        }
    }

    fun closeForm() {
        _uiState.update {
            it.copy(
                isFormOpen = false,
                editingTemplateId = null,
                editingLastGeneratedDate = null,
                categoryError = null,
            ).validated()
        }
    }

    fun onTitleChange(value: String) { _uiState.update { it.copy(titleInput = value).validated() } }
    fun onAmountChange(value: String) { _uiState.update { it.copy(amountInput = value).validated() } }
    fun onTypeChange(value: TransactionType) {
        _uiState.update {
            it.copy(
                type = value,
                selectedCategoryId = if (value == TransactionType.TRANSFER) null else it.selectedCategoryId,
                transferToAccountId = if (value == TransactionType.TRANSFER) it.transferToAccountId else null,
                categoryError = if (value == TransactionType.TRANSFER) null else it.categoryError,
            ).validated()
        }
    }
    fun onAccountChange(value: Long) { _uiState.update { it.copy(selectedAccountId = value).validated() } }
    fun onCategoryChange(value: Long?) { _uiState.update { it.copy(selectedCategoryId = value, categoryError = null).validated() } }
    fun onTransferToAccountChange(value: Long?) { _uiState.update { it.copy(transferToAccountId = value).validated() } }
    fun onNoteChange(value: String) { _uiState.update { it.copy(noteInput = value).validated() } }
    fun onDefaultActionChange(value: TemplateDefaultAction) { _uiState.update { it.copy(defaultAction = value).validated() } }
    fun onRepeatPlanChange(value: TemplateRepeatPlan) {
        _uiState.update {
            it.copy(
                repeatPlan = value,
                frequency = if (value == TemplateRepeatPlan.PERIODIC) it.frequency ?: RecurrenceFrequency.MONTHLY else null,
            ).validated()
        }
    }
    fun onFrequencyChange(value: RecurrenceFrequency?) { _uiState.update { it.copy(frequency = value).validated() } }
    fun onActiveChange(value: Boolean) { _uiState.update { it.copy(isActive = value).validated() } }
    fun onStartDateChange(value: LocalDate) { _uiState.update { it.copy(startDate = value).validated() } }
    fun onEndDateChange(value: LocalDate?) { _uiState.update { it.copy(endDate = value).validated() } }

    fun onSaveTemplate() {
        val validated = _uiState.value.validated()
        val state = validated.copy(formError = validated.validationMessage())
        _uiState.value = state
        if (!state.canSave || state.isSaving) return
        val amount = parseAmount(state.amountInput) ?: return
        val accountId = state.selectedAccountId ?: return
        val title = state.titleInput.trim()
        if (title.isEmpty()) return

        val template = Template(
            id = state.editingTemplateId ?: 0L,
            title = title,
            type = state.type,
            amountMinor = amount,
            accountId = accountId,
            categoryId = if (state.type == TransactionType.TRANSFER) null else state.selectedCategoryId,
            transferToAccountId = if (state.type == TransactionType.TRANSFER) state.transferToAccountId else null,
            note = state.noteInput.trim().ifEmpty { null },
            defaultAction = state.defaultAction,
            repeatPlan = state.repeatPlan,
            startDate = if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) state.startDate else null,
            endDate = if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) state.endDate else null,
            frequency = if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) state.frequency else null,
            lastGeneratedDate = if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) state.editingLastGeneratedDate else null,
            isActive = if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) state.isActive else true,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, actionError = null) }
            try {
                templateRepository.upsert(template)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isFormOpen = false,
                        editingTemplateId = null,
                        editingLastGeneratedDate = null,
                        titleInput = "",
                        amountInput = "",
                        noteInput = "",
                        selectedCategoryId = null,
                        transferToAccountId = null,
                        repeatPlan = TemplateRepeatPlan.NONE,
                        frequency = null,
                        categoryError = null,
                    ).validated()
                }
            } catch (_: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = "Could not save template.",
                    ).validated()
                }
            }
        }
    }

    fun deleteTemplate(template: Template) {
        viewModelScope.launch {
            try {
                templateRepository.delete(template)
                _uiState.update { it.copy(actionError = null) }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update { it.copy(actionError = "Could not delete template: ${t.message ?: "unexpected error"}") }
            }
        }
    }

    fun applyTemplate(template: Template) {
        val account = _uiState.value.accounts.firstOrNull { it.id == template.accountId }
        if (account == null || account.isArchived) {
            _uiState.update {
                it.copy(
                    actionError = "This template uses an archived account. Edit the template first.",
                )
            }
            return
        }
        val category = template.categoryId?.let { id -> _uiState.value.categories.firstOrNull { it.id == id } }
        if (template.type != TransactionType.TRANSFER && category?.isArchived == true) {
            _uiState.update {
                it.copy(actionError = "This template uses an archived category. Edit the template first.")
            }
            return
        }
        if (template.type == TransactionType.TRANSFER) {
            val destination = template.transferToAccountId?.let { id ->
                _uiState.value.accounts.firstOrNull { it.id == id }
            }
            if (destination == null || destination.isArchived) {
                _uiState.update {
                    it.copy(actionError = "This template uses an archived destination account. Edit the template first.")
                }
                return
            }
        }
        if (template.defaultAction == TemplateDefaultAction.EDIT) {
            _uiState.update {
                it.copy(
                    editApplyRequest = TemplateEditApplyRequest(
                        type = template.type,
                        amountMinor = template.amountMinor,
                        amountInput = MoneyFormatter.formatPlain(template.amountMinor, CurrencyCatalog.get(currencyCode)),
                        accountId = template.accountId,
                        categoryId = template.categoryId,
                        transferToAccountId = template.transferToAccountId,
                        note = template.note,
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                val warning = try {
                    computeOverBudgetWarning(template)
                } catch (_: Throwable) {
                    null
                }
                saveTransactionUseCase(
                    Transaction(
                        type = template.type,
                        amountMinor = template.amountMinor,
                        date = today(),
                        accountId = template.accountId,
                        categoryId = template.categoryId,
                        transferToAccountId = template.transferToAccountId,
                        note = template.note,
                    ),
                )
                _uiState.update { it.copy(applyWarning = warning, actionError = null) }
            } catch (_: Throwable) {
                _uiState.update { it.copy(actionError = "Could not apply template.") }
            }
        }
    }

    fun onApplyWarningConsumed() { _uiState.update { it.copy(applyWarning = null) } }
    fun onEditApplyConsumed() { _uiState.update { it.copy(editApplyRequest = null) } }
    fun onActionErrorConsumed() { _uiState.update { it.copy(actionError = null) } }

    private suspend fun computeOverBudgetWarning(template: Template): String? {
        if (template.type != TransactionType.EXPENSE) return null
        val categoryId = template.categoryId ?: return null
        val applicable = getApplicableBudgetsUseCase.execute(categoryId, today()).first()
        if (applicable.isEmpty()) return null
        val primary = applicable.firstOrNull { it.scope == BudgetScope.DIRECT }
            ?: applicable.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        val secondary = if (primary?.scope == BudgetScope.DIRECT) {
            applicable.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        } else {
            null
        }
        val primaryImpact = primary?.impactFor(template.amountMinor)
        val secondaryImpact = secondary?.impactFor(template.amountMinor)
        return primaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Over budget by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        } ?: secondaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Parent budget over by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        }
    }

    private fun TemplatesUiState.validated(): TemplatesUiState {
        val amount = parseAmount(amountInput)
        val titleOk = titleInput.trim().isNotEmpty()
        val amountOk = amount != null && amount.cents > 0
        val accountOk = selectedAccountId != null
        val categoryOk = type == TransactionType.TRANSFER || selectedCategoryId != null
        val typeOk = when (type) {
            TransactionType.TRANSFER -> transferToAccountId != null && transferToAccountId != selectedAccountId
            else -> categoryOk
        }
        val repeatOk = when (repeatPlan) {
            TemplateRepeatPlan.NONE -> true
            TemplateRepeatPlan.PERIODIC -> frequency != null
        }
        val dateRangeError = if (
            repeatPlan == TemplateRepeatPlan.PERIODIC &&
            endDate != null &&
            endDate.isBefore(startDate)
        ) {
            "End date must be on or after the start date"
        } else {
            null
        }
        return copy(
            categoryError = if (!categoryOk) "Category required" else null,
            dateRangeError = dateRangeError,
            formError = null,
            canSave = titleOk && amountOk && accountOk && typeOk && repeatOk &&
                dateRangeError == null && !isSaving,
        )
    }

    private fun TemplatesUiState.validationMessage(): String? {
        val amount = parseAmount(amountInput)
        return when {
            titleInput.trim().isEmpty() -> "Title is required"
            amount == null || amount.cents <= 0 -> "Amount must be greater than 0"
            selectedAccountId == null -> "Account is required"
            type == TransactionType.TRANSFER && transferToAccountId == null ->
                "Destination account is required"
            type == TransactionType.TRANSFER && transferToAccountId == selectedAccountId ->
                "Destination account must differ"
            type != TransactionType.TRANSFER && selectedCategoryId == null -> "Category is required"
            repeatPlan == TemplateRepeatPlan.PERIODIC && frequency == null -> "Frequency is required"
            repeatPlan == TemplateRepeatPlan.PERIODIC && endDate != null && endDate.isBefore(startDate) ->
                "End date must be on or after the start date"
            else -> null
        }
    }

    private fun parseAmount(input: String): MoneyMinor? =
        MoneyFormatter.parseToMinor(input, fractionDigits)
}
