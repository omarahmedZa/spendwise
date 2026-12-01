package com.myexpenseslite.domain.model

data class Category(
    val id: Long = 0L,
    val name: String,
    val parentId: Long? = null,
    val isArchived: Boolean = false,
    val icon: String? = null,
) {
    fun displayName(): String = icon?.let { "$it $name" } ?: name

    companion object {
        private val DEFAULT_ICONS_BY_NAME: Map<String, String> = mapOf(
            "food" to "🍔",
            "groceries" to "🛒",
            "transport" to "🚗",
            "transportation" to "🚗",
            "housing" to "🏠",
            "rent" to "🏠",
            "utilities" to "💡",
            "health" to "🏥",
            "entertainment" to "🎬",
            "shopping" to "🛍️",
            "education" to "📚",
            "income" to "💰",
            "salary" to "💼",
            "bills" to "🧾",
            "travel" to "✈️",
            "coffee" to "☕",
            "dining" to "🍽️",
            "pets" to "🐶",
            "gifts" to "🎁",
            "savings" to "💰",
        )

        fun defaultIconFor(name: String): String? = DEFAULT_ICONS_BY_NAME[name.trim().lowercase()]
    }
}
