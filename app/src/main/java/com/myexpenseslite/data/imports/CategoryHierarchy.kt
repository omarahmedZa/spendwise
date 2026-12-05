package com.myexpenseslite.data.imports

import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.CategoryPath
import com.myexpenseslite.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

/**
 * Resolves a "Parent > Child" path into real category rows, creating missing parents and
 * reusing existing ones. One instance is intended per import or repair pass.
 */
class CategoryHierarchy(
    private val categoryRepository: CategoryRepository,
) {
    private val byKey = mutableMapOf<Pair<Long?, String>, Category>()
    private var loaded = false

    suspend fun ensure(raw: String): Long? = ensureSegments(CategoryPath.parse(raw).segments)

    suspend fun ensureSegments(segments: List<String>): Long? {
        if (segments.isEmpty()) return null
        ensureLoaded()

        var parentId: Long? = null
        var current: Category? = null
        for (segment in segments) {
            val key = parentId to segment.lowercase()
            val existing = byKey[key]
            if (existing != null) {
                current = existing
                parentId = existing.id
            } else {
                val created = Category(
                    name = segment,
                    parentId = parentId,
                    icon = Category.defaultIconFor(segment),
                )
                val id = categoryRepository.upsert(created)
                val stored = created.copy(id = id)
                byKey[key] = stored
                current = stored
                parentId = id
            }
        }
        return current?.id
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        categoryRepository.observeCategories().first().forEach { category ->
            byKey[category.parentId to category.name.trim().lowercase()] = category
        }
        loaded = true
    }
}
