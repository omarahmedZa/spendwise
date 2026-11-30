package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgets(): Flow<List<Budget>>
    fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>>
    suspend fun upsert(budget: Budget): Long
    suspend fun delete(budget: Budget)
}
