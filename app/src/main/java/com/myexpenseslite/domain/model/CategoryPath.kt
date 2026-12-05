package com.myexpenseslite.domain.model

/**
 * A category path such as "Food > Restaurant". Imported CSV categories use this shape;
 * each segment becomes a real Category row so parents and children are editable.
 */
data class CategoryPath(val segments: List<String>) {
    companion object {
        fun parse(raw: String): CategoryPath = CategoryPath(
            raw.split('>')
                .map { it.trim().replace(Regex("\\s+"), " ") }
                .filter { it.isNotEmpty() },
        )
    }
}
