package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerateDueRecurringTransactionsUseCaseTest {

    @Test
    fun `concurrent executions do not generate duplicate due transactions`() = runTest {
        val rule = RecurringRule(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(10_00),
            accountId = 1L,
            categoryId = 1L,
            startDate = LocalDate.of(2026, 11, 1),
            frequency = RecurrenceFrequency.MONTHLY,
            lastGeneratedDate = null,
            isActive = true,
        )
        val ruleRepo = FakeRecurringRuleRepository(listOf(rule))
        val txRepo = FakeTransactionRepository()
        val useCase = GenerateDueRecurringTransactionsUseCase(ruleRepo, txRepo)

        val results = awaitAll(
            async { useCase.execute(LocalDate.of(2026, 11, 30)) },
            async { useCase.execute(LocalDate.of(2026, 11, 30)) },
        )

        assertEquals(1, txRepo.saved.size)
        assertEquals(1, results.sum())
        assertEquals(LocalDate.of(2026, 11, 1), txRepo.saved.single().date)
    }

    @Test
    fun `second execution after generation is dedupe-safe`() = runTest {
        val rule = RecurringRule(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(10_00),
            accountId = 1L,
            categoryId = 1L,
            startDate = LocalDate.of(2026, 11, 1),
            frequency = RecurrenceFrequency.MONTHLY,
            lastGeneratedDate = null,
            isActive = true,
        )
        val ruleRepo = FakeRecurringRuleRepository(listOf(rule))
        val txRepo = FakeTransactionRepository()
        val useCase = GenerateDueRecurringTransactionsUseCase(ruleRepo, txRepo)

        val first = useCase.execute(LocalDate.of(2026, 11, 30))
        val second = useCase.execute(LocalDate.of(2026, 11, 30))

        assertEquals(1, first)
        assertEquals(0, second)
        assertEquals(1, txRepo.saved.size)
    }

    private class FakeRecurringRuleRepository(initial: List<RecurringRule>) : RecurringRuleRepository {
        private val state = MutableStateFlow(initial)
        override fun observeRecurringRules(): Flow<List<RecurringRule>> = state
        override fun observeActiveRecurringRules(): Flow<List<RecurringRule>> =
            state.map { rules -> rules.filter { it.isActive } }
        override suspend fun upsert(rule: RecurringRule): Long {
            val id = if (rule.id == 0L) (state.value.maxOfOrNull { it.id } ?: 0L) + 1 else rule.id
            val saved = rule.copy(id = id)
            state.value = state.value.filterNot { it.id == id } + saved
            return id
        }
        override suspend fun delete(rule: RecurringRule) {
            state.value = state.value.filterNot { it.id == rule.id }
        }
    }

    private class FakeTransactionRepository : TransactionRepository {
        val saved = mutableListOf<Transaction>()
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
            val id = if (transaction.id == 0L) (saved.maxOfOrNull { it.id } ?: 0L) + 1 else transaction.id
            val tx = transaction.copy(id = id)
            saved.removeAll { it.id == id }
            saved.add(tx)
            state.value = saved.toList()
            return id
        }
        override suspend fun delete(transaction: Transaction) {
            saved.removeAll { it.id == transaction.id }
            state.value = saved.toList()
        }
    }
}
