package com.myexpenseslite.domain.repository

import com.myexpenseslite.domain.model.Template
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {
    fun observeTemplates(): Flow<List<Template>>
    fun observeActivePeriodicTemplates(): Flow<List<Template>>
    suspend fun upsert(template: Template): Long
    suspend fun delete(template: Template)
}
