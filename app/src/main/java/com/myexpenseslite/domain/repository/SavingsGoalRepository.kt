package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow

interface SavingsGoalRepository {
    fun observeGoals(): Flow<List<SavingsGoal>>
    suspend fun upsert(goal: SavingsGoal): Long
    suspend fun delete(goal: SavingsGoal)
}
