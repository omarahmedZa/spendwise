package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.SavingsGoalDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.SavingsGoal
import com.myexpenseslite.domain.repository.SavingsGoalRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class SavingsGoalRepositoryImpl @Inject constructor(
    private val dao: SavingsGoalDao,
) : SavingsGoalRepository {

    override fun observeGoals(): Flow<List<SavingsGoal>> =
        dao.observeGoals().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsert(goal: SavingsGoal): Long = dao.insert(goal.toEntity())

    override suspend fun delete(goal: SavingsGoal) {
        dao.delete(goal.toEntity())
    }
}
