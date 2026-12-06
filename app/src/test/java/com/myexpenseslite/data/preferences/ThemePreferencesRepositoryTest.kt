package com.myexpenseslite.data.preferences

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.ui.theme.ThemeMode
import com.myexpenseslite.ui.theme.ThemePalette
import com.myexpenseslite.ui.theme.ThemeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ThemePreferencesRepositoryTest {

    @Test
    fun `theme settings persist across repository instances`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("spendwise_theme", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val first = ThemePreferencesRepository(context)
        first.setStyle(ThemeStyle.LIQUID_GLASS)
        first.setPalette(ThemePalette.VIOLET)
        first.setMode(ThemeMode.LIGHT)
        first.setReduceEffects(true)
        first.setHighContrast(true)
        first.markChosen()

        val second = ThemePreferencesRepository(context)
        val settings = second.settings.value

        assertEquals(ThemeStyle.LIQUID_GLASS, settings.style)
        assertEquals(ThemePalette.VIOLET, settings.palette)
        assertEquals(ThemeMode.LIGHT, settings.mode)
        assertTrue(settings.reduceEffects)
        assertTrue(settings.highContrast)
        assertTrue(settings.chosen)
    }

    @Test
    fun `savePending persists without changing the running theme`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("spendwise_theme", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val repository = ThemePreferencesRepository(context)
        val running = repository.settings.value
        val pending = running.copy(palette = ThemePalette.OCEAN, chosen = true)

        repository.savePending(pending)

        assertEquals(running.palette, repository.settings.value.palette)
        assertEquals(ThemePalette.OCEAN, repository.savedSettings().palette)
    }

    @Test
    fun `theme setup is not chosen by default`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("spendwise_theme", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        assertFalse(ThemePreferencesRepository(context).settings.value.chosen)
    }
}
