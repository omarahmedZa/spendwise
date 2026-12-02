package com.myexpenseslite.presentation.template

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import com.myexpenseslite.domain.usecase.SaveTransactionUseCase
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TemplatesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 11, 30)
    private val foodId = 1L
    private val groceriesId = 2L
    private val accountId = 1L

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `create template saves fields including defaultAction and repeat plan`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("Weekly groceries")
        vm.onAmountChange("45.50")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAccountChange(accountId)
        vm.onCategoryChange(groceriesId)
        vm.onNoteChange("  essentials  ")
        vm.onDefaultActionChange(TemplateDefaultAction.SAVE)
        vm.onRepeatPlanChange(TemplateRepeatPlan.PERIODIC)
        vm.onFrequencyChange(RecurrenceFrequency.WEEKLY)
        vm.onSaveTemplate()
        advanceUntilIdle()

        assertEquals(1, templateRepo.current().size)
        val saved = templateRepo.current().single()
        assertEquals("Weekly groceries", saved.title)
        assertEquals(MoneyMinor(45_50), saved.amountMinor)
        assertEquals(groceriesId, saved.categoryId)
        assertEquals("essentials", saved.note)
        assertEquals(TemplateDefaultAction.SAVE, saved.defaultAction)
        assertEquals(TemplateRepeatPlan.PERIODIC, saved.repeatPlan)
        assertEquals(RecurrenceFrequency.WEEKLY, saved.frequency)
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals(accountId, saved.accountId)
    }

    @Test
    fun `edit template prefill and save updates existing template`() = runTest(dispatcher) {
        val existing = Template(
            id = 10L,
            title = "Rent",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(100_00),
            accountId = accountId,
            categoryId = groceriesId,
            note = "Monthly rent",
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.PERIODIC,
            frequency = RecurrenceFrequency.MONTHLY,
            isActive = true,
        )
        val templateRepo = FakeTemplateRepository(listOf(existing))
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startEdit(existing)
        advanceUntilIdle()
        val form = vm.uiState.value
        assertEquals("Rent", form.titleInput)
        assertEquals("100.00", form.amountInput)
        assertEquals(groceriesId, form.selectedCategoryId)
        assertEquals("Monthly rent", form.noteInput)
        assertEquals(TemplateDefaultAction.SAVE, form.defaultAction)
        assertEquals(TemplateRepeatPlan.PERIODIC, form.repeatPlan)

        vm.onTitleChange("Rent updated")
        vm.onAmountChange("110.00")
        vm.onNoteChange("new note")
        vm.onDefaultActionChange(TemplateDefaultAction.EDIT)
        vm.onRepeatPlanChange(TemplateRepeatPlan.NONE)
        vm.onSaveTemplate()
        advanceUntilIdle()

        assertEquals(1, templateRepo.current().size)
        val updated = templateRepo.current().single()
        assertEquals(10L, updated.id)
        assertEquals("Rent updated", updated.title)
        assertEquals(MoneyMinor(110_00), updated.amountMinor)
        assertEquals("new note", updated.note)
        assertEquals(TemplateDefaultAction.EDIT, updated.defaultAction)
        assertEquals(TemplateRepeatPlan.NONE, updated.repeatPlan)
    }

    @Test
    fun `SAVE apply creates transaction immediately`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val txRepo = FakeTransactionRepository()
        val vm = buildViewModel(templateRepository = templateRepo, transactionRepository = txRepo)
        advanceUntilIdle()

        val template = Template(
            id = 1L,
            title = "Coffee",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(5_00),
            accountId = accountId,
            categoryId = groceriesId,
            note = "morning",
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.NONE,
        )

        vm.applyTemplate(template)
        advanceUntilIdle()

        assertEquals(1, txRepo.saved.size)
        val tx = txRepo.saved.single()
        assertEquals(TransactionType.EXPENSE, tx.type)
        assertEquals(MoneyMinor(5_00), tx.amountMinor)
        assertEquals(accountId, tx.accountId)
        assertEquals(groceriesId, tx.categoryId)
        assertEquals("morning", tx.note)
        assertEquals(today, tx.date)
    }

    @Test
    fun `over-budget SAVE still saves and emits warning`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val txRepo = FakeTransactionRepository()
        val vm = buildViewModel(
            templateRepository = templateRepo,
            transactionRepository = txRepo,
            budgets = listOf(
                Budget(
                    id = 11L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(10_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 11, 1),
                    rolloverMode = RolloverMode.NONE,
                ),
            ),
        )
        advanceUntilIdle()

        val template = Template(
            id = 2L,
            title = "Big grocery run",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            accountId = accountId,
            categoryId = groceriesId,
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.NONE,
        )

        vm.applyTemplate(template)
        advanceUntilIdle()

        assertEquals(1, txRepo.saved.size)
        val warning = vm.uiState.value.applyWarning
        assertNotNull(warning)
        assertTrue(warning!!.contains("budget", ignoreCase = true) || warning.contains("Over", ignoreCase = true))
    }

    @Test
    fun `EDIT apply opens prefilled form`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val txRepo = FakeTransactionRepository()
        val vm = buildViewModel(templateRepository = templateRepo, transactionRepository = txRepo)
        advanceUntilIdle()

        val template = Template(
            id = 3L,
            title = "Taxi",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(12_00),
            accountId = accountId,
            categoryId = groceriesId,
            note = "airport",
            defaultAction = TemplateDefaultAction.EDIT,
            repeatPlan = TemplateRepeatPlan.NONE,
        )

        vm.applyTemplate(template)
        advanceUntilIdle()

        assertTrue(txRepo.saved.isEmpty())
        val request = vm.uiState.value.editApplyRequest
        assertNotNull(request)
        assertEquals(TransactionType.EXPENSE, request!!.type)
        assertEquals(MoneyMinor(12_00), request.amountMinor)
        assertEquals(accountId, request.accountId)
        assertEquals(groceriesId, request.categoryId)
        assertEquals("airport", request.note)
    }

    @Test
    fun `editing template preserves lastGeneratedDate`() = runTest(dispatcher) {
        val existing = Template(
            id = 10L,
            title = "Rent",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(100_00),
            accountId = accountId,
            categoryId = groceriesId,
            note = "Monthly rent",
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.PERIODIC,
            frequency = RecurrenceFrequency.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            lastGeneratedDate = LocalDate.of(2026, 11, 1),
            isActive = true,
        )
        val templateRepo = FakeTemplateRepository(listOf(existing))
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startEdit(existing)
        vm.onTitleChange("Rent updated")
        vm.onSaveTemplate()
        advanceUntilIdle()

        val updated = templateRepo.current().single()
        assertEquals(10L, updated.id)
        assertEquals("Rent updated", updated.title)
        assertEquals(LocalDate.of(2026, 11, 1), updated.lastGeneratedDate)
    }

    @Test
    fun `non-transfer template without category cannot save`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("No category expense")
        vm.onAmountChange("10.00")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAccountChange(accountId)
        // category intentionally not selected
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.canSave)
        assertNotNull(state.categoryError)

        vm.onSaveTemplate()
        advanceUntilIdle()
        assertTrue(templateRepo.current().isEmpty())
    }

    @Test
    fun `JPY currency parses and formats template amounts without decimals`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo, currencyCode = "JPY")
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("Yen template")
        vm.onAmountChange("1050")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAccountChange(accountId)
        vm.onCategoryChange(groceriesId)
        vm.onSaveTemplate()
        advanceUntilIdle()

        val saved = templateRepo.current().single()
        assertEquals(MoneyMinor(1050), saved.amountMinor)

        vm.startEdit(saved)
        advanceUntilIdle()
        assertEquals("1050", vm.uiState.value.amountInput)
    }

    @Test
    fun `KWD currency parses and formats template amounts with 3 decimals`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo, currencyCode = "KWD")
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("Dinar template")
        vm.onAmountChange("10.500")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAccountChange(accountId)
        vm.onCategoryChange(groceriesId)
        vm.onSaveTemplate()
        advanceUntilIdle()

        val saved = templateRepo.current().single()
        assertEquals(MoneyMinor(10500), saved.amountMinor)

        vm.startEdit(saved)
        advanceUntilIdle()
        assertEquals("10.500", vm.uiState.value.amountInput)
    }

    @Test
    fun `onSaveTemplate failure resets isSaving and surfaces actionError`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("Broken")
        vm.onAmountChange("10.00")
        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAccountChange(accountId)
        vm.onCategoryChange(groceriesId)
        templateRepo.upsertError = RuntimeException("db down")
        vm.onSaveTemplate()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isSaving)
        assertEquals("Could not save template.", state.actionError)
        assertTrue(state.isFormOpen)
        assertTrue(templateRepo.current().isEmpty())
    }

    @Test
    fun `applyTemplate failure surfaces actionError`() = runTest(dispatcher) {
        val txRepo = FakeTransactionRepository().apply { upsertError = RuntimeException("db down") }
        val vm = buildViewModel(transactionRepository = txRepo)
        advanceUntilIdle()

        val template = Template(
            id = 1L,
            title = "Coffee",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(5_00),
            accountId = accountId,
            categoryId = groceriesId,
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.NONE,
        )

        vm.applyTemplate(template)
        advanceUntilIdle()

        assertEquals("Could not apply template.", vm.uiState.value.actionError)
    }

    @Test
    fun `SAVE apply still saves when warning computation fails`() = runTest(dispatcher) {
        val txRepo = FakeTransactionRepository()
        val failingBudgets = mockk<GetApplicableBudgetsUseCase>()
        every { failingBudgets.execute(any(), any()) } returns flow { throw RuntimeException("budget lookup failed") }

        val vm = buildViewModel(
            transactionRepository = txRepo,
            getApplicableBudgetsUseCase = failingBudgets,
        )
        advanceUntilIdle()

        val template = Template(
            id = 2L,
            title = "Groceries",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            accountId = accountId,
            categoryId = groceriesId,
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.NONE,
        )

        vm.applyTemplate(template)
        advanceUntilIdle()

        assertEquals(1, txRepo.saved.size)
        assertNull(vm.uiState.value.applyWarning)
        assertNull(vm.uiState.value.actionError)
    }

    @Test
    fun `periodic template rejects an end date before the start date`() = runTest(dispatcher) {
        val templateRepo = FakeTemplateRepository()
        val vm = buildViewModel(templateRepository = templateRepo)
        advanceUntilIdle()

        vm.startCreate()
        vm.onTitleChange("Gym")
        vm.onAmountChange("30")
        vm.onAccountChange(accountId)
        vm.onCategoryChange(foodId)
        vm.onRepeatPlanChange(TemplateRepeatPlan.PERIODIC)
        vm.onFrequencyChange(RecurrenceFrequency.MONTHLY)
        vm.onStartDateChange(LocalDate.of(2026, 12, 10))
        vm.onEndDateChange(LocalDate.of(2026, 12, 1))
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canSave)
        assertNotNull(vm.uiState.value.dateRangeError)

        vm.onSaveTemplate()
        advanceUntilIdle()
        assertTrue(templateRepo.current().isEmpty())
    }

    private fun buildViewModel(
        templateRepository: FakeTemplateRepository = FakeTemplateRepository(),
        transactionRepository: FakeTransactionRepository = FakeTransactionRepository(),
        budgets: List<Budget> = emptyList(),
        accounts: List<Account> = listOf(Account(id = accountId, name = "Cash")),
        currencyCode: String = "USD",
        getApplicableBudgetsUseCase: GetApplicableBudgetsUseCase? = null,
    ): TemplatesViewModel {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val categoryRepository = FakeCategoryRepository(
            categories = listOf(food, groceries),
            childrenByParent = mapOf(foodId to listOf(groceriesId)),
        )
        val budgetRepository = FakeBudgetRepository(budgets)
        val accountRepository = FakeAccountRepository(accounts)
        val resolvedGetApplicableBudgetsUseCase = getApplicableBudgetsUseCase ?: GetApplicableBudgetsUseCase(
            categoryRepository = categoryRepository,
            budgetRepository = budgetRepository,
            transactionRepository = transactionRepository,
            budgetCalculator = BudgetCalculator(),
        )
        val saveTransactionUseCase = SaveTransactionUseCase(transactionRepository)
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns currencyCode
        return TemplatesViewModel(
            templateRepository = templateRepository,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository,
            saveTransactionUseCase = saveTransactionUseCase,
            getApplicableBudgetsUseCase = resolvedGetApplicableBudgetsUseCase,
            userPreferencesRepository = prefs,
            today = { today },
        )
    }

    private class FakeTemplateRepository(initial: List<Template> = emptyList()) : TemplateRepository {
        private val state = MutableStateFlow(initial)
        var upsertError: Throwable? = null
        fun current(): List<Template> = state.value
        override fun observeTemplates(): Flow<List<Template>> = state
        override fun observeActivePeriodicTemplates(): Flow<List<Template>> =
            state.map { templates -> templates.filter { it.isActive && it.repeatPlan == TemplateRepeatPlan.PERIODIC } }
        override suspend fun upsert(template: Template): Long {
            upsertError?.let { throw it }
            val id = if (template.id == 0L) (state.value.maxOfOrNull { it.id } ?: 0L) + 1 else template.id
            val saved = template.copy(id = id)
            state.value = state.value.filterNot { it.id == id } + saved
            return id
        }
        override suspend fun delete(template: Template) {
            state.value = state.value.filterNot { it.id == template.id }
        }
    }

    private class FakeTransactionRepository : TransactionRepository {
        val saved = mutableListOf<Transaction>()
        var upsertError: Throwable? = null
        private val state = MutableStateFlow<List<Transaction>>(emptyList())
        override fun observeById(id: Long): Flow<Transaction?> = state.map { it.firstOrNull { tx -> tx.id == id } }
        override fun observeTransactions(): Flow<List<Transaction>> = state
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = state.map { list ->
            list.filter { tx -> tx.categoryId in categoryIds && !tx.date.isBefore(start) && !tx.date.isAfter(end) }
        }
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = observeTransactionsByCategoryIdsAndDateRange(categoryIds, start, end)
        override suspend fun upsert(transaction: Transaction): Long {
            upsertError?.let { throw it }
            val id = if (transaction.id == 0L) (saved.maxOfOrNull { it.id } ?: 0L) + 1 else transaction.id
            val tx = transaction.copy(id = id)
            saved.add(tx)
            state.value = saved.toList()
            return id
        }
        override suspend fun recordTemplateOccurrence(transaction: Transaction, templateId: Long, scheduledDate: LocalDate): Boolean = false
        override suspend fun delete(transaction: Transaction) = Unit
    }

    private class FakeAccountRepository(private val accounts: List<Account>) : AccountRepository {
        override fun observeAccounts(): Flow<List<Account>> = flowOf(accounts)
        override fun observeAccount(id: Long): Flow<Account?> = flowOf(accounts.firstOrNull { it.id == id })
        override suspend fun upsert(account: Account): Long = account.id
        override suspend fun delete(account: Account) = Unit
    }

    private class FakeCategoryRepository(
        categories: List<Category>,
        private val childrenByParent: Map<Long, List<Long>> = emptyMap(),
    ) : CategoryRepository {
        private val byId = categories.associateBy { it.id }
        override fun observeCategories(): Flow<List<Category>> = flowOf(byId.values.toList())
        override fun observeCategory(id: Long): Flow<Category?> = flowOf(byId[id])
        override fun observeAncestorChain(id: Long): Flow<List<Category>> {
            val ancestors = mutableListOf<Category>()
            var current = byId[id]?.parentId
            while (current != null) {
                val parent = byId[current] ?: break
                ancestors.add(parent)
                current = parent.parentId
            }
            return flowOf(ancestors)
        }
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> {
            val ids = mutableSetOf<Long>()
            fun walk(nodeId: Long) { ids.add(nodeId); childrenByParent[nodeId].orEmpty().forEach { walk(it) } }
            walk(id)
            return flowOf(ids)
        }
        override suspend fun upsert(category: Category): Long = category.id
        override suspend fun delete(category: Category) = Unit
    }

    private class FakeBudgetRepository(private val budgets: List<Budget>) : BudgetRepository {
        override fun observeBudgets(): Flow<List<Budget>> = flowOf(budgets)
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> = flowOf(budgets.filter { it.categoryId == categoryId })
        override suspend fun upsert(budget: Budget): Long = budget.id
        override suspend fun delete(budget: Budget) = Unit
    }
}
