package com.myexpenseslite.data.maintenance

import androidx.annotation.VisibleForTesting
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
            val knownKey = CategorySymbols.find(current)?.key
            val legacyKey = current
                ?.replace("\uFE0F", "")
                ?.trim()
                ?.let { legacyEmoji[it] }
            val key = when {
                current == null -> defaultKey ?: "Label"
                knownKey == "Label" && defaultKey != null -> defaultKey
                knownKey != null -> knownKey
                legacyKey != null -> legacyKey
                defaultKey != null -> defaultKey
                else -> "Label"
            }
            if (current != key) {
                categoryRepository.upsert(category.copy(icon = key))
            }
        }
        preferences.categorySymbolVersion = VERSION
    }

    internal companion object {
        const val VERSION = 4

        @VisibleForTesting
        internal val legacyEmoji: Map<String, String> = mapOf(
            // Food and drink
            "🍔" to "Restaurant",
            "🍽" to "Restaurant",
            "🍕" to "LocalPizza",
            "🍣" to "SetMeal",
            "🍜" to "RamenDining",
            "🥗" to "LunchDining",
            "🍰" to "Cake",
            "🍪" to "Cookie",
            "🍩" to "DonutLarge",
            "☕" to "LocalCafe",
            "🍺" to "SportsBar",
            "🍷" to "WineBar",
            "🥤" to "LocalDrink",
            "🍳" to "EggAlt",
            "🥩" to "KebabDining",
            "🍞" to "BakeryDining",
            "🥐" to "BakeryDining",
            // Shopping
            "🛒" to "ShoppingCart",
            "🛍" to "ShoppingBag",
            "🏪" to "Store",
            // Transport
            "🚗" to "DirectionsCar",
            "🚕" to "LocalTaxi",
            "🚌" to "DirectionsBus",
            "🚇" to "Train",
            "🚆" to "Train",
            "🚊" to "Tram",
            "🚲" to "DirectionsBike",
            "🛵" to "TwoWheeler",
            "🏍" to "TwoWheeler",
            "✈" to "Flight",
            "⛽" to "LocalGasStation",
            "🚢" to "DirectionsBoat",
            "🚓" to "LocalPolice",
            "🚑" to "MedicalServices",
            // Home
            "🏠" to "Home",
            "🏡" to "Home",
            "🏘" to "Home",
            "🛋" to "Chair",
            "🛏" to "Bed",
            "🚿" to "Shower",
            "🧺" to "LocalLaundryService",
            "🔧" to "Build",
            "🔨" to "Handyman",
            "💡" to "Lightbulb",
            "🪴" to "Yard",
            "🧹" to "CleaningServices",
            "🛠" to "Construction",
            // Finance
            "💰" to "Savings",
            "🧾" to "ReceiptLong",
            "📈" to "TrendingUp",
            "📉" to "TrendingDown",
            "🏦" to "AccountBalance",
            "💳" to "CreditCard",
            "💵" to "AttachMoney",
            "🪙" to "Paid",
            "📊" to "BarChart",
            "🏧" to "LocalAtm",
            "💸" to "RequestQuote",
            // Health
            "🏥" to "LocalHospital",
            "💊" to "Medication",
            "🏋" to "FitnessCenter",
            "💉" to "Vaccines",
            "🧘" to "SelfImprovement",
            "🏃" to "DirectionsRun",
            "🩺" to "MonitorHeart",
            "🧴" to "Sanitizer",
            // Leisure
            "🎬" to "Movie",
            "🎮" to "SportsEsports",
            "📚" to "MenuBook",
            "🎁" to "CardGiftcard",
            "🐶" to "Pets",
            "🐱" to "Pets",
            "🎵" to "MusicNote",
            "🎤" to "Mic",
            "🎧" to "Headphones",
            "📷" to "PhotoCamera",
            "🎨" to "Palette",
            "🎉" to "Celebration",
            "⚽" to "SportsSoccer",
            "🎾" to "SportsTennis",
            "🏀" to "SportsBasketball",
            "🎯" to "TrackChanges",
            // Work and devices
            "💼" to "Work",
            "📱" to "Smartphone",
            "🌐" to "Language",
            "📦" to "Inventory2",
            "💻" to "LaptopMac",
            "⌨" to "Keyboard",
            "🖨" to "Print",
            "🎓" to "School",
            "🔬" to "Science",
            // Travel
            "🗺" to "Map",
            "🏨" to "Hotel",
            "🧳" to "Luggage",
            "🏖" to "BeachAccess",
            // Nature and weather
            "💧" to "WaterDrop",
            "⚡" to "Bolt",
            "🌳" to "Forest",
            "🌷" to "LocalFlorist",
            "🌞" to "WbSunny",
            "🌙" to "DarkMode",
            "❄" to "AcUnit",
            "🔥" to "LocalFireDepartment",
            "♻" to "Recycling",
            // Communication
            "✉" to "Email",
            "💬" to "Chat",
            "📞" to "Call",
            "🔔" to "Notifications",
            // Symbols
            "⭐" to "Star",
            "❤" to "Favorite",
            "✅" to "CheckCircle",
            "❌" to "Cancel",
            "⚙" to "Settings",
            "🔒" to "Lock",
            "🔍" to "Search",
            "ℹ" to "Info",
            "⚠" to "Warning",
            "📅" to "DateRange",
        )
    }
}
