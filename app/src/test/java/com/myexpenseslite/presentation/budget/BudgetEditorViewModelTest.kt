package com.myexpenseslite.presentation.budget

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetEditorViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 11, 30)
    private val food = Category(id = 1L, name = "Food")
    private val groceries = Category(id = 2L, name = "Groceries", parentId = 1L)

    private lateinit var budgetRepository: FakeBudgetRepository
    private lateinit var vm: BudgetEditorViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        budgetRepository = FakeBudgetRepository()
        vm = BudgetEditorViewModel(
            budgetRepository = budgetRepository,
            categoryRepository = FakeCategoryRepository(listOf(food, groceries)),
            userPreferencesRepository = prefs(),
            today = { today },
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `valid budget can be saved`() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.onAmountChange("100.00")
        vm.onCategorySelect(groceries.id)
        vm.onPeriodTypeSelect(BudgetPeriodType.MONTHLY)
        vm.onRolloverModeSelect(RolloverMode.CARRY_UNUSED)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.saveCompleted)
        assertEquals(1, budgetRepository.saved.size)
        val saved = budgetRepository.saved.single()
        assertEquals(MoneyMinor(100_00), saved.amountMinor)
        assertEquals(groceries.id, saved.categoryId)
        assertEquals(BudgetPeriodType.MONTHLY, saved.periodType)
        assertEquals(RolloverMode.CARRY_UNUSED, saved.rolloverMode)
    }

    @Test
    fun `amount must be greater than zero`() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.onAmountChange("0")
        vm.onCategorySelect(food.id)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertEquals("Amount must be greater than 0", vm.uiState.value.amountError)
        assertTrue(budgetRepository.saved.isEmpty())
    }

    @Test
    fun `category is required`() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.onAmountChange("50.00")
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertEquals("Category is required", vm.uiState.value.categoryError)
    }

    @Test
    fun `custom range requires valid end date`() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.onAmountChange("50.00")
        vm.onCategorySelect(food.id)
        vm.onPeriodTypeSelect(BudgetPeriodType.CUSTOM_RANGE)
        vm.onStartDateChange(LocalDate.of(2026, 11, 10))
        vm.onEndDateChange(LocalDate.of(2026, 11, 1))
        advanceUntilIdle()

        assertFalse(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()
        assertEquals("End date must be on or after start date", vm.uiState.value.dateRangeError)
        assertTrue(budgetRepository.saved.isEmpty())
    }

    @Test
    fun `custom range saves with end date`() = runTest(dispatcher) {
        advanceUntilIdle()
        vm.onAmountChange("75.00")
        vm.onCategorySelect(food.id)
        vm.onPeriodTypeSelect(BudgetPeriodType.CUSTOM_RANGE)
        vm.onStartDateChange(LocalDate.of(2026, 11, 1))
        vm.onEndDateChange(LocalDate.of(2026, 11, 15))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.canSave)
        vm.onSave()
        advanceUntilIdle()

        val saved = budgetRepository.saved.single()
        assertEquals(BudgetPeriodType.CUSTOM_RANGE, saved.periodType)
        assertEquals(LocalDate.of(2026, 11, 1), saved.startDate)
        assertEquals(LocalDate.of(2026, 11, 15), saved.endDate)
    }

    private fun prefs(currencyCode: String = "USD"): UserPreferencesRepository =
        mockk<UserPreferencesRepository>().also { every { it.getCurrencyCode() } returns currencyCode }

    private class FakeCategoryRepository(
        private val categories: List<Category>,
    ) : CategoryRepository {
        override fun observeCategories(): Flow<List<Category>> = flowOf(categories)
        override fun observeCategory(id: Long): Flow<Category?> = flowOf(categories.firstOrNull { it.id == id })
        override fun observeAncestorChain(id: Long): Flow<List<Category>> = flowOf(emptyList())
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(setOf(id))
        override suspend fun upsert(category: Category): Long = category.id
        override suspend fun delete(category: Category) = Unit
    }

    @Test
    fun `loadBudget applies once and user edits survive later budget emissions`() = runTest(dispatcher) {
        val budget = Budget(
            id = 10L,
            categoryId = food.id,
            amountMinor = MoneyMinor(100_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            rolloverMode = RolloverMode.NONE,
        )
        val budgetsFlow = MutableStateFlow(listOf(budget))
        val repo = FakeBudgetRepository(budgetsFlow = budgetsFlow)
        val viewModel = BudgetEditorViewModel(
            budgetRepository = repo,
            categoryRepository = FakeCategoryRepository(listOf(food, groceries)),
            userPreferencesRepository = prefs(),
            today = { today },
        )
        advanceUntilIdle()

        viewModel.loadBudget(10L)
        advanceUntilIdle()
        assertEquals("100.00", viewModel.uiState.value.amountInput)

        viewModel.onAmountChange("222.00")
        advanceUntilIdle()

        budgetsFlow.value = listOf(
            budget.copy(amountMinor = MoneyMinor(999_00), rolloverMode = RolloverMode.BOTH),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("222.00", state.amountInput)
        assertEquals(food.id, state.selectedCategoryId)
        assertEquals(RolloverMode.NONE, state.rolloverMode)
    }

    @Test
    fun `upsert failure clears saving and surfaces save error`() = runTest(dispatcher) {
        val repo = FakeBudgetRepository(failOnUpsert = RuntimeException("disk full"))
        val viewModel = BudgetEditorViewModel(
            budgetRepository = repo,
            categoryRepository = FakeCategoryRepository(listOf(food, groceries)),
            userPreferencesRepository = prefs(),
            today = { today },
        )
        advanceUntilIdle()

        viewModel.onAmountChange("50.00")
        viewModel.onCategorySelect(food.id)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.canSave)

        viewModel.onSave()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertFalse(state.saveCompleted)
        assertEquals("disk full", state.saveError)
    }

    private class FakeBudgetRepository(
        budgetsFlow: MutableStateFlow<List<Budget>> = MutableStateFlow(emptyList()),
        private val failOnUpsert: Throwable? = null,
    ) : BudgetRepository {
        val saved = mutableListOf<Budget>()
        private val budgetsFlow = budgetsFlow

        override fun observeBudgets(): Flow<List<Budget>> = budgetsFlow
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> =
            MutableStateFlow(budgetsFlow.value.filter { it.categoryId == categoryId })
        override suspend fun upsert(budget: Budget): Long {
            failOnUpsert?.let { throw it }
            saved.add(budget)
            val current = budgetsFlow.value.toMutableList()
            current.removeAll { it.id == budget.id && budget.id != 0L }
            current.add(budget)
            budgetsFlow.value = current
            return budget.id.takeIf { it != 0L } ?: (current.size.toLong())
        }
        override suspend fun delete(budget: Budget) {
            budgetsFlow.value = budgetsFlow.value.filterNot { it.id == budget.id }
        }
    }
}
