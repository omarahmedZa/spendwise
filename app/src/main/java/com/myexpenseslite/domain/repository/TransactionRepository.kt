package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Transaction
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeById(id: Long): Flow<Transaction?>
    fun observeTransactions(): Flow<List<Transaction>>
    fun observeTransactionsByCategoryIdsAndDateRange(
        categoryIds: Set<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<Transaction>>
    fun observeTransactionsForCategoriesInPeriod(
        categoryIds: Set<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<Transaction>>
    suspend fun upsert(transaction: Transaction): Long
    suspend fun recordRecurringOccurrence(
        transaction: Transaction,
        recurringRuleId: Long,
        scheduledDate: LocalDate,
    ): Boolean
    suspend fun delete(transaction: Transaction)
}
