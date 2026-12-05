package com.myexpenseslite.ui.components

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EmojiCatalogTest {

    @Test
    fun `parses emoji name and group`() {
        val entries = EmojiCatalog.parseTsv(
            "🍔\thamburger\tFood & Drink\n🚌\tbus\tTravel & Places\n",
        )
        assertEquals(2, entries.size)
        assertEquals(EmojiEntry("🍔", "hamburger", "Food & Drink"), entries[0])
    }

    @Test
    fun `filter matches names groups and the emoji itself`() {
        val entries = listOf(
            EmojiEntry("🍔", "hamburger", "Food & Drink"),
            EmojiEntry("🚌", "bus", "Travel & Places"),
        )
        assertEquals(listOf(entries[0]), EmojiCatalog.filter(entries, "burger", null))
        assertEquals(listOf(entries[1]), EmojiCatalog.filter(entries, "travel", null))
        assertEquals(listOf(entries[0]), EmojiCatalog.filter(entries, "🍔", null))
        assertEquals(listOf(entries[1]), EmojiCatalog.filter(entries, "", "Travel & Places"))
    }

    @Test
    fun `asset has more than 1200 emoji and a burger`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val entries = EmojiCatalog.load(context)
        assertTrue("expected 1200+ emoji, got ${entries.size}", entries.size >= 1200)
        assertTrue(entries.any { it.emoji == "🍔" })
    }
}
