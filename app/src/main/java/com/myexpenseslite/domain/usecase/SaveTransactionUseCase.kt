package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.repository.TransactionRepository
import javax.inject.Inject

class SaveTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(transaction: Transaction): Long =
        transactionRepository.upsert(transaction)
}
