package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.entity.TransactionEntity
import com.myexpenseslite.domain.model.TransactionType
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionRepositoryImplTest {

    private val dao = mockk<TransactionDao>()
    private val repo = TransactionRepositoryImpl(dao)

    @Test
    fun `repository maps transfer entity to domain transfer`() = runTest {
        val entity = transferEntity(
            id = 1L,
            amountMinor = 50_00L,
            date = LocalDate.of(2026, 11, 30),
            accountId = 1L,
            transferToAccountId = 2L,
        )
        every { dao.observeById(1L) } returns flowOf(entity)

        val tx = repo.observeById(1L).first()

        assertEquals(TransactionType.TRANSFER, tx!!.type)
        assertEquals(2L, tx.transferToAccountId)
    }

    private fun transferEntity(
        id: Long,
        amountMinor: Long,
        date: LocalDate,
        accountId: Long,
        transferToAccountId: Long,
    ) = TransactionEntity(
        id = id,
        type = TransactionType.TRANSFER,
        amountMinor = amountMinor,
        date = date,
        accountId = accountId,
        categoryId = null,
        transferToAccountId = transferToAccountId,
        note = null,
    )
}
