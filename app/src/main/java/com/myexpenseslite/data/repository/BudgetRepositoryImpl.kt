package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.BudgetDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.repository.BudgetRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
) : BudgetRepository {

    override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> =
        budgetDao.observeBudgetsForCategory(categoryId).map { entities -> entities.map { it.toDomain() } }

    fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeBudgets().map { entities -> entities.map { it.toDomain() } }

    suspend fun upsert(budget: Budget): Long =
        budgetDao.insert(budget.toEntity())

    suspend fun delete(budget: Budget) {
        budgetDao.delete(budget.toEntity())
    }
}
