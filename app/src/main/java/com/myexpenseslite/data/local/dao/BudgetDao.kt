package com.myexpenseslite.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.myexpenseslite.data.local.entity.BudgetEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY id ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId ORDER BY id ASC")
    fun observeBudgetsForCategory(categoryId: Long): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE categoryId IN (:categoryIds) ORDER BY id ASC")
    fun observeBudgetsByCategoryIds(categoryIds: List<Long>): Flow<List<BudgetEntity>>

    @Query(
        """
        SELECT * FROM budgets
        WHERE categoryId IN (:categoryIds)
          AND startDate <= :date
          AND (endDate IS NULL OR endDate >= :date)
        ORDER BY id ASC
        """
    )
    fun observeActiveBudgetsByCategoryIds(
        categoryIds: List<Long>,
        date: LocalDate,
    ): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Delete
    suspend fun delete(budget: BudgetEntity)
}
