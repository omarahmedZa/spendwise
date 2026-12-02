package com.myexpenseslite.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.myexpenseslite.data.local.entity.TransactionEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE id = :id")
    fun observeById(id: Long): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions ORDER BY date DESC, time DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE categoryId IN (:categoryIds)
          AND date >= :start
          AND date <= :end
        ORDER BY date ASC, time ASC, id ASC
        """
    )
    fun transactionsForCategoriesInRange(
        categoryIds: List<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE categoryId IN (:categoryIds)
          AND date >= :start
          AND date <= :end
        ORDER BY date ASC, time ASC, id ASC
        """
    )
    fun observeTransactionsByCategoryIdsAndDateRange(
        categoryIds: List<Long>,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(transaction: TransactionEntity): Long

    @Query("UPDATE templates SET lastGeneratedDate = :date WHERE id = :templateId")
    suspend fun updateTemplateLastGenerated(templateId: Long, date: LocalDate)

    @Transaction
    suspend fun recordGeneratedOccurrence(
        transaction: TransactionEntity,
        templateId: Long,
        scheduledDate: LocalDate,
    ): Boolean {
        val rowId = insertIgnore(transaction)
        updateTemplateLastGenerated(templateId, scheduledDate)
        return rowId != -1L
    }

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)
}
