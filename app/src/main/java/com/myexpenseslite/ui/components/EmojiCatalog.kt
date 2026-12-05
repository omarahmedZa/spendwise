package com.myexpenseslite.ui.components

import android.content.Context

data class EmojiEntry(
    val emoji: String,
    val name: String,
    val group: String,
)

/**
 * Bundled Unicode emoji catalogue. The TSV is generated from Unicode's emoji-test.txt by
 * tools/generate_emoji_catalog.py; no network access is needed at runtime.
 */
object EmojiCatalog {
    @Volatile
    private var cache: List<EmojiEntry>? = null

    fun load(context: Context): List<EmojiEntry> {
        cache?.let { return it }
        val parsed = context.assets.open("emoji.tsv").bufferedReader(Charsets.UTF_8).use {
            parseTsv(it.readText())
        }
        cache = parsed
        return parsed
    }

    fun parseTsv(text: String): List<EmojiEntry> = text.lineSequence()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 3) return@mapNotNull null
            EmojiEntry(
                emoji = parts[0].trim(),
                name = parts[1].trim(),
                group = parts[2].trim(),
            )
        }
        .filter { it.emoji.isNotEmpty() && it.name.isNotEmpty() }
        .toList()

    fun filter(entries: List<EmojiEntry>, query: String, group: String?): List<EmojiEntry> {
        val normalized = query.trim().lowercase()
        return entries.filter { entry ->
            (group == null || entry.group == group) &&
                (
                    normalized.isEmpty() ||
                        entry.name.lowercase().contains(normalized) ||
                        entry.group.lowercase().contains(normalized) ||
                        entry.emoji == query.trim() ||
                        entry.emoji.contains(normalized)
                    )
        }
    }
}
