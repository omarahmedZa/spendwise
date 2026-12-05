package com.myexpenseslite.data.maintenance

import com.myexpenseslite.data.imports.CategoryHierarchy
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.CategoryPath
import com.myexpenseslite.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/**
 * One-time repair for categories imported before 0.8, when "Food > Restaurant" became a single
 * flat category. The flat row is renamed in place where possible, so every transaction, budget
 * and template keeps its category id. If the real leaf already exists, references are moved to
 * it and the flat duplicate is removed.
 */
@Singleton
class CategoryHierarchyRepair @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val preferences: UserPreferencesRepository,
) {
    suspend fun repairIfNeeded(): Boolean {
        if (preferences.categoryRepairVersion >= VERSION) return false
        return repair(force = false)
    }

    suspend fun repair(force: Boolean = false): Boolean {
        if (!force && preferences.categoryRepairVersion >= VERSION) return false

        val flat = categoryRepository.observeCategories().first()
            .filter { it.parentId == null && it.name.contains('>') }
        if (flat.isEmpty()) {
            preferences.categoryRepairVersion = VERSION
            return false
        }

        flat.forEach { flatCategory ->
            val path = CategoryPath.parse(flatCategory.name)
            if (path.segments.size < 2) return@forEach

            val hierarchy = CategoryHierarchy(categoryRepository)
            val parentId = hierarchy.ensureSegments(path.segments.dropLast(1))
            val leafName = path.segments.last()
            val existing = categoryRepository.observeCategories().first().firstOrNull {
                it.id != flatCategory.id &&
                    it.parentId == parentId &&
                    it.name.equals(leafName, ignoreCase = true)
            }
            if (existing == null) {
                categoryRepository.upsert(
                    flatCategory.copy(
                        name = leafName,
                        parentId = parentId,
                        icon = flatCategory.icon ?: Category.defaultIconFor(leafName),
                    ),
                )
            } else {
                categoryRepository.reassignReferences(flatCategory.id, existing.id)
                categoryRepository.delete(flatCategory)
            }
        }
        preferences.categoryRepairVersion = VERSION
        return true
    }

    private companion object {
        const val VERSION = 1
    }
}
