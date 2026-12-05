package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.CategoryDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeCategories().map { entities -> entities.map { it.toDomain() } }

    override fun observeCategory(id: Long): Flow<Category?> =
        categoryDao.observeCategory(id).map { it?.toDomain() }

    override fun observeAncestorChain(id: Long): Flow<List<Category>> =
        categoryDao.observeAncestorChain(id).map { entities -> entities.map { it.toDomain() } }

    override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> =
        categoryDao.observeSubtreeCategoryIds(id).map { it.toSet() }

    override suspend fun upsert(category: Category): Long =
        categoryDao.insert(category.toEntity())

    override suspend fun delete(category: Category) {
        categoryDao.delete(category.toEntity())
    }

    override suspend fun reassignReferences(fromId: Long, toId: Long) {
        categoryDao.reassignReferences(fromId, toId)
    }
}
