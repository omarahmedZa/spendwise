package com.myexpenseslite.presentation.settings

import androidx.lifecycle.ViewModel
import com.myexpenseslite.data.preferences.ThemePreferencesRepository
import com.myexpenseslite.ui.theme.ThemeMode
import com.myexpenseslite.ui.theme.ThemePalette
import com.myexpenseslite.ui.theme.ThemeSettings
import com.myexpenseslite.ui.theme.ThemeStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themePreferencesRepository: ThemePreferencesRepository,
) : ViewModel() {

    val settings: StateFlow<ThemeSettings> = themePreferencesRepository.settings

    fun setStyle(style: ThemeStyle) = themePreferencesRepository.setStyle(style)
    fun setPalette(palette: ThemePalette) = themePreferencesRepository.setPalette(palette)
    fun setMode(mode: ThemeMode) = themePreferencesRepository.setMode(mode)
    fun setReduceEffects(reduce: Boolean) = themePreferencesRepository.setReduceEffects(reduce)
    fun setHighContrast(enabled: Boolean) = themePreferencesRepository.setHighContrast(enabled)
    fun setGlassClear(clear: Boolean) = themePreferencesRepository.setGlassClear(clear)
    fun persistedSettings(): ThemeSettings = themePreferencesRepository.savedSettings()
    fun runningSettings(): ThemeSettings = themePreferencesRepository.settings.value
    fun savePending(settings: ThemeSettings) = themePreferencesRepository.savePending(settings)
    fun applyNow(settings: ThemeSettings) = themePreferencesRepository.applyNow(settings)
    fun markChosen() = themePreferencesRepository.markChosen()
}
