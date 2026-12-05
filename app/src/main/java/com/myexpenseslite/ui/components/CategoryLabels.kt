package com.myexpenseslite.ui.components

import com.myexpenseslite.domain.model.Category

/**
 * Maps every category id to its full path ("Food > Restaurant") using parentId links.
 * Orphans and cyclic links fall back to the category's own name.
 */
fun categoryLabels(categories: List<Category>): Map<Long, String> {
    val byId = categories.associateBy { it.id }
    val cache = mutableMapOf<Long, String>()

    fun path(category: Category, visiting: Set<Long>): String {
        cache[category.id]?.let { return it }
        val parent = category.parentId?.let { byId[it] }
        val resolved = if (parent == null || parent.id in visiting) {
            category.name
        } else {
            path(parent, visiting + category.id) + " > " + category.name
        }
        cache[category.id] = resolved
        return resolved
    }

    return categories.associate { it.id to path(it, emptySet()) }
}
