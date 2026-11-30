package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>>
}
