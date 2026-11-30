package com.myexpenseslite.presentation.expense

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import com.myexpenseslite.domain.usecase.GetApplicableBudgetsUseCase
import com.myexpenseslite.domain.usecase.SaveTransactionUseCase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddExpenseViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 11, 30)
    private val foodId = 1L
    private val groceriesId = 2L
    private val accountId = 1L

    private lateinit var vm: AddExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        vm = buildViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `typing amount updates remaining after expense live`() = runTest(dispatcher) {
        vm.onCategorySelect(groceriesId)
        advanceUntilIdle()
        vm.onAmountChange("45.00")
        advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(MoneyMinor(35_00), state.primaryImpact?.remainingAfter)
    }

    @Test
    fun `over budget sets warning but allows save`() = runTest(dispatcher) {
        vm.onCategorySelect(groceriesId)
        advanceUntilIdle()
        vm.onAmountChange("90.00")
        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state.primaryImpact?.isOverBudget == true)
        assertTrue(state.canSave)
        assertNotNull(state.overBudgetWarning)
    }

    private fun buildViewModel(): AddExpenseViewModel {
        val food = Category(id = foodId, name = "Food", parentId = null)
        val groceries = Category(id = groceriesId, name = "Groceries", parentId = foodId)
        val groceriesBudget = Budget(
            id = 11L,
            categoryId = groceriesId,
            amountMinor = MoneyMinor(80_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )

        val categoryRepository = FakeCategoryRepository(
            categories = listOf(food, groceries),
            childrenByParent = mapOf(foodId to listOf(groceriesId)),
        )
        val budgetRepository = FakeBudgetRepository(budgets = listOf(groceriesBudget))
        val transactionRepository = FakeTransactionRepository()
        val accountRepository = FakeAccountRepository()

        val getApplicableBudgetsUseCase = GetApplicableBudgetsUseCase(
            categoryRepository = categoryRepository,
            budgetRepository = budgetRepository,
            transactionRepository = transactionRepository,
            budgetCalculator = BudgetCalculator(),
        )
        val saveTransactionUseCase = SaveTransactionUseCase(transactionRepository)

        return AddExpenseViewModel(
            getApplicableBudgetsUseCase = getApplicableBudgetsUseCase,
            saveTransactionUseCase = saveTransactionUseCase,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository,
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
        private val transactions: List<Transaction> = emptyList(),
    ) : TransactionRepository {
        val saved = mutableListOf<Transaction>()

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

        override suspend fun upsert(transaction: Transaction): Long {
            saved.add(transaction)
            return transaction.id.takeIf { it != 0L } ?: 1L
        }

        override suspend fun delete(transaction: Transaction) = Unit
    }

    private class FakeAccountRepository : AccountRepository {
        override fun observeAccounts() = flowOf(emptyList<com.myexpenseslite.domain.model.Account>())
        override fun observeAccount(id: Long) = flowOf<com.myexpenseslite.domain.model.Account?>(null)
        override suspend fun upsert(account: com.myexpenseslite.domain.model.Account): Long = account.id
        override suspend fun delete(account: com.myexpenseslite.domain.model.Account) = Unit
    }
}
