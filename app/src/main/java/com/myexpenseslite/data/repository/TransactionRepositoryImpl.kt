package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
) : TransactionRepository {

    override fun observeById(id: Long): Flow<Transaction?> =
        transactionDao.observeById(id).map { it?.toDomain() }

    override fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeTransactions().map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsByCategoryIdsAndDateRange(
        categoryIds: Set<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<Transaction>> =
        transactionDao.observeTransactionsByCategoryIdsAndDateRange(
            categoryIds = categoryIds.toList(),
            start = start,
            end = end,
        ).map { entities -> entities.map { it.toDomain() } }

    override fun observeTransactionsForCategoriesInPeriod(
        categoryIds: Set<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<Transaction>> =
        observeTransactionsByCategoryIdsAndDateRange(categoryIds, start, end)

    override suspend fun upsert(transaction: Transaction): Long =
        transactionDao.insert(transaction.toEntity())

    override suspend fun recordRecurringOccurrence(
        transaction: Transaction,
        recurringRuleId: Long,
        scheduledDate: LocalDate,
    ): Boolean = transactionDao.recordGeneratedOccurrence(
        transaction = transaction.toEntity(),
        ruleId = recurringRuleId,
        scheduledDate = scheduledDate,
    )

    override suspend fun delete(transaction: Transaction) {
        transactionDao.delete(transaction.toEntity())
    }
}
