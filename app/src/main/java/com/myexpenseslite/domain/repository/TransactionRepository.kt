package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Transaction
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactionsByCategoryIdsAndDateRange(
        categoryIds: Set<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<Transaction>>
}
