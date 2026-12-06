package com.myexpenseslite.presentation.transaction

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import com.myexpenseslite.domain.usecase.ObserveBudgetOverviewUseCase
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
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
class TransactionsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `editing transaction date moves it out of period and recomputes summary`() = runTest(dispatcher) {
        val foodCategoryId = 1L
        val foodBudgetId = 10L
        val accountId = 1L
        val existing = Transaction(
            id = 100L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(25_00),
            date = LocalDate.of(2026, 11, 15),
            accountId = accountId,
            categoryId = foodCategoryId,
        )

        val food = Category(id = foodCategoryId, name = "Food")
        val categoryRepository = FakeCategoryRepository(listOf(food))
        val budgetRepository = FakeBudgetRepository(
            listOf(
                Budget(
                    id = foodBudgetId,
                    categoryId = foodCategoryId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 11, 1),
                    rolloverMode = RolloverMode.NONE,
                ),
            ),
        )
        val repo = FakeTransactionRepository(listOf(existing))
        val observeBudgetOverview = ObserveBudgetOverviewUseCase(
            budgetRepository = budgetRepository,
            categoryRepository = categoryRepository,
            transactionRepository = repo,
            budgetCalculator = BudgetCalculator(),
        )

        repo.upsert(existing.copy(date = LocalDate.of(2026, 12, 1)))

        val summary = observeBudgetOverview.execute(LocalDate.of(2026, 11, 30))
            .first()
            .single { it.budget.id == foodBudgetId }
        assertEquals(MoneyMinor(0), summary.spentMinor)
    }

    @Test
    fun `month net is this month income minus expense`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash")
        val txs = listOf(
            Transaction(id = 1, type = TransactionType.INCOME, amountMinor = MoneyMinor(500_00), date = LocalDate.of(2026, 12, 1), accountId = 1L, categoryId = 1L),
            Transaction(id = 2, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(120_00), date = LocalDate.of(2026, 12, 2), accountId = 1L, categoryId = 1L),
            Transaction(id = 3, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(30_00), date = LocalDate.of(2026, 11, 30), accountId = 1L, categoryId = 1L),
        )
        val vm = buildViewModel(
            accounts = listOf(a1),
            transactions = txs,
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(MoneyMinor(500_00), state.monthIncome)
        assertEquals(MoneyMinor(120_00), state.monthExpense)
        assertEquals(MoneyMinor(380_00), state.monthNet)
    }

    @Test
    fun `all-time transfer totals are net for a scope and zero for grand total`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", initialBalanceMinor = MoneyMinor(100_00))
        val a2 = Account(id = 2L, name = "Bank", initialBalanceMinor = MoneyMinor(200_00))
        val txs = listOf(
            Transaction(id = 1, type = TransactionType.INCOME, amountMinor = MoneyMinor(1000_00), date = LocalDate.of(2026, 1, 1), accountId = 1L, categoryId = 1L),
            Transaction(id = 2, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(50_00), date = LocalDate.of(2026, 1, 2), accountId = 1L, categoryId = 1L),
            Transaction(id = 3, type = TransactionType.TRANSFER, amountMinor = MoneyMinor(25_00), date = LocalDate.of(2026, 1, 3), accountId = 1L, transferToAccountId = 2L),
            Transaction(id = 4, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(70_00), date = LocalDate.of(2026, 1, 4), accountId = 2L, categoryId = 1L),
        )
        val vm = buildViewModel(
            accounts = listOf(a1, a2),
            transactions = txs,
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        // default scope is first real account (a1) when multi-account? or Grand Total? We'll assert explicit selection.
        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        var state = vm.uiState.value
        assertEquals(MoneyMinor(1000_00), state.allTimeIncome)
        assertEquals(MoneyMinor(50_00), state.allTimeExpense)
        assertEquals(MoneyMinor(-25_00), state.allTimeTransferred)

        vm.selectGrandTotal()
        advanceUntilIdle()
        state = vm.uiState.value
        assertTrue(state.isGrandTotalSelected)
        assertEquals(MoneyMinor(1000_00), state.allTimeIncome)
        assertEquals(MoneyMinor(120_00), state.allTimeExpense)
        assertEquals(MoneyMinor.ZERO, state.allTimeTransferred)
    }

    @Test
    fun `editing an expense date applies the full amount in the new period`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val food = Category(id = 1L, name = "Food")
        val existing = Transaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            date = LocalDate.of(2026, 11, 20),
            accountId = 1L,
            categoryId = 1L,
        )
        val decemberBudget = Budget(
            id = 1L,
            categoryId = 1L,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 12, 1),
        )
        val vm = buildViewModel(
            accounts = listOf(account),
            transactions = listOf(existing),
            categories = listOf(food),
            budgets = listOf(decemberBudget),
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        vm.startEdit(existing)
        vm.onDateChange(LocalDate.of(2026, 12, 5))
        advanceUntilIdle()

        assertEquals(MoneyMinor(10_00), vm.uiState.value.primaryImpact?.remainingAfter)
    }

    @Test
    fun `moving a child expense within the same parent budget subtracts the original`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val food = Category(id = 1L, name = "Food")
        val coffee = Category(id = 2L, name = "Coffee", parentId = 1L)
        val groceries = Category(id = 3L, name = "Groceries", parentId = 1L)
        val existing = Transaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            date = LocalDate.of(2026, 12, 5),
            accountId = 1L,
            categoryId = coffee.id,
        )
        val parentBudget = Budget(
            id = 1L,
            categoryId = food.id,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 12, 1),
        )
        val vm = buildViewModel(
            accounts = listOf(account),
            transactions = listOf(existing),
            categories = listOf(food, coffee, groceries),
            budgets = listOf(parentBudget),
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        vm.startEdit(existing)
        vm.onCategoryChange(groceries.id)
        advanceUntilIdle()

        assertEquals(MoneyMinor(10_00), vm.uiState.value.primaryImpact?.remainingAfter)
    }

    @Test
    fun `moving an expense across periods includes carried rollover in the preview`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val food = Category(id = 1L, name = "Food")
        val existing = Transaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            date = LocalDate.of(2026, 11, 20),
            accountId = 1L,
            categoryId = 1L,
        )
        val budget = Budget(
            id = 1L,
            categoryId = 1L,
            amountMinor = MoneyMinor(50_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.CARRY_UNUSED,
        )
        val vm = buildViewModel(
            accounts = listOf(account),
            transactions = listOf(existing),
            categories = listOf(food),
            budgets = listOf(budget),
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        vm.startEdit(existing)
        vm.onDateChange(LocalDate.of(2026, 12, 5))
        advanceUntilIdle()

        assertEquals(MoneyMinor(10_00), vm.uiState.value.primaryImpact?.remainingAfter)
    }

    @Test
    fun `new transactions require an active account`() = runTest(dispatcher) {
        val archived = Account(id = 1L, name = "Old", isArchived = true)
        val food = Category(id = 1L, name = "Food")
        val vm = buildViewModel(accounts = listOf(archived), categories = listOf(food))
        advanceUntilIdle()

        vm.startCreate()
        vm.onAmountChange("10")
        vm.onCategoryChange(1L)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.accountError?.contains("No active accounts") == true)
    }

    @Test
    fun `editing an expense applies only the difference to the budget impact`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val food = Category(id = 1L, name = "Food")
        val existing = Transaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(90_00),
            date = LocalDate.of(2026, 12, 5),
            accountId = 1L,
            categoryId = 1L,
        )
        val budget = Budget(
            id = 1L,
            categoryId = 1L,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 12, 1),
        )
        val vm = buildViewModel(
            accounts = listOf(account),
            transactions = listOf(existing),
            categories = listOf(food),
            budgets = listOf(budget),
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        vm.startEdit(existing)
        advanceUntilIdle()

        val impact = vm.uiState.value.primaryImpact
        assertEquals(MoneyMinor(10_00), impact?.remainingAfter)
        assertFalse(impact?.isOverBudget == true)
    }

    @Test
    fun `month summary uses opening balance pre-month deltas and expenses through today`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", initialBalanceMinor = MoneyMinor(100_00))
        val a2 = Account(id = 2L, name = "Bank", initialBalanceMinor = MoneyMinor(200_00))
        val txs = listOf(
            // before month start: affect monthStartBalance
            Transaction(id = 1, type = TransactionType.INCOME, amountMinor = MoneyMinor(50_00), date = LocalDate.of(2026, 11, 20), accountId = 1L, categoryId = 1L),
            Transaction(id = 2, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(20_00), date = LocalDate.of(2026, 11, 21), accountId = 1L, categoryId = 1L),
            Transaction(id = 3, type = TransactionType.TRANSFER, amountMinor = MoneyMinor(10_00), date = LocalDate.of(2026, 11, 22), accountId = 1L, transferToAccountId = 2L),
            Transaction(id = 4, type = TransactionType.TRANSFER, amountMinor = MoneyMinor(5_00), date = LocalDate.of(2026, 11, 23), accountId = 2L, transferToAccountId = 1L),
            // in month, before/after today
            Transaction(id = 5, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(30_00), date = LocalDate.of(2026, 12, 10), accountId = 1L, categoryId = 1L),
            Transaction(id = 6, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(40_00), date = LocalDate.of(2026, 12, 20), accountId = 1L, categoryId = 1L),
            // noise in other account should not affect a1 scope
            Transaction(id = 7, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(999_00), date = LocalDate.of(2026, 12, 5), accountId = 2L, categoryId = 1L),
        )
        val vm = buildViewModel(
            accounts = listOf(a1, a2),
            transactions = txs,
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        val state = vm.uiState.value

        // monthStart = initial(100) + income(50) - expense(20) - transferOut(10) + transferIn(5) = 125
        assertEquals(MoneyMinor(125_00), state.monthStartBalance)
        // expenses so far this month (through today=15): 30 only, 40 is after today, 999 is other account
        assertEquals(MoneyMinor(30_00), state.monthExpensesToDate)
        // left today = monthStartBalance - monthExpensesToDate
        assertEquals(MoneyMinor(95_00), state.leftToday)
    }

    @Test
    fun `account tabs include grand total when multiple accounts and fab uses active account`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash")
        val a2 = Account(id = 2L, name = "Bank")
        val vm = buildViewModel(
            accounts = listOf(a1, a2),
            transactions = emptyList(),
            today = LocalDate.of(2026, 12, 15),
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.showGrandTotal)
        assertEquals(1L, state.activeAccountId)

        vm.selectScopeAccount(2L)
        advanceUntilIdle()
        assertEquals(2L, vm.uiState.value.activeAccountId)
        assertFalse(vm.uiState.value.isGrandTotalSelected)

        vm.selectGrandTotal()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isGrandTotalSelected)
        // FAB should still target a real account
        assertEquals(2L, vm.uiState.value.activeAccountId)
    }

    @Test
    fun `reconcile saves income adjustment when target is above current balance`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", initialBalanceMinor = MoneyMinor(100_00))
        val txRepo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(a1),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        vm.onReconcile("150.00")
        advanceUntilIdle()

        val saved = txRepo.observeTransactions().first()
        assertEquals(1, saved.size)
        val adj = saved.single()
        assertEquals(TransactionType.INCOME, adj.type)
        assertEquals(MoneyMinor(50_00), adj.amountMinor)
        assertEquals(1L, adj.accountId)
        assertNull(adj.categoryId)
        assertEquals("Balance adjustment (reconciliation)", adj.note)
        assertEquals(LocalDate.of(2026, 12, 15), adj.date)
        assertEquals("Account reconciled.", vm.uiState.value.actionMessage)
        assertNull(vm.uiState.value.reconcileError)
    }

    @Test
    fun `reconcile saves expense adjustment when target is below current balance`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", initialBalanceMinor = MoneyMinor(100_00))
        val txRepo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(a1),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        vm.onReconcile("80.00")
        advanceUntilIdle()

        val saved = txRepo.observeTransactions().first()
        assertEquals(1, saved.size)
        val adj = saved.single()
        assertEquals(TransactionType.EXPENSE, adj.type)
        assertEquals(MoneyMinor(20_00), adj.amountMinor)
        assertEquals(1L, adj.accountId)
        assertNull(adj.categoryId)
        assertNull(adj.transferToAccountId)
    }

    @Test
    fun `reconcile rejects an archived account`() = runTest(dispatcher) {
        val archived = Account(id = 1L, name = "Old", isArchived = true)
        val txRepo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(archived),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(archived.id)
        vm.onReconcile("150.00")
        advanceUntilIdle()

        assertTrue(txRepo.observeTransactions().first().isEmpty())
        assertTrue(vm.uiState.value.reconcileError?.contains("Unarchive") == true)
    }

    @Test
    fun `reconcile reports already balanced and does not save transaction`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", initialBalanceMinor = MoneyMinor(100_00))
        val txRepo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(a1),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        vm.onReconcile("100.00")
        advanceUntilIdle()

        assertTrue(txRepo.observeTransactions().first().isEmpty())
        assertEquals("Account is already balanced.", vm.uiState.value.actionMessage)
        assertNull(vm.uiState.value.reconcileError)
    }

    @Test
    fun `reconcile rejects grand total scope`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash")
        val a2 = Account(id = 2L, name = "Bank")
        val txRepo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(a1, a2),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.selectGrandTotal()
        advanceUntilIdle()
        vm.onReconcile("100.00")
        advanceUntilIdle()

        assertTrue(txRepo.observeTransactions().first().isEmpty())
        assertEquals("Select a specific account to reconcile.", vm.uiState.value.reconcileError)
    }

    @Test
    fun `archive active account updates account and reports success`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", isArchived = false)
        val accountRepo = FakeAccountRepository(listOf(a1))
        val vm = buildViewModel(
            accounts = listOf(a1),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            accountRepository = accountRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        vm.onArchiveActiveAccount()
        advanceUntilIdle()

        val archived = accountRepo.observeAccounts().first().single { it.id == 1L }
        assertTrue(archived.isArchived)
        assertEquals("Account archived.", vm.uiState.value.actionMessage)
    }

    @Test
    fun `unarchive active account updates account and reports success`() = runTest(dispatcher) {
        val a1 = Account(id = 1L, name = "Cash", isArchived = true)
        val accountRepo = FakeAccountRepository(listOf(a1))
        val vm = buildViewModel(
            accounts = listOf(a1),
            categories = listOf(Category(id = 1L, name = "Food")),
            today = LocalDate.of(2026, 12, 15),
            accountRepository = accountRepo,
        )
        advanceUntilIdle()

        vm.selectScopeAccount(1L)
        advanceUntilIdle()
        vm.onUnarchiveActiveAccount()
        advanceUntilIdle()

        val unarchived = accountRepo.observeAccounts().first().single { it.id == 1L }
        assertFalse(unarchived.isArchived)
        assertEquals("Account unarchived.", vm.uiState.value.actionMessage)
    }

    private fun buildViewModel(
        accounts: List<Account> = emptyList(),
        transactions: List<Transaction> = emptyList(),
        categories: List<Category> = listOf(Category(id = 1L, name = "Food")),
        budgets: List<Budget> = emptyList(),
        today: LocalDate = LocalDate.of(2026, 12, 15),
        nowTime: LocalTime = LocalTime.of(12, 0),
        transactionRepository: FakeTransactionRepository = FakeTransactionRepository(transactions),
        accountRepository: FakeAccountRepository = FakeAccountRepository(accounts),
    ): TransactionsViewModel {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        val categoryRepository = FakeCategoryRepository(categories)
        val budgetRepository = FakeBudgetRepository(budgets)
        return TransactionsViewModel(
            transactionRepository = transactionRepository,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository,
            userPreferencesRepository = prefs,
            getApplicableBudgetsUseCase = GetApplicableBudgetsUseCase(
                categoryRepository = categoryRepository,
                budgetRepository = budgetRepository,
                transactionRepository = transactionRepository,
                budgetCalculator = BudgetCalculator(),
            ),
            today = { today },
            nowTime = { nowTime },
        )
    }

    @Test
    fun `saves the selected child category id`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val food = Category(id = 1L, name = "Food")
        val restaurant = Category(id = 2L, name = "Restaurant", parentId = 1L)
        val repo = FakeTransactionRepository(emptyList())
        val vm = buildViewModel(
            accounts = listOf(account),
            categories = listOf(food, restaurant),
            transactionRepository = repo,
        )
        advanceUntilIdle()

        vm.startCreate(
            type = TransactionType.EXPENSE,
            accountId = account.id,
            amountInput = "10",
            categoryId = restaurant.id,
        )
        vm.onSave()
        advanceUntilIdle()

        val saved = repo.observeTransactions().first().single()
        assertEquals(restaurant.id, saved.categoryId)
    }

    @Test
    fun `new transaction ignores an archived account`() = runTest(dispatcher) {
        val archived = Account(id = 1L, name = "Old account", isArchived = true)
        val active = Account(id = 2L, name = "Current account")
        val vm = buildViewModel(
            accounts = listOf(archived, active),
            categories = listOf(Category(id = 1L, name = "Food")),
        )
        advanceUntilIdle()

        vm.startCreate(
            type = TransactionType.EXPENSE,
            accountId = archived.id,
            categoryId = 1L,
            amountInput = "10",
        )
        advanceUntilIdle()

        assertEquals(active.id, vm.uiState.value.accountId)
    }

    @Test
    fun `new transaction defaults to the current time`() = runTest(dispatcher) {
        val vm = buildViewModel(
            accounts = listOf(Account(id = 1L, name = "Cash")),
            nowTime = LocalTime.of(14, 30),
        )
        advanceUntilIdle()

        vm.startCreate(type = TransactionType.EXPENSE, accountId = 1L, categoryId = 1L)
        advanceUntilIdle()

        assertEquals(LocalTime.of(14, 30), vm.uiState.value.time)
    }

    @Test
    fun `transactions sort by time within and across midnight`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val beforeMidnight = Transaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(10_00),
            date = LocalDate.of(2026, 12, 1),
            time = LocalTime.of(23, 59),
            accountId = account.id,
            categoryId = 1L,
        )
        val afterMidnight = Transaction(
            id = 2L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(10_00),
            date = LocalDate.of(2026, 12, 2),
            time = LocalTime.of(0, 1),
            accountId = account.id,
            categoryId = 1L,
        )
        val midnight = Transaction(
            id = 3L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(10_00),
            date = LocalDate.of(2026, 12, 2),
            time = LocalTime.MIDNIGHT,
            accountId = account.id,
            categoryId = 1L,
        )
        val vm = buildViewModel(
            accounts = listOf(account),
            transactions = listOf(beforeMidnight, afterMidnight, midnight),
        )
        advanceUntilIdle()

        assertEquals(listOf(2L, 3L, 1L), vm.uiState.value.scopedTransactions.map { it.id })
    }

    @Test
    fun `saving an edited template transaction keeps its template link and time`() = runTest(dispatcher) {
        val scheduled = LocalDate.of(2026, 12, 1)
        val existing = Transaction(
            id = 100L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(25_00),
            date = scheduled,
            time = LocalTime.of(9, 15),
            accountId = 1L,
            categoryId = 1L,
            note = "Rent",
            templateId = 7L,
            templateScheduledDate = scheduled,
        )
        val txRepo = FakeTransactionRepository(listOf(existing))
        val vm = buildViewModel(
            accounts = listOf(Account(id = 1L, name = "Cash")),
            transactions = listOf(existing),
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        vm.startEdit(existing)
        advanceUntilIdle()
        vm.onSave()
        advanceUntilIdle()

        val saved = txRepo.observeTransactions().first().single { it.id == 100L }
        assertEquals(7L, saved.templateId)
        assertEquals(scheduled, saved.templateScheduledDate)
        assertEquals(LocalTime.of(9, 15), saved.time)
    }

    @Test
    fun `expense form reports an over-budget warning`() = runTest(dispatcher) {
        val foodId = 1L
        val vm = buildViewModel(
            accounts = listOf(Account(id = 1L, name = "Cash")),
            categories = listOf(Category(id = foodId, name = "Food")),
            budgets = listOf(
                Budget(
                    id = 10L,
                    categoryId = foodId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 12, 1),
                    rolloverMode = RolloverMode.NONE,
                ),
            ),
            transactions = listOf(
                Transaction(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(90_00),
                    date = LocalDate.of(2026, 12, 2),
                    accountId = 1L,
                    categoryId = foodId,
                ),
            ),
        )
        advanceUntilIdle()

        vm.startCreate(
            type = TransactionType.EXPENSE,
            accountId = 1L,
            amountInput = "20",
            categoryId = foodId,
        )
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.overBudgetWarning)
        assertTrue(vm.uiState.value.canSave)
    }

    private class FakeCategoryRepository(categories: List<Category>) : CategoryRepository {
        private val byId = categories.associateBy { it.id }
        override fun observeCategories(): Flow<List<Category>> =
            MutableStateFlow(byId.values.toList())
        override fun observeCategory(id: Long): Flow<Category?> =
            MutableStateFlow(byId[id])
        override fun observeAncestorChain(id: Long): Flow<List<Category>> {
            val chain = mutableListOf<Category>()
            var parentId = byId[id]?.parentId
            while (parentId != null) {
                val parent = byId[parentId] ?: break
                chain += parent
                parentId = parent.parentId
            }
            return MutableStateFlow(chain)
        }
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> {
            fun collect(categoryId: Long): Set<Long> =
                setOf(categoryId) + byId.values.filter { it.parentId == categoryId }
                    .flatMap { collect(it.id) }
            return MutableStateFlow(collect(id))
        }
        override suspend fun upsert(category: Category): Long = category.id
        override suspend fun delete(category: Category) = Unit
    }

    private class FakeBudgetRepository(budgets: List<Budget>) : BudgetRepository {
        private val state = MutableStateFlow(budgets)
        override fun observeBudgets(): Flow<List<Budget>> = state
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> =
            state.map { list -> list.filter { it.categoryId == categoryId } }
        override suspend fun upsert(budget: Budget): Long {
            state.value = state.value.filterNot { it.id == budget.id } + budget
            return budget.id
        }
        override suspend fun delete(budget: Budget) {
            state.value = state.value.filterNot { it.id == budget.id }
        }
    }

    private class FakeAccountRepository(
        accounts: List<Account> = emptyList(),
    ) : AccountRepository {
        private val state = MutableStateFlow(accounts)
        override fun observeAccounts(): Flow<List<Account>> = state
        override fun observeAccount(id: Long): Flow<Account?> = state.map { it.firstOrNull { a -> a.id == id } }
        override suspend fun upsert(account: Account): Long {
            val id = if (account.id == 0L) (state.value.maxOfOrNull { it.id } ?: 0L) + 1 else account.id
            val saved = account.copy(id = id)
            state.value = state.value.filterNot { it.id == id } + saved
            return id
        }
        override suspend fun delete(account: Account) {
            state.value = state.value.filterNot { it.id == account.id }
        }
    }

    private class FakeTransactionRepository(initial: List<Transaction>) : TransactionRepository {
        private val state = MutableStateFlow(initial)
        override fun observeById(id: Long): Flow<Transaction?> =
            state.map { list -> list.firstOrNull { it.id == id } }
        override fun observeTransactions(): Flow<List<Transaction>> = state
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = state.map { list ->
            list.filter { tx ->
                tx.categoryId in categoryIds && !tx.date.isBefore(start) && !tx.date.isAfter(end)
            }
        }
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = observeTransactionsByCategoryIdsAndDateRange(categoryIds, start, end)
        override suspend fun upsert(transaction: Transaction): Long {
            val id = if (transaction.id == 0L) (state.value.maxOfOrNull { it.id } ?: 0L) + 1 else transaction.id
            val saved = transaction.copy(id = id)
            state.value = state.value.filterNot { it.id == id } + saved
            return id
        }
        override suspend fun recordTemplateOccurrence(
            transaction: Transaction,
            templateId: Long,
            scheduledDate: LocalDate,
        ): Boolean {
            val exists = state.value.any {
                it.templateId == templateId && it.templateScheduledDate == scheduledDate
            }
            if (!exists) upsert(transaction)
            return !exists
        }
        override suspend fun delete(transaction: Transaction) {
            state.value = state.value.filterNot { it.id == transaction.id }
        }
    }
}
