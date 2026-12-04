package com.myexpenseslite.ui.theme

import androidx.compose.ui.graphics.Color

enum class ThemeStyle(val label: String) {
    MATERIAL("Material"),
    LIQUID_GLASS("Liquid Glass"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("White"),
    DARK("Dark"),
}

enum class ThemePalette(
    val label: String,
    val lightPrimary: Color,
    val lightContainer: Color,
    val darkPrimary: Color,
    val darkContainer: Color,
    val accent: Color,
) {
    TEAL(
        label = "Teal",
        lightPrimary = Color(0xFF0B6B5A),
        lightContainer = Color(0xFFA0F2DD),
        darkPrimary = Color(0xFF84D6C1),
        darkContainer = Color(0xFF005143),
        accent = Color(0xFFF6BE48),
    ),
    OCEAN(
        label = "Ocean",
        lightPrimary = Color(0xFF00639B),
        lightContainer = Color(0xFFCDE5FF),
        darkPrimary = Color(0xFF96CCFF),
        darkContainer = Color(0xFF004A77),
        accent = Color(0xFFFFD166),
    ),
    INDIGO(
        label = "Indigo",
        lightPrimary = Color(0xFF3F51B5),
        lightContainer = Color(0xFFDDE1FF),
        darkPrimary = Color(0xFFB9C3FF),
        darkContainer = Color(0xFF23317A),
        accent = Color(0xFFFFD166),
    ),
    VIOLET(
        label = "Violet",
        lightPrimary = Color(0xFF6A3FB5),
        lightContainer = Color(0xFFEADDFF),
        darkPrimary = Color(0xFFD0BCFF),
        darkContainer = Color(0xFF3A1D6E),
        accent = Color(0xFFFFB4AB),
    ),
    AMBER(
        label = "Amber",
        lightPrimary = Color(0xFF8A5A00),
        lightContainer = Color(0xFFFFDEA6),
        darkPrimary = Color(0xFFF6BE48),
        darkContainer = Color(0xFF4A3000),
        accent = Color(0xFF84D6C1),
    ),
    ROSE(
        label = "Rose",
        lightPrimary = Color(0xFF9C1C4A),
        lightContainer = Color(0xFFFFD9E2),
        darkPrimary = Color(0xFFFFB1C8),
        darkContainer = Color(0xFF5E1130),
        accent = Color(0xFFF6BE48),
    ),
}

data class ThemeSettings(
    val style: ThemeStyle = ThemeStyle.MATERIAL,
    val palette: ThemePalette = ThemePalette.TEAL,
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val chosen: Boolean = false,
    val reduceEffects: Boolean = false,
    val highContrast: Boolean = false,
    val glassClear: Boolean = false,
)
