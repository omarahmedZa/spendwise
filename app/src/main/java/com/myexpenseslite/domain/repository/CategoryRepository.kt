package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeCategory(id: Long): Flow<Category?>
    fun observeAncestorChain(id: Long): Flow<List<Category>>
    fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>>
    suspend fun upsert(category: Category): Long
    suspend fun delete(category: Category)

    /** Re-point references when a duplicate flat category is merged into a real leaf. */
    suspend fun reassignReferences(fromId: Long, toId: Long) {
        // Optional for fakes; the Room implementation overrides it.
    }
}
