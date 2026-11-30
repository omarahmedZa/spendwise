package com.myexpenseslite.presentation.transaction

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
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
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionsViewModelTest {

    @Test
    fun `editing transaction date moves it out of period and recomputes summary`() = runTest {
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

    private class FakeCategoryRepository(categories: List<Category>) : CategoryRepository {
        private val byId = categories.associateBy { it.id }
        override fun observeCategories(): Flow<List<Category>> =
            MutableStateFlow(byId.values.toList())
        override fun observeCategory(id: Long): Flow<Category?> =
            MutableStateFlow(byId[id])
        override fun observeAncestorChain(id: Long): Flow<List<Category>> =
            MutableStateFlow(emptyList())
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> =
            MutableStateFlow(setOf(id))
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
        override suspend fun recordRecurringOccurrence(
            transaction: Transaction,
            recurringRuleId: Long,
            scheduledDate: LocalDate,
        ): Boolean {
            val exists = state.value.any {
                it.recurringRuleId == recurringRuleId && it.recurringScheduledDate == scheduledDate
            }
            if (!exists) upsert(transaction)
            return !exists
        }
        override suspend fun delete(transaction: Transaction) {
            state.value = state.value.filterNot { it.id == transaction.id }
        }
    }
}
