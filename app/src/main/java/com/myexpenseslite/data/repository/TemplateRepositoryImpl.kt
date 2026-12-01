package com.myexpenseslite.data.repository

import com.myexpenseslite.data.local.dao.TemplateDao
import com.myexpenseslite.data.local.mapper.toDomain
import com.myexpenseslite.data.local.mapper.toEntity
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.repository.TemplateRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TemplateRepositoryImpl @Inject constructor(
    private val templateDao: TemplateDao,
) : TemplateRepository {

    override fun observeTemplates(): Flow<List<Template>> =
        templateDao.observeTemplates().map { entities -> entities.map { it.toDomain() } }

    override fun observeActivePeriodicTemplates(): Flow<List<Template>> =
        templateDao.observeActivePeriodicTemplates().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsert(template: Template): Long =
        templateDao.insert(template.toEntity())

    override suspend fun delete(template: Template) {
        templateDao.delete(template.toEntity())
    }
}
