package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetApplicableBudgetsUseCaseTest {

    private val foodId = 1L
    private val groceriesId = 2L
    private val accountId = 1L

    @Test
    fun `subcategory expense affects child budget and parent rollup budget`() = runTest {
        // Food has budget, Groceries(child) has budget; expense in Groceries
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)

        val foodBudget = Budget(
            id = 10L,
            categoryId = foodId,
            amountMinor = MoneyMinor(300_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )
        val groceriesBudget = Budget(
            id = 11L,
            categoryId = groceriesId,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )

        val transactions = listOf(
            Transaction(
                id = 100L,
                type = TransactionType.EXPENSE,
                amountMinor = MoneyMinor(45_00),
                date = nov(30),
                accountId = accountId,
                categoryId = groceriesId,
            ),
        )

        val categoryRepository = FakeCategoryRepository(
            categories = listOf(food, groceries),
            childrenByParent = mapOf(foodId to listOf(groceriesId)),
        )
        val budgetRepository = FakeBudgetRepository(
            budgets = listOf(foodBudget, groceriesBudget),
        )
        val transactionRepository = FakeTransactionRepository(transactions = transactions)

        val useCase = GetApplicableBudgetsUseCase(
            categoryRepository = categoryRepository,
            budgetRepository = budgetRepository,
            transactionRepository = transactionRepository,
            budgetCalculator = BudgetCalculator(),
        )

        val result = useCase.execute(categoryId = groceriesId, date = nov(30)).first()
        assertEquals(2, result.size)
        assertEquals(BudgetScope.DIRECT, result.first { it.category.id == groceriesId }.scope)
        assertEquals(BudgetScope.ANCESTOR_ROLLUP, result.first { it.category.id == foodId }.scope)
        assertEquals(MoneyMinor(45_00), result.first { it.category.id == foodId }.summary.spentMinor)
    }

    @Test
    fun `direct budget is sorted before ancestor rollup and impactFor reflects draft`() = runTest {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val foodBudget = Budget(
            id = 10L,
            categoryId = foodId,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )
        val groceriesBudget = Budget(
            id = 11L,
            categoryId = groceriesId,
            amountMinor = MoneyMinor(50_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )
        val transactions = listOf(
            Transaction(
                id = 100L,
                type = TransactionType.EXPENSE,
                amountMinor = MoneyMinor(45_00),
                date = nov(30),
                accountId = accountId,
                categoryId = groceriesId,
            ),
        )
        val useCase = GetApplicableBudgetsUseCase(
            categoryRepository = FakeCategoryRepository(
                categories = listOf(food, groceries),
                childrenByParent = mapOf(foodId to listOf(groceriesId)),
            ),
            budgetRepository = FakeBudgetRepository(budgets = listOf(foodBudget, groceriesBudget)),
            transactionRepository = FakeTransactionRepository(transactions = transactions),
            budgetCalculator = BudgetCalculator(),
        )

        val result = useCase.execute(categoryId = groceriesId, date = nov(30)).first()
        assertEquals(listOf(BudgetScope.DIRECT, BudgetScope.ANCESTOR_ROLLUP), result.map { it.scope })
        val direct = result.first()
        val impact = direct.impactFor(MoneyMinor(10_00))
        assertEquals(MoneyMinor(5_00), direct.summary.remainingMinor)
        assertEquals(MoneyMinor(-5_00), impact.remainingAfter)
        assertEquals(true, impact.isOverBudget)
        assertEquals(MoneyMinor(5_00), impact.overBy)
    }

    @Test
    fun `returns empty when no active budgets on selected or ancestors`() = runTest {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val useCase = GetApplicableBudgetsUseCase(
            categoryRepository = FakeCategoryRepository(
                categories = listOf(food, groceries),
                childrenByParent = mapOf(foodId to listOf(groceriesId)),
            ),
            budgetRepository = FakeBudgetRepository(budgets = emptyList()),
            transactionRepository = FakeTransactionRepository(transactions = emptyList()),
            budgetCalculator = BudgetCalculator(),
        )

        val result = useCase.execute(categoryId = groceriesId, date = nov(30)).first()
        assertEquals(emptyList<ApplicableBudget>(), result)
    }

    @Test
    fun `carry unused rollover is applied across periods for direct budget`() = runTest {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val budget = Budget(
            id = 10L,
            categoryId = foodId,
            amountMinor = MoneyMinor(300_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.CARRY_UNUSED,
        )
        val transactions = listOf(
            Transaction(id = 1L, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(100_00), date = LocalDate.of(2026, 11, 10), accountId = accountId, categoryId = foodId),
            Transaction(id = 2L, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(50_00), date = LocalDate.of(2026, 12, 10), accountId = accountId, categoryId = foodId),
        )
        val useCase = GetApplicableBudgetsUseCase(
            categoryRepository = FakeCategoryRepository(categories = listOf(food)),
            budgetRepository = FakeBudgetRepository(budgets = listOf(budget)),
            transactionRepository = FakeTransactionRepository(transactions = transactions),
            budgetCalculator = BudgetCalculator(),
        )

        val result = useCase.execute(categoryId = foodId, date = LocalDate.of(2026, 12, 15)).first()

        assertEquals(1, result.size)
        val summary = result.single().summary
        assertEquals(MoneyMinor(300_00), summary.baseMinor)
        assertEquals(MoneyMinor(200_00), summary.rolloverMinor)
        assertEquals(MoneyMinor(500_00), summary.availableMinor)
        assertEquals(MoneyMinor(50_00), summary.spentMinor)
        assertEquals(MoneyMinor(450_00), summary.remainingMinor)
    }

    @Test
    fun `carry overspend rollover is applied across periods for ancestor rollup budget`() = runTest {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val foodBudget = Budget(
            id = 10L,
            categoryId = foodId,
            amountMinor = MoneyMinor(300_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.CARRY_OVERSPEND,
        )
        val transactions = listOf(
            Transaction(id = 1L, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(350_00), date = LocalDate.of(2026, 11, 10), accountId = accountId, categoryId = groceriesId),
            Transaction(id = 2L, type = TransactionType.EXPENSE, amountMinor = MoneyMinor(20_00), date = LocalDate.of(2026, 12, 10), accountId = accountId, categoryId = groceriesId),
        )
        val useCase = GetApplicableBudgetsUseCase(
            categoryRepository = FakeCategoryRepository(
                categories = listOf(food, groceries),
                childrenByParent = mapOf(foodId to listOf(groceriesId)),
            ),
            budgetRepository = FakeBudgetRepository(budgets = listOf(foodBudget)),
            transactionRepository = FakeTransactionRepository(transactions = transactions),
            budgetCalculator = BudgetCalculator(),
        )

        val result = useCase.execute(categoryId = groceriesId, date = LocalDate.of(2026, 12, 15)).first()

        assertEquals(1, result.size)
        val applicable = result.single()
        assertEquals(BudgetScope.ANCESTOR_ROLLUP, applicable.scope)
        val summary = applicable.summary
        assertEquals(MoneyMinor(300_00), summary.baseMinor)
        assertEquals(MoneyMinor(-50_00), summary.rolloverMinor)
        assertEquals(MoneyMinor(250_00), summary.availableMinor)
        assertEquals(MoneyMinor(20_00), summary.spentMinor)
        assertEquals(MoneyMinor(230_00), summary.remainingMinor)
    }

    private fun nov(day: Int): LocalDate = LocalDate.of(2026, 11, day)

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

    private class FakeBudgetRepository(
        private val budgets: List<Budget>,
    ) : BudgetRepository {
        override fun observeBudgets(): Flow<List<Budget>> = flowOf(budgets)

        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> =
            flowOf(budgets.filter { it.categoryId == categoryId })

        override suspend fun upsert(budget: Budget): Long = budget.id

        override suspend fun delete(budget: Budget) = Unit
    }

    private class FakeTransactionRepository(
        private val transactions: List<Transaction>,
    ) : TransactionRepository {
        override fun observeById(id: Long): Flow<Transaction?> =
            flowOf(transactions.firstOrNull { it.id == id })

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

        override suspend fun recordRecurringOccurrence(
            transaction: Transaction,
            recurringRuleId: Long,
            scheduledDate: LocalDate,
        ): Boolean = false

        override suspend fun delete(transaction: Transaction) = Unit
    }
}
