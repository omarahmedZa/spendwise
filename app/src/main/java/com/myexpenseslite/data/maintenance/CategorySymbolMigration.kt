package com.myexpenseslite.data.maintenance

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.ui.components.CategorySymbols
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/**
 * Replaces legacy emoji category icons with Material symbol keys. Every category ends up with a
 * key that resolves through CategorySymbols; unknown names fall back to the Label icon.
 */
@Singleton
class CategorySymbolMigration @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val preferences: UserPreferencesRepository,
) {
    suspend fun migrateIfNeeded() {
        if (preferences.categorySymbolVersion >= VERSION) return
        categoryRepository.observeCategories().first().forEach { category ->
            val current = category.icon
            val defaultKey = Category.defaultIconFor(category.name)
            val key = when {
                (current == null || current == "Label") && defaultKey != null -> defaultKey
                CategorySymbols.contains(current) -> current
                current != null && LEGACY_EMOJI[current] != null -> LEGACY_EMOJI.getValue(current)
                else -> defaultKey ?: "Label"
            }
            if (current != key) {
                categoryRepository.upsert(category.copy(icon = key))
            }
        }
        preferences.categorySymbolVersion = VERSION
    }

    private companion object {
        const val VERSION = 3

        val LEGACY_EMOJI: Map<String, String> = mapOf(
            "🍔" to "Restaurant",
            "🛒" to "ShoppingCart",
            "☕" to "LocalCafe",
            "🍽️" to "Restaurant",
            "🚗" to "DirectionsCar",
            "🚌" to "DirectionsBus",
            "🚇" to "Train",
            "✈️" to "Flight",
            "⛽" to "LocalGasStation",
            "🏠" to "Home",
            "💡" to "Lightbulb",
            "🛠️" to "Construction",
            "🧹" to "CleaningServices",
            "🏥" to "LocalHospital",
            "💊" to "Medication",
            "🏋️" to "FitnessCenter",
            "🎬" to "Movie",
            "🎮" to "SportsEsports",
            "📚" to "MenuBook",
            "🛍️" to "ShoppingBag",
            "🎁" to "CardGiftcard",
            "🐶" to "Pets",
            "💼" to "Work",
            "💰" to "Savings",
            "🧾" to "ReceiptLong",
            "📈" to "TrendingUp",
            "🏦" to "AccountBalance",
            "📱" to "Smartphone",
            "🌐" to "Language",
            "💧" to "WaterDrop",
            "⚡" to "Bolt",
            "📦" to "Inventory2",
        )
    }
}
