package com.myexpenseslite.presentation.recurring

import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.usecase.GenerateDueRecurringTransactionsUseCase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecurringGenerationViewModelTest {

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
    fun `generateDue is best effort and does not crash on failure`() = runTest(dispatcher) {
        val failingRuleRepo = object : RecurringRuleRepository {
            override fun observeRecurringRules(): Flow<List<RecurringRule>> = flow { throw RuntimeException("boom") }
            override fun observeActiveRecurringRules(): Flow<List<RecurringRule>> = flow { throw RuntimeException("boom") }
            override suspend fun upsert(rule: RecurringRule): Long = error("unused")
            override suspend fun delete(rule: RecurringRule) = error("unused")
        }
        val txRepo = object : TransactionRepository {
            override fun observeById(id: Long) = error("unused")
            override fun observeTransactions() = error("unused")
            override fun observeTransactionsByCategoryIdsAndDateRange(categoryIds: Set<Long>, start: LocalDate, end: LocalDate) = error("unused")
            override fun observeTransactionsForCategoriesInPeriod(categoryIds: Set<Long>, start: LocalDate, end: LocalDate) = error("unused")
            override suspend fun upsert(transaction: com.myexpenseslite.domain.model.Transaction): Long = error("unused")
            override suspend fun recordRecurringOccurrence(
                transaction: com.myexpenseslite.domain.model.Transaction,
                recurringRuleId: Long,
                scheduledDate: LocalDate,
            ): Boolean = error("unused")
            override suspend fun delete(transaction: com.myexpenseslite.domain.model.Transaction) = error("unused")
        }
        val useCase = GenerateDueRecurringTransactionsUseCase(failingRuleRepo, txRepo)
        val vm = RecurringGenerationViewModel(useCase)

        vm.generateDue(LocalDate.of(2026, 11, 30))
        advanceUntilIdle()
        // No uncaught exception = pass; generation is best-effort.
    }
}
