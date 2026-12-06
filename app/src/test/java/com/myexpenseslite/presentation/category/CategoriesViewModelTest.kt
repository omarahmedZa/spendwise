package com.myexpenseslite.presentation.category

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest {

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
    fun `onIconChange updates icon input and save persists icon`() = runTest(dispatcher) {
        val repo = FakeCategoryRepository()
        val vm = buildViewModel(repo)
        advanceUntilIdle()

        vm.onNameChange("Food")
        vm.onIconChange("Restaurant")
        assertTrue("Add must be enabled for a new top-level category", vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()

        assertEquals(1, repo.categories.size)
        assertEquals("Restaurant", repo.categories.single().icon)
        assertNull(vm.uiState.value.iconInput)
    }

    @Test
    fun `startEdit loads icon and save can clear it`() = runTest(dispatcher) {
        val repo = FakeCategoryRepository(
            initialCategories = listOf(Category(id = 1L, name = "Food", icon = "Restaurant"))
        )
        val vm = buildViewModel(repo)
        advanceUntilIdle()

        vm.startEdit(repo.categories.single())
        assertEquals("Restaurant", vm.uiState.value.iconInput)

        vm.onIconChange(null)
        vm.onSave()
        advanceUntilIdle()

        assertEquals(null, repo.categories.single().icon)
    }

    @Test
    fun `category used by a transaction is blocked from deletion`() = runTest(dispatcher) {
        val food = Category(id = 1L, name = "Food")
        val repo = FakeCategoryRepository(listOf(food))
        val vm = CategoriesViewModel(
            categoryRepository = repo,
            transactionRepository = FakeTransactionRepository(
                listOf(
                    Transaction(
                        id = 1L,
                        type = TransactionType.EXPENSE,
                        amountMinor = MoneyMinor(100),
                        date = LocalDate.of(2026, 12, 1),
                        accountId = 1L,
                        categoryId = food.id,
                    ),
                ),
            ),
            budgetRepository = FakeBudgetRepository(),
            templateRepository = FakeTemplateRepository(),
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.blockedCategoryIds.contains(food.id))

        vm.onDelete(food)
        advanceUntilIdle()

        assertEquals(1, repo.categories.size)
    }

    @Test
    fun `rejects self and descendant parents without disabling valid moves`() = runTest(dispatcher) {
        val repo = FakeCategoryRepository(
            initialCategories = listOf(
                Category(id = 1L, name = "Food"),
                Category(id = 2L, name = "Groceries", parentId = 1L),
                Category(id = 3L, name = "Coffee", parentId = 2L),
                Category(id = 4L, name = "Housing"),
            ),
        )
        val vm = buildViewModel(repo)
        advanceUntilIdle()

        vm.startEdit(repo.categories.first { it.id == 1L })
        vm.onParentChange(1L)
        assertTrue(!vm.uiState.value.canSave)
        vm.onParentChange(3L)
        assertTrue(!vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertEquals(null, repo.categories.first { it.name == "Food" }.parentId)
        assertTrue(vm.uiState.value.nameError?.contains("subcategory") == true)

        vm.onParentChange(4L)
        assertTrue(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertEquals(4L, repo.categories.first { it.name == "Food" }.parentId)
    }

    private fun buildViewModel(
        categoryRepository: FakeCategoryRepository,
        transactionRepository: TransactionRepository = FakeTransactionRepository(),
        budgetRepository: BudgetRepository = FakeBudgetRepository(),
        templateRepository: TemplateRepository = FakeTemplateRepository(),
    ) = CategoriesViewModel(
        categoryRepository = categoryRepository,
        transactionRepository = transactionRepository,
        budgetRepository = budgetRepository,
        templateRepository = templateRepository,
    )

    private class FakeTransactionRepository(
        private val transactions: List<Transaction> = emptyList(),
    ) : TransactionRepository {
        override fun observeById(id: Long): Flow<Transaction?> = flowOf(transactions.firstOrNull { it.id == id })
        override fun observeTransactions(): Flow<List<Transaction>> = flowOf(transactions)
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = flowOf(emptyList())
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = flowOf(emptyList())
        override suspend fun upsert(transaction: Transaction): Long = transaction.id
        override suspend fun recordTemplateOccurrence(
            transaction: Transaction,
            templateId: Long,
            scheduledDate: LocalDate,
        ): Boolean = false
        override suspend fun delete(transaction: Transaction) = Unit
    }

    private class FakeBudgetRepository : BudgetRepository {
        override fun observeBudgets(): Flow<List<Budget>> = flowOf(emptyList())
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> = flowOf(emptyList())
        override suspend fun upsert(budget: Budget): Long = budget.id
        override suspend fun delete(budget: Budget) = Unit
    }

    private class FakeTemplateRepository : TemplateRepository {
        override fun observeTemplates(): Flow<List<Template>> = flowOf(emptyList())
        override fun observeActivePeriodicTemplates(): Flow<List<Template>> = flowOf(emptyList())
        override suspend fun upsert(template: Template): Long = template.id
        override suspend fun delete(template: Template) = Unit
    }

    private class FakeCategoryRepository(
        initialCategories: List<Category> = emptyList(),
    ) : CategoryRepository {
        val categories = initialCategories.toMutableList()
        private val flow = MutableStateFlow(categories.toList())
        private var nextId = (categories.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun observeCategories(): Flow<List<Category>> = flow

        override fun observeCategory(id: Long): Flow<Category?> = flow.map { list -> list.firstOrNull { it.id == id } }

        override fun observeAncestorChain(id: Long): Flow<List<Category>> = flow.map { emptyList() }

        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flow.map { setOf(id) }

        override suspend fun upsert(category: Category): Long {
            val id = if (category.id == 0L) nextId++ else category.id
            val record = category.copy(id = id)
            val idx = categories.indexOfFirst { it.id == id }
            if (idx >= 0) categories[idx] = record else categories.add(record)
            flow.value = categories.toList()
            return id
        }

        override suspend fun delete(category: Category) {
            categories.removeAll { it.id == category.id }
            flow.value = categories.toList()
        }
    }
}