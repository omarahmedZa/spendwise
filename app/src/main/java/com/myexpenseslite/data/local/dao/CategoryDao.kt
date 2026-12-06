package com.myexpenseslite.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.myexpenseslite.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun observeCategory(id: Long): Flow<CategoryEntity?>

    @Query(
        """
        WITH RECURSIVE ancestors(id, name, parentId, isArchived, icon, depth) AS (
            SELECT id, name, parentId, isArchived, icon, 0
            FROM categories
            WHERE id = (SELECT parentId FROM categories WHERE id = :id)
            UNION ALL
            SELECT c.id, c.name, c.parentId, c.isArchived, c.icon, a.depth + 1
            FROM categories c
            INNER JOIN ancestors a ON c.id = a.parentId
            WHERE a.depth < 64
        )
        SELECT id, name, parentId, isArchived, icon FROM ancestors ORDER BY depth ASC
        """
    )
    fun observeAncestorChain(id: Long): Flow<List<CategoryEntity>>

    @Query(
        """
        WITH RECURSIVE subtree(id, depth) AS (
            SELECT id, 0 FROM categories WHERE id = :id
            UNION ALL
            SELECT c.id, s.depth + 1 FROM subtree s
            INNER JOIN categories c ON c.parentId = s.id
            WHERE s.depth < 64
        )
        SELECT id FROM subtree
        """
    )
    fun observeSubtreeCategoryIds(id: Long): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("UPDATE transactions SET categoryId = :toId WHERE categoryId = :fromId")
    suspend fun reassignTransactions(fromId: Long, toId: Long)

    @Query("UPDATE budgets SET categoryId = :toId WHERE categoryId = :fromId")
    suspend fun reassignBudgets(fromId: Long, toId: Long)

    @Query("UPDATE budget_period_summaries SET categoryId = :toId WHERE categoryId = :fromId")
    suspend fun reassignBudgetSummaries(fromId: Long, toId: Long)

    @Query("UPDATE templates SET categoryId = :toId WHERE categoryId = :fromId")
    suspend fun reassignTemplates(fromId: Long, toId: Long)

    @Transaction
    suspend fun reassignReferences(fromId: Long, toId: Long) {
        reassignTransactions(fromId, toId)
        reassignBudgets(fromId, toId)
        reassignBudgetSummaries(fromId, toId)
        reassignTemplates(fromId, toId)
    }
}
