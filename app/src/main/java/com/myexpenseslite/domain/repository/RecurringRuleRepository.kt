package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.RecurringRule
import kotlinx.coroutines.flow.Flow

interface RecurringRuleRepository {
    fun observeRecurringRules(): Flow<List<RecurringRule>>
    fun observeActiveRecurringRules(): Flow<List<RecurringRule>>
    suspend fun upsert(rule: RecurringRule): Long
    suspend fun delete(rule: RecurringRule)
}
