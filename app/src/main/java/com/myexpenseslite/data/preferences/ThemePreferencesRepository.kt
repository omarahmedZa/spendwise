package com.myexpenseslite.data.preferences

import android.content.Context
import com.myexpenseslite.ui.theme.ThemeMode
import com.myexpenseslite.ui.theme.ThemePalette
import com.myexpenseslite.ui.theme.ThemeSettings
import com.myexpenseslite.ui.theme.ThemeStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class ThemePreferencesRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<ThemeSettings> = _settings.asStateFlow()

    fun setStyle(style: ThemeStyle) {
        _settings.update { it.copy(style = style) }
        persist()
    }

    fun setPalette(palette: ThemePalette) {
        _settings.update { it.copy(palette = palette) }
        persist()
    }

    fun setMode(mode: ThemeMode) {
        _settings.update { it.copy(mode = mode) }
        persist()
    }

    fun markChosen() {
        _settings.update { it.copy(chosen = true) }
        persist()
    }

    fun setReduceEffects(reduce: Boolean) {
        _settings.update { it.copy(reduceEffects = reduce) }
        persist()
    }

    fun setHighContrast(enabled: Boolean) {
        _settings.update { it.copy(highContrast = enabled) }
        persist()
    }

    fun setGlassClear(clear: Boolean) {
        _settings.update { it.copy(glassClear = clear) }
        persist()
    }

    /** The persisted theme, including a pending save that has not been applied yet. */
    fun savedSettings(): ThemeSettings = load()

    /** Reload from disk after a soft restart, in the same process. */
    fun reload() {
        _settings.value = load()
    }

    /** Persist a draft without changing the running theme. It applies on the next launch. */
    fun savePending(settings: ThemeSettings) {
        persist(settings)
    }

    /** Apply immediately, for first-run setup where there is no running theme to preserve. */
    fun applyNow(settings: ThemeSettings) {
        _settings.value = settings
        persist(settings)
    }

    private fun persist() {
        persist(_settings.value)
    }

    private fun persist(value: ThemeSettings) {
        prefs.edit()
            .putString(KEY_STYLE, value.style.name)
            .putString(KEY_PALETTE, value.palette.name)
            .putString(KEY_MODE, value.mode.name)
            .putBoolean(KEY_CHOSEN, value.chosen)
            .putBoolean(KEY_REDUCE_EFFECTS, value.reduceEffects)
            .putBoolean(KEY_HIGH_CONTRAST, value.highContrast)
            .putBoolean(KEY_GLASS_CLEAR, value.glassClear)
            .apply()
    }

    private fun load(): ThemeSettings = ThemeSettings(
        style = prefs.getString(KEY_STYLE, null)
            ?.let { runCatching { ThemeStyle.valueOf(it) }.getOrNull() }
            ?: ThemeStyle.MATERIAL,
        palette = prefs.getString(KEY_PALETTE, null)
            ?.let { runCatching { ThemePalette.valueOf(it) }.getOrNull() }
            ?: ThemePalette.TEAL,
        mode = prefs.getString(KEY_MODE, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        chosen = prefs.getBoolean(KEY_CHOSEN, false),
        reduceEffects = prefs.getBoolean(KEY_REDUCE_EFFECTS, false),
        highContrast = prefs.getBoolean(KEY_HIGH_CONTRAST, false),
        glassClear = prefs.getBoolean(KEY_GLASS_CLEAR, false),
    )

    private companion object {
        const val PREFS_NAME = "spendwise_theme"
        const val KEY_STYLE = "style"
        const val KEY_PALETTE = "palette"
        const val KEY_MODE = "mode"
        const val KEY_CHOSEN = "chosen"
        const val KEY_REDUCE_EFFECTS = "reduce_effects"
        const val KEY_HIGH_CONTRAST = "high_contrast"
        const val KEY_GLASS_CLEAR = "glass_clear"
    }
}
