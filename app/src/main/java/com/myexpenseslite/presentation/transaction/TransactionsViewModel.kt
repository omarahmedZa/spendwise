package com.myexpenseslite.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
    private val today: () -> LocalDate,
    private val nowTime: () -> LocalTime,
) : ViewModel() {

    @Inject
    constructor(
        transactionRepository: TransactionRepository,
        accountRepository: AccountRepository,
        categoryRepository: CategoryRepository,
        userPreferencesRepository: UserPreferencesRepository,
        getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase,
    ) : this(
        transactionRepository,
        accountRepository,
        categoryRepository,
        userPreferencesRepository,
        getApplicableBudgetsUseCase,
        { LocalDate.now() },
        { LocalTime.now() },
    )

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(
        TransactionsUiState(
            date = today(),
            currencyCode = currencyCode,
        ),
    )
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    private var budgetsJob: Job? = null

    init {
        observeTransactions()
        observeAccounts()
        observeCategories()
    }

    fun selectScopeAccount(accountId: Long) {
        _uiState.update { state ->
            val next = state.copy(
                selectedScopeAccountId = accountId,
                isGrandTotalSelected = false,
                activeAccountId = accountId,
            )
            next.recomputed()
        }
    }

    fun selectGrandTotal() {
        _uiState.update { state ->
            val fallbackActive = state.activeAccountId
                ?: state.accounts.firstOrNull { !it.isArchived }?.id
                ?: state.accounts.firstOrNull()?.id
            state.copy(
                selectedScopeAccountId = null,
                isGrandTotalSelected = true,
                activeAccountId = fallbackActive,
            ).recomputed()
        }
    }

    fun startCreate(
        type: TransactionType = TransactionType.EXPENSE,
        accountId: Long? = null,
        amountInput: String = "",
        categoryId: Long? = null,
        transferToAccountId: Long? = null,
        noteInput: String = "",
    ) {
        _uiState.update {
            val requested = accountId ?: it.activeAccountId ?: it.accountId
            val selected = it.accounts.firstOrNull { account ->
                account.id == requested && !account.isArchived
            } ?: it.accounts.firstOrNull { account -> !account.isArchived }
            it.copy(
                editingTransactionId = null,
                editingOriginalAmount = null,
                editingOriginalCategoryId = null,
                editingOriginalDate = null,
                editingTemplateId = null,
                editingTemplateScheduledDate = null,
                type = type,
                amountInput = amountInput,
                date = today(),
                time = nowTime(),
                accountId = selected?.id ?: accountId,
                categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
                transferToAccountId = if (type == TransactionType.TRANSFER) transferToAccountId else null,
                noteInput = noteInput,
                amountError = null,
                accountError = null,
                categoryError = null,
                transferError = null,
            ).withDefaults().validated()
        }
        subscribeBudgetsForForm()
    }

    fun startEdit(transaction: Transaction) {
        _uiState.update {
            it.copy(
                editingTransactionId = transaction.id,
                editingOriginalAmount = transaction.amountMinor.takeIf { transaction.type == TransactionType.EXPENSE },
                editingOriginalCategoryId = transaction.categoryId,
                editingOriginalDate = transaction.date,
                editingTemplateId = transaction.templateId,
                editingTemplateScheduledDate = transaction.templateScheduledDate,
                type = transaction.type,
                amountInput = MoneyFormatter.formatPlain(transaction.amountMinor, CurrencyCatalog.get(currencyCode)),
                date = transaction.date,
                time = transaction.time,
                accountId = transaction.accountId,
                categoryId = transaction.categoryId,
                transferToAccountId = transaction.transferToAccountId,
                noteInput = transaction.note.orEmpty(),
                amountError = null,
                accountError = null,
                categoryError = null,
                transferError = null,
            ).validated()
        }
        subscribeBudgetsForForm()
    }

    fun loadForEdit(transactionId: Long) {
        if (_uiState.value.editingTransactionId == transactionId) return
        viewModelScope.launch {
            val transaction = transactionRepository.observeById(transactionId).firstOrNull() ?: return@launch
            startEdit(transaction)
        }
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.update {
            it.copy(
                type = type,
                categoryId = if (type == TransactionType.TRANSFER) null else it.categoryId,
                transferToAccountId = if (type == TransactionType.TRANSFER) it.transferToAccountId else null,
                categoryError = null,
                transferError = null,
            ).validated()
        }
        if (type == TransactionType.EXPENSE) subscribeBudgetsForForm() else clearBudgetFeedback()
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amountInput = value, amountError = null).validated().withImpacts(value) }
    }
    fun onTimeChange(value: LocalTime?) { _uiState.update { it.copy(time = value) } }
    fun onDateChange(value: LocalDate) {
        _uiState.update { it.copy(date = value).validated() }
        subscribeBudgetsForForm()
    }
    fun onAccountChange(id: Long) { _uiState.update { it.copy(accountId = id, accountError = null).validated() } }
    fun onCategoryChange(id: Long?) {
        _uiState.update { it.copy(categoryId = id, categoryError = null).validated() }
        subscribeBudgetsForForm()
    }
    fun onTransferToAccountChange(id: Long?) { _uiState.update { it.copy(transferToAccountId = id, transferError = null).validated() } }
    fun onNoteChange(value: String) { _uiState.update { it.copy(noteInput = value) } }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val amount = parseAmount(validated.amountInput) ?: return
        val accountId = validated.accountId ?: return
        val transaction = Transaction(
            id = validated.editingTransactionId ?: 0L,
            type = validated.type,
            amountMinor = amount,
            date = validated.date,
            time = validated.time,
            accountId = accountId,
            categoryId = if (validated.type == TransactionType.TRANSFER) null else validated.categoryId,
            transferToAccountId = if (validated.type == TransactionType.TRANSFER) validated.transferToAccountId else null,
            note = validated.noteInput.trim().ifEmpty { null },
            templateId = validated.editingTemplateId,
            templateScheduledDate = validated.editingTemplateScheduledDate,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                transactionRepository.upsert(transaction)
                _uiState.update {
                    it.copy(
                        editingTransactionId = null,
                        editingTemplateId = null,
                        editingTemplateScheduledDate = null,
                        amountInput = "",
                        time = null,
                        noteInput = "",
                        categoryId = null,
                        transferToAccountId = null,
                        amountError = null,
                        accountError = null,
                        categoryError = null,
                        transferError = null,
                        applicableBudgets = emptyList(),
                        primaryImpact = null,
                        secondaryParentImpact = null,
                        overBudgetWarning = null,
                        isSaving = false,
                        transactionSaved = true,
                    ).withDefaults().validated().recomputed()
                }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        amountError = "Could not save transaction: ${t.message ?: "unexpected error"}",
                    )
                }
            }
        }
    }

    fun onDelete(transaction: Transaction) {
        viewModelScope.launch {
            try {
                transactionRepository.delete(transaction)
                _uiState.update { state ->
                    val next = if (state.editingTransactionId == transaction.id) {
                        state.copy(editingTransactionId = null).withDefaults()
                    } else {
                        state
                    }
                    next.recomputed()
                }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update { it.copy(actionError = "Could not delete transaction: ${t.message ?: "unexpected error"}") }
            }
        }
    }

    fun clearReconcileError() {
        _uiState.update { it.copy(reconcileError = null) }
    }

    fun consumeActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun consumeTransactionSaved() {
        _uiState.update { it.copy(transactionSaved = false) }
    }

    fun consumeActionError() {
        _uiState.update { it.copy(actionError = null) }
    }

    fun onReconcile(targetInput: String) {
        val state = _uiState.value
        val accountId = state.selectedScopeAccountId
        if (state.isGrandTotalSelected || accountId == null) {
            _uiState.update { it.copy(reconcileError = "Select a specific account to reconcile.") }
            return
        }
        if (state.accounts.firstOrNull { it.id == accountId }?.isArchived == true) {
            _uiState.update {
                it.copy(reconcileError = "Unarchive the account before reconciling it.")
            }
            return
        }
        val target = parseAmount(targetInput)
        if (target == null) {
            _uiState.update { it.copy(reconcileError = "Enter a valid target balance.") }
            return
        }
        val delta = target - state.currentBalance
        if (delta.cents == 0L) {
            _uiState.update { it.copy(reconcileError = null, actionMessage = "Account is already balanced.") }
            return
        }
        val adjustmentType = if (delta.cents > 0L) TransactionType.INCOME else TransactionType.EXPENSE
        val adjustmentAmount = if (delta.cents > 0L) delta else -delta
        val transaction = Transaction(
            type = adjustmentType,
            amountMinor = adjustmentAmount,
            date = today(),
            time = nowTime(),
            accountId = accountId,
            categoryId = null,
            transferToAccountId = null,
            note = "Balance adjustment (reconciliation)",
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isReconciling = true, reconcileError = null) }
            try {
                transactionRepository.upsert(transaction)
                _uiState.update {
                    it.copy(
                        isReconciling = false,
                        reconcileError = null,
                        actionMessage = "Account reconciled.",
                    ).recomputed()
                }
            } catch (_: Throwable) {
                _uiState.update {
                    it.copy(
                        isReconciling = false,
                        reconcileError = "Could not save reconciliation adjustment.",
                    )
                }
            }
        }
    }

    fun onArchiveActiveAccount() {
        val state = _uiState.value
        val accountId = state.selectedScopeAccountId ?: state.activeAccountId
        val account = accountId?.let { id -> state.accounts.firstOrNull { it.id == id } }
        if (account == null) {
            _uiState.update { it.copy(actionError = "No account selected.") }
            return
        }
        viewModelScope.launch {
            try {
                accountRepository.upsert(account.copy(isArchived = true))
                _uiState.update { it.copy(actionMessage = "Account archived.") }
            } catch (_: Throwable) {
                _uiState.update { it.copy(actionError = "Could not archive account.") }
            }
        }
    }

    fun onUnarchiveActiveAccount() {
        val state = _uiState.value
        val accountId = state.selectedScopeAccountId ?: state.activeAccountId
        val account = accountId?.let { id -> state.accounts.firstOrNull { it.id == id } }
        if (account == null) {
            _uiState.update { it.copy(actionError = "No account selected.") }
            return
        }
        viewModelScope.launch {
            try {
                accountRepository.upsert(account.copy(isArchived = false))
                _uiState.update { it.copy(actionMessage = "Account unarchived.") }
            } catch (_: Throwable) {
                _uiState.update { it.copy(actionError = "Could not unarchive account.") }
            }
        }
    }

    private fun observeTransactions() {
        viewModelScope.launch {
            transactionRepository.observeTransactions().collectLatest { transactions ->
                _uiState.update { it.copy(transactions = transactions).recomputed() }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { state ->
                    val formSelected = state.accountId?.takeIf { id ->
                        accounts.any {
                            it.id == id && (!it.isArchived || state.editingTransactionId != null)
                        }
                    } ?: accounts.firstOrNull { !it.isArchived }?.id
                        ?: accounts.firstOrNull()?.id

                    val activeReal = state.activeAccountId?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull { !it.isArchived }?.id
                        ?: accounts.firstOrNull()?.id

                    val showGrandTotal = accounts.size > 1
                    val isGrandTotal = state.isGrandTotalSelected && showGrandTotal
                    val scopeAccountId = when {
                        isGrandTotal -> null
                        state.selectedScopeAccountId?.let { id -> accounts.any { it.id == id } } == true -> state.selectedScopeAccountId
                        else -> activeReal
                    }

                    state.copy(
                        accounts = accounts,
                        accountId = formSelected,
                        activeAccountId = activeReal,
                        showGrandTotal = showGrandTotal,
                        isGrandTotalSelected = isGrandTotal,
                        selectedScopeAccountId = scopeAccountId,
                    ).validated().recomputed()
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { state ->
                    val selectedCategory = state.categoryId?.takeIf { id -> categories.any { it.id == id } }
                    state.copy(categories = categories, categoryId = selectedCategory).validated()
                }
            }
        }
    }

    private fun subscribeBudgetsForForm() {
        budgetsJob?.cancel()
        val state = _uiState.value
        val categoryId = state.categoryId
        if (state.type != TransactionType.EXPENSE || categoryId == null) {
            clearBudgetFeedback()
            return
        }
        budgetsJob = viewModelScope.launch {
            getApplicableBudgetsUseCase.execute(categoryId, state.date).collectLatest { budgets ->
                _uiState.update { current ->
                    current.copy(applicableBudgets = budgets).withImpacts(current.amountInput)
                }
            }
        }
    }

    private fun clearBudgetFeedback() {
        budgetsJob?.cancel()
        _uiState.update {
            it.copy(
                applicableBudgets = emptyList(),
                primaryImpact = null,
                secondaryParentImpact = null,
                overBudgetWarning = null,
            )
        }
    }

    private fun TransactionsUiState.withImpacts(input: String): TransactionsUiState {
        if (type != TransactionType.EXPENSE) {
            return copy(
                primaryImpact = null,
                secondaryParentImpact = null,
                overBudgetWarning = null,
            )
        }
        val draft = parseAmount(input)
        // The stored transaction is already included in a budget summary only when that
        // budget's period contains the original date and its category is in the budget's
        // subtree. Subtract it only for those budgets, so date/category moves stay correct.
        fun isInSubtree(categoryId: Long?, rootId: Long): Boolean {
            var cursor = categoryId
            val visited = mutableSetOf<Long>()
            while (cursor != null) {
                if (cursor == rootId) return true
                if (!visited.add(cursor)) return false
                cursor = categories.firstOrNull { it.id == cursor }?.parentId
            }
            return false
        }
        fun originalFor(budget: ApplicableBudget): MoneyMinor {
            val amount = editingOriginalAmount ?: return MoneyMinor.ZERO
            val originalCategory = editingOriginalCategoryId ?: return MoneyMinor.ZERO
            val originalDate = editingOriginalDate ?: return MoneyMinor.ZERO
            val period = budget.summary.period
            if (originalDate.isBefore(period.start) || originalDate.isAfter(period.end)) {
                return MoneyMinor.ZERO
            }
            val inScope = when (budget.scope) {
                BudgetScope.DIRECT -> originalCategory == budget.budget.categoryId
                BudgetScope.ANCESTOR_ROLLUP -> isInSubtree(originalCategory, budget.budget.categoryId)
            }
            return if (inScope) amount else MoneyMinor.ZERO
        }
        val primary = applicableBudgets.firstOrNull { it.scope == BudgetScope.DIRECT }
            ?: applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        val secondary = if (primary?.scope == BudgetScope.DIRECT) {
            applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
        } else {
            null
        }
        val primaryImpact = draft?.let { value ->
            primary?.impactFor(MoneyMinor(value.cents - (primary?.let(::originalFor) ?: MoneyMinor.ZERO).cents))
        }
        val secondaryImpact = draft?.let { value ->
            secondary?.impactFor(MoneyMinor(value.cents - (secondary?.let(::originalFor) ?: MoneyMinor.ZERO).cents))
        }
        val warning = primaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Over budget by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        } ?: secondaryImpact?.takeIf { it.isOverBudget }?.let { impact ->
            "Parent budget over by ${MoneyFormatter.formatPlain(impact.overBy, CurrencyCatalog.get(currencyCode))}"
        }
        return copy(
            primaryImpact = primaryImpact,
            secondaryParentImpact = secondaryImpact,
            overBudgetWarning = warning,
        )
    }

    private fun TransactionsUiState.withDefaults(): TransactionsUiState =
        copy(accountId = accountId ?: activeAccountId ?: accounts.firstOrNull { !it.isArchived }?.id)

    private fun TransactionsUiState.recomputed(): TransactionsUiState {
        val todayDate = today()
        val monthStart = todayDate.withDayOfMonth(1)
        val monthEnd = todayDate.withDayOfMonth(todayDate.lengthOfMonth())
        val scopeIds: Set<Long>? = if (isGrandTotalSelected) {
            accounts.map { it.id }.toSet().takeIf { it.isNotEmpty() }
        } else {
            selectedScopeAccountId?.let { setOf(it) }
        }

        fun inScope(accountId: Long): Boolean = scopeIds == null || accountId in scopeIds
        fun Transaction.affectsScope(): Boolean = inScope(accountId) || (type == TransactionType.TRANSFER && transferToAccountId?.let(::inScope) == true)

        val scoped = transactions.filter { tx ->
            when {
                scopeIds == null -> true
                tx.accountId in scopeIds -> true
                tx.type == TransactionType.TRANSFER && tx.transferToAccountId in scopeIds -> true
                else -> false
            }
        }.sortedWith(
            compareByDescending<Transaction> { it.date }
                .thenByDescending { it.time ?: LocalTime.MIN }
                .thenByDescending { it.id },
        )

        val monthTx = transactions.filter { !it.date.isBefore(monthStart) && !it.date.isAfter(monthEnd) }
        val monthIncome = monthTx
            .filter { it.type == TransactionType.INCOME && inScope(it.accountId) }
            .sumMoney()
        val monthExpense = monthTx
            .filter { it.type == TransactionType.EXPENSE && inScope(it.accountId) }
            .sumMoney()
        val monthNet = monthIncome - monthExpense

        val monthExpensesToDate = transactions
            .filter { it.type == TransactionType.EXPENSE && inScope(it.accountId) && !it.date.isBefore(monthStart) && !it.date.isAfter(todayDate) }
            .sumMoney()

        val allTimeIncome = transactions
            .filter { it.type == TransactionType.INCOME && inScope(it.accountId) }
            .sumMoney()
        val allTimeExpense = transactions
            .filter { it.type == TransactionType.EXPENSE && inScope(it.accountId) }
            .sumMoney()
        // Net transfer effect on the selected scope: money in minus money out. For Grand
        // Total the net is zero, matching the balance equation.
        val allTimeTransferred = transactions
            .filter { it.type == TransactionType.TRANSFER }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.balanceDeltaForScope(scopeIds) }

        val scopeAccounts = if (scopeIds == null) accounts else accounts.filter { it.id in scopeIds }
        val openingBalance = scopeAccounts.fold(MoneyMinor.ZERO) { acc, a -> acc + a.initialBalanceMinor }
        val currentBalance = openingBalance + transactions.fold(MoneyMinor.ZERO) { acc, tx ->
            acc + tx.balanceDeltaForScope(scopeIds)
        }
        val monthStartBalance = openingBalance + transactions
            .filter { it.date.isBefore(monthStart) }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.balanceDeltaForScope(scopeIds) }

        val leftToday = monthStartBalance - monthExpensesToDate

        return copy(
            scopedTransactions = scoped,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            monthNet = monthNet,
            monthStartBalance = monthStartBalance,
            monthExpensesToDate = monthExpensesToDate,
            leftToday = leftToday,
            allTimeIncome = allTimeIncome,
            allTimeExpense = allTimeExpense,
            allTimeTransferred = allTimeTransferred,
            openingBalance = openingBalance,
            currentBalance = currentBalance,
        )
    }

    private fun Transaction.balanceDeltaForScope(scopeIds: Set<Long>?): MoneyMinor {
        fun inScope(id: Long): Boolean = scopeIds == null || id in scopeIds
        return when (type) {
            TransactionType.INCOME -> if (inScope(accountId)) amountMinor else MoneyMinor.ZERO
            TransactionType.EXPENSE -> if (inScope(accountId)) -amountMinor else MoneyMinor.ZERO
            TransactionType.TRANSFER -> {
                var delta = MoneyMinor.ZERO
                if (inScope(accountId)) delta -= amountMinor
                val to = transferToAccountId
                if (to != null && inScope(to)) delta += amountMinor
                delta
            }
        }
    }

    private fun List<Transaction>.sumMoney(): MoneyMinor =
        fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }

    private fun TransactionsUiState.validated(): TransactionsUiState {
        val amount = parseAmount(amountInput)
        val hasAmount = amount != null && amount.cents != 0L &&
            (type == TransactionType.EXPENSE || amount.cents > 0L)
        val editing = editingTransactionId != null
        val selectedAccount = accounts.firstOrNull { it.id == accountId }
        val hasAccount = accountId != null && (editing || selectedAccount?.isArchived == false)
        val selectedCategory = categories.firstOrNull { it.id == categoryId }
        val categoryOk = type == TransactionType.TRANSFER ||
            (categoryId != null && (editing || selectedCategory?.isArchived == false))
        val selectedDestination = accounts.firstOrNull { it.id == transferToAccountId }
        val transferOk = type != TransactionType.TRANSFER || (
            transferToAccountId != null &&
                transferToAccountId != accountId &&
                (editing || selectedDestination?.isArchived == false)
            )
        return copy(canSave = hasAmount && hasAccount && categoryOk && transferOk)
    }

    private fun TransactionsUiState.withValidationErrors(): TransactionsUiState {
        val amount = parseAmount(amountInput)
        val amountError = when {
            amountInput.trim().isEmpty() -> "Amount is required"
            amount == null || amount.cents == 0L -> "Amount must not be zero"
            type != TransactionType.EXPENSE && amount.cents < 0L ->
                "Only expenses can be negative refunds"
            else -> null
        }
        val editing = editingTransactionId != null
        val activeAccounts = accounts.filter { !it.isArchived }
        val accountError = when {
            accounts.isNotEmpty() && activeAccounts.isEmpty() && !editing ->
                "No active accounts. Create or unarchive an account first."
            accountId == null -> "Account is required"
            !editing && accounts.firstOrNull { it.id == accountId }?.isArchived == true ->
                "This account is archived. Choose an active account."
            else -> null
        }
        val selectedCategory = categories.firstOrNull { it.id == categoryId }
        val categoryError = when {
            type == TransactionType.TRANSFER -> null
            categoryId == null -> "Category is required"
            !editing && selectedCategory?.isArchived == true ->
                "This category is archived. Choose an active category."
            else -> null
        }
        val selectedDestination = accounts.firstOrNull { it.id == transferToAccountId }
        val transferError = if (type == TransactionType.TRANSFER) {
            when {
                transferToAccountId == null -> "Destination account is required"
                transferToAccountId == accountId -> "Destination account must differ"
                !editing && selectedDestination?.isArchived == true ->
                    "This destination account is archived."
                else -> null
            }
        } else null
        return copy(
            amountError = amountError,
            accountError = accountError,
            categoryError = categoryError,
            transferError = transferError,
            canSave = amountError == null && accountError == null && categoryError == null && transferError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? =
        MoneyFormatter.parseToMinor(input, fractionDigits)
}
