package com.myexpenseslite.presentation.budget

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import com.myexpenseslite.domain.usecase.ObserveBudgetOverviewUseCase
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetOverviewViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 11, 30)
    private val foodId = 1L
    private val groceriesId = 2L

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `overview exposes rollover effect and status`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 10, 1),
                    rolloverMode = RolloverMode.CARRY_UNUSED,
                ),
            ),
            transactions = listOf(
                Transaction(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(75_00),
                    date = LocalDate.of(2026, 10, 15),
                    accountId = 1L,
                    categoryId = groceriesId,
                ),
                Transaction(
                    id = 2L,
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(130_00),
                    date = LocalDate.of(2026, 11, 10),
                    accountId = 1L,
                    categoryId = groceriesId,
                ),
            ),
        )
        advanceUntilIdle()
        val item = vm.uiState.value.items.first()
        assertEquals(MoneyMinor(25_00), item.rolloverInMinor)
        assertEquals(BudgetStatus.OVER_BUDGET, item.status)
    }

    @Test
    fun `near limit when spent is at least eighty percent of available`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 11, 1),
                ),
            ),
            transactions = listOf(
                Transaction(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(80_00),
                    date = LocalDate.of(2026, 11, 10),
                    accountId = 1L,
                    categoryId = groceriesId,
                ),
            ),
        )
        advanceUntilIdle()
        assertEquals(BudgetStatus.NEAR_LIMIT, vm.uiState.value.items.first().status)
    }

    @Test
    fun `on track when under eighty percent`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 11, 1),
                ),
            ),
            transactions = listOf(
                Transaction(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(79_99),
                    date = LocalDate.of(2026, 11, 10),
                    accountId = 1L,
                    categoryId = groceriesId,
                ),
            ),
        )
        advanceUntilIdle()
        assertEquals(BudgetStatus.ON_TRACK, vm.uiState.value.items.first().status)
    }

    @Test
    fun `no activity when spent is zero and no rollover`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 11, 1),
                ),
            ),
            transactions = emptyList(),
        )
        advanceUntilIdle()
        assertEquals(BudgetStatus.NO_ACTIVITY, vm.uiState.value.items.first().status)
    }

    @Test
    fun `ended monthly budget shows its final period`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = LocalDate.of(2026, 1, 1),
                    endDate = LocalDate.of(2026, 11, 15),
                ),
            ),
            transactions = emptyList(),
        )
        advanceUntilIdle()

        assertEquals(LocalDate.of(2026, 11, 15), vm.uiState.value.items.single().period.end)
    }

    @Test
    fun `deleteBudget removes the budget`() = runTest(dispatcher) {
        val budget = Budget(
            id = 7L,
            categoryId = groceriesId,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
        )
        val repo = FakeBudgetRepository(listOf(budget))
        val vm = buildViewModel(budgets = listOf(budget), transactions = emptyList(), budgetRepository = repo)
        advanceUntilIdle()

        vm.deleteBudget(7L)
        advanceUntilIdle()

        assertEquals(listOf(7L), repo.deletedIds)
    }

    @Test
    fun `ended custom range budgets stay visible`() = runTest(dispatcher) {
        val vm = buildViewModel(
            budgets = listOf(
                Budget(
                    id = 1L,
                    categoryId = groceriesId,
                    amountMinor = MoneyMinor(100_00),
                    periodType = BudgetPeriodType.CUSTOM_RANGE,
                    startDate = LocalDate.of(2026, 11, 1),
                    endDate = LocalDate.of(2026, 11, 30),
                ),
            ),
            transactions = emptyList(),
        )
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.items.size)
        assertTrue(vm.uiState.value.items.single().period.label.isNotBlank())
    }

    private fun buildViewModel(
        budgets: List<Budget>,
        transactions: List<Transaction>,
        budgetRepository: FakeBudgetRepository = FakeBudgetRepository(budgets),
    ): BudgetOverviewViewModel {
        val food = Category(id = foodId, name = "Food")
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val categoryRepository = FakeCategoryRepository(
            categories = listOf(food, groceries),
            childrenByParent = mapOf(foodId to listOf(groceriesId)),
        )
        val transactionRepository = FakeTransactionRepository(transactions)
        val useCase = ObserveBudgetOverviewUseCase(
            budgetRepository = budgetRepository,
            categoryRepository = categoryRepository,
            transactionRepository = transactionRepository,
            budgetCalculator = BudgetCalculator(),
        )
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        return BudgetOverviewViewModel(
            observeBudgetOverviewUseCase = useCase,
            budgetRepository = budgetRepository,
            userPreferencesRepository = prefs,
            today = { today },
        )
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
            fun walk(nodeId: Long) {
                ids.add(nodeId)
                childrenByParent[nodeId].orEmpty().forEach { walk(it) }
            }
            walk(id)
            return flowOf(ids)
        }
        override suspend fun upsert(category: Category): Long = category.id
        override suspend fun delete(category: Category) = Unit
    }

    @Test
    fun `deleteBudget surfaces a failure instead of crashing`() = runTest(dispatcher) {
        val budget = Budget(
            id = 9L,
            categoryId = groceriesId,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
        )
        val repo = FakeBudgetRepository(listOf(budget)).apply { failDelete = true }
        val vm = buildViewModel(budgets = listOf(budget), transactions = emptyList(), budgetRepository = repo)
        advanceUntilIdle()

        vm.deleteBudget(9L)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.deleteError?.contains("Could not delete budget") == true)

        repo.emitChange()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.deleteError?.contains("Could not delete budget") == true)
    }

    private class FakeBudgetRepository(budgets: List<Budget>) : BudgetRepository {
        private val state = kotlinx.coroutines.flow.MutableStateFlow(budgets)
        val deletedIds = mutableListOf<Long>()
        var failDelete = false

        fun emitChange() {
            state.value = state.value.map { it.copy(amountMinor = MoneyMinor(it.amountMinor.cents + 1)) }
        }
        override fun observeBudgets(): Flow<List<Budget>> = state
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> =
            state.map { list -> list.filter { it.categoryId == categoryId } }
        override suspend fun upsert(budget: Budget): Long {
            state.value = state.value.filterNot { it.id == budget.id } + budget
            return budget.id
        }
        override suspend fun delete(budget: Budget) {
            if (failDelete) error("disk full")
            deletedIds += budget.id
            state.value = state.value.filterNot { it.id == budget.id }
        }
    }

    private class FakeTransactionRepository(
        private val transactions: List<Transaction>,
    ) : TransactionRepository {
        override fun observeById(id: Long): Flow<Transaction?> = flowOf(transactions.firstOrNull { it.id == id })
        override fun observeTransactions(): Flow<List<Transaction>> = flowOf(transactions)
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = flowOf(
            transactions.filter { tx ->
                tx.categoryId in categoryIds && !tx.date.isBefore(start) && !tx.date.isAfter(end)
            },
        )
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = observeTransactionsByCategoryIdsAndDateRange(categoryIds, start, end)
        override suspend fun upsert(transaction: Transaction): Long = transaction.id
        override suspend fun recordTemplateOccurrence(
            transaction: Transaction,
            templateId: Long,
            scheduledDate: LocalDate,
        ): Boolean = false
        override suspend fun delete(transaction: Transaction) = Unit
    }
}
