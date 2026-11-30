package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.RecurringRuleDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RecurringRuleRepositoryImpl @Inject constructor(
    private val recurringRuleDao: RecurringRuleDao,
) : RecurringRuleRepository {

    override fun observeRecurringRules(): Flow<List<RecurringRule>> =
        recurringRuleDao.observeRecurringRules().map { entities -> entities.map { it.toDomain() } }

    override fun observeActiveRecurringRules(): Flow<List<RecurringRule>> =
        recurringRuleDao.observeActiveRecurringRules().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsert(rule: RecurringRule): Long =
        recurringRuleDao.insert(rule.toEntity())

    override suspend fun delete(rule: RecurringRule) {
        recurringRuleDao.delete(rule.toEntity())
    }
}
