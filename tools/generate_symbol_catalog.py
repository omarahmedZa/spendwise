#!/usr/bin/env python3
"""Generate CategorySymbols.kt from the Compose material icon jars.

Usage: python3 tools/generate_symbol_catalog.py <jar> [<jar> ...]

Pass both material-icons-core and material-icons-extended: the extended artifact
only contains the extra icons, so scanning it alone loses Home, ShoppingCart,
Build, Search and the other core favourites.

The generated file stores only names/groups; icons are constructed lazily by
iconFor() as picker tiles become visible.
"""
import re
import sys
import zipfile
from pathlib import Path

if len(sys.argv) < 2:
    sys.exit(__doc__)

out = Path(__file__).resolve().parent.parent / "app/src/main/java/com/myexpenseslite/ui/components/CategorySymbols.kt"

names = set()
for jar_path in sys.argv[1:]:
    with zipfile.ZipFile(Path(jar_path)) as z:
        for entry in z.namelist():
            m = re.fullmatch(r"androidx/compose/material/icons/filled/(.+)Kt\.class", entry)
            if m:
                names.add(m.group(1))
names = sorted(names)

common = {
    "Home", "ShoppingCart", "Build", "Search", "Person", "Settings", "Add", "Edit",
    "Delete", "Star", "Lock", "Notifications", "Favorite", "Check", "Close", "Menu",
    "Info", "Warning", "ArrowBack", "ArrowForward", "MoreVert", "MoreHoriz", "Refresh",
    "Share", "Download", "Upload", "AccountCircle", "Dashboard", "List", "DateRange",
    "Email", "Phone", "Place", "PlayArrow", "ThumbUp", "Visibility", "Restaurant",
    "LocalCafe", "ShoppingBag", "DirectionsCar", "Lightbulb", "LocalHospital", "Movie",
    "MenuBook", "Savings", "Work", "ReceiptLong", "Flight", "Pets", "CardGiftcard",
    "AccountBalance", "Payments", "TrendingUp", "Smartphone", "Language", "WaterDrop",
    "Bolt", "Inventory2", "CleaningServices", "FitnessCenter", "Medication",
    "LocalGasStation", "Train", "DirectionsBus", "SportsEsports", "Category", "Label",
}

# Fixed presentation order; only non-empty groups are emitted.
group_order = [
    "Food & Drink",
    "Shopping",
    "Transport",
    "Home",
    "Finance",
    "Health",
    "Leisure",
    "Work & Devices",
    "People",
    "Travel",
    "Nature & Weather",
    "Communication",
    "Media & Art",
    "Security",
    "Tools",
    "Symbols",
]

# Whole-word token matches. Splitting CamelCase first avoids "bus" matching
# "business" and "car" matching "card" or "cart".
group_tokens = {
    "Food & Drink": {
        "restaurant", "cafe", "coffee", "fastfood", "food", "pizza", "cake", "bakery",
        "bar", "liquor", "wine", "beer", "grocery", "groceries", "icecream", "breakfast",
        "lunch", "dinner", "ramen", "egg", "meal", "kitchen", "tapas", "brunch",
        "takeout", "kebab", "dining", "dessert", "cookie", "donut", "tea", "juice",
        "smoothie", "soup", "rice", "noodles", "sushi", "burger",
    },
    "Shopping": {
        "shopping", "cart", "basket", "bag", "store", "shop", "storefront", "checkout",
        "mall", "redeem", "discount", "coupon", "local", "grocery", "sell", "price",
    },
    "Transport": {
        "car", "bus", "train", "flight", "gas", "bike", "taxi", "subway", "tram",
        "sailing", "pedal", "ev", "station", "airport", "directions", "transport",
        "wheel", "scooter", "motorcycle", "ship", "boat", "traffic", "commute",
        "shipping", "truck", "van", "railway", "transit",
    },
    "Home": {
        "home", "house", "chair", "bed", "clean", "handyman", "lightbulb", "bolt",
        "laundry", "apartment", "yard", "deck", "window", "door", "roof", "garage",
        "sofa", "furniture", "garden", "blender", "microwave", "countertops", "curtains",
        "foundation", "bathtub", "shower", "toilet", "kitchen",
    },
    "Finance": {
        "account", "balance", "savings", "payment", "receipt", "trending", "money",
        "credit", "card", "currency", "request", "quote", "chart", "wallet", "paid",
        "finance", "bank", "cash", "coin", "invoice", "tax", "budget", "atm", "loan",
        "mortgage", "analytics", "pie", "bar", "calculate", "percent", "attach",
    },
    "Health": {
        "hospital", "medication", "fitness", "spa", "healing", "monitor", "heart",
        "medical", "vaccine", "sick", "psychology", "improvement", "health", "blood",
        "dentist", "therapy", "masks", "sanitizer", "elderly", "pregnant", "coronavirus",
    },
    "Leisure": {
        "movie", "sports", "book", "gift", "pets", "music", "theater", "celebration",
        "park", "beach", "pool", "hiking", "camping", "game", "leisure", "sport",
        "toys", "party", "festival", "museum", "palette", "barbecue", "fireplace",
        "fishing", "golf", "tennis", "soccer", "basketball", "baseball", "skateboarding",
    },
    "Work & Devices": {
        "work", "business", "computer", "laptop", "smartphone", "devices", "print",
        "engineering", "construction", "school", "science", "code", "terminal", "phone",
        "camera", "desk", "meeting", "presentation", "assignment", "description",
        "factory", "agriculture", "architecture", "biotech", "memory", "storage",
    },
    "People": {
        "person", "people", "face", "group", "man", "woman", "child", "elderly",
        "accessibility", "sentiment", "mood", "family", "supervisor", "support", "boy",
        "girl", "baby", "pregnant",
    },
    "Travel": {
        "travel", "map", "place", "hotel", "luggage", "tour", "landmark", "explore",
        "compass", "public", "flight", "airport", "beach", "vacation", "resort",
    },
    "Nature & Weather": {
        "forest", "tree", "flower", "grass", "mountain", "landscape", "water", "drop",
        "eco", "recycling", "energy", "solar", "cloud", "sun", "moon", "weather",
        "thunderstorm", "snow", "fire", "volcano", "waves", "park", "pets", "cruelty",
        "pest", "bug", "air", "wind", "rain", "storm",
    },
    "Communication": {
        "email", "mail", "message", "chat", "call", "notification", "forum", "contact",
        "send", "inbox", "rss", "podcast", "wifi", "network", "signal", "voicemail",
        "comment", "question", "answer", "forum", "alternate",
    },
    "Media & Art": {
        "photo", "video", "play", "pause", "skip", "volume", "mic", "headphones",
        "radio", "tv", "album", "art", "brush", "camera", "movie", "music", "theater",
        "concert", "library", "graphic", "design", "color", "format", "text", "draw",
        "animation", "audiotrack", "equalizer", "speaker",
    },
    "Security": {
        "lock", "security", "shield", "verified", "fingerprint", "password", "key",
        "privacy", "policy", "admin", "protect", "encrypted", "safe", "gpp", "badge",
    },
    "Tools": {
        "build", "construction", "wrench", "tools", "settings", "filter", "tune",
        "straighten", "crop", "auto", "fix", "handyman", "hardware", "plumbing",
        "electrical", "carpenter", "cleaning", "format", "text", "draw",
    },
    "Symbols": {
        "star", "favorite", "check", "close", "add", "remove", "info", "warning",
        "error", "help", "search", "menu", "arrow", "keyboard", "sync", "refresh",
        "delete", "edit", "share", "download", "upload", "more", "expand", "collapse",
        "chevron", "toggle", "radio", "checkbox", "circle", "square", "looks",
    },
}


def tokens_for(key: str) -> list[str]:
    spaced = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", key)
    spaced = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", " ", spaced)
    return [t.lower() for t in re.split(r"[\s_]+", spaced) if t]


def group_for(key: str, tokens: list[str]) -> str:
    if key in common:
        return "Common"
    for label in group_order:
        if set(tokens) & group_tokens[label]:
            return label
    return "Other"


def label_for(key: str) -> str:
    k = key.lstrip("_")
    s = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", k)
    s = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", " ", s)
    s = s.replace("_", " ")
    return s.strip()


entries = [(n, label_for(n), group_for(n, tokens_for(n))) for n in names]
present = {group for _, _, group in entries}
ordered_groups = ["Common"] + [g for g in group_order if g in present] + (
    ["Other"] if "Other" in present else []
)

lines = [
    "package com.myexpenseslite.ui.components",
    "",
    "import androidx.compose.material.icons.Icons",
    "import androidx.compose.material.icons.filled.*",
    "import androidx.compose.ui.graphics.vector.ImageVector",
    "",
    "data class CategorySymbol(val key: String, val label: String, val group: String)",
    "",
    "/**",
    " * Material Symbols bundled with material-icons-core and material-icons-extended. Names are",
    " * stored as category icon keys; ImageVectors are built lazily by [iconFor] as tiles become",
    " * visible.",
    " */",
    "object CategorySymbols {",
    "    val all: List<CategorySymbol> = listOf(",
]
for n, label, group in entries:
    lines.append(f'        CategorySymbol("{n}", "{label}", "{group}"),')
lines.append("    )")
lines.append("")
lines.append("    private val byKey = all.associateBy { it.key.lowercase() }")
lines.append("    val groups: List<String> = listOf(")
for group in ordered_groups:
    lines.append(f'        "{group}",')
lines.append("    )")
lines.append("")
lines.append("    fun find(key: String?): CategorySymbol? {")
lines.append("        val needle = key?.trim()?.takeIf { it.isNotEmpty() } ?: return null")
lines.append("        return byKey[needle.lowercase()]")
lines.append("    }")
lines.append("")
lines.append("    fun contains(key: String?): Boolean = find(key) != null")
lines.append("")
lines.append("    fun filter(query: String, group: String?): List<CategorySymbol> {")
lines.append("        val needle = query.trim().lowercase()")
lines.append("        return all.filter { symbol ->")
lines.append("            (group == null || symbol.group == group) &&")
lines.append("                (")
lines.append("                    needle.isEmpty() ||")
lines.append("                        symbol.label.lowercase().contains(needle) ||")
lines.append("                        symbol.group.lowercase().contains(needle) ||")
lines.append("                        symbol.key.lowercase().contains(needle)")
lines.append("                    )")
lines.append("        }")
lines.append("    }")
lines.append("")
lines.append("    fun iconFor(key: String?): ImageVector {")
lines.append("        val canonical = find(key)?.key ?: return Icons.Filled.Category")
lines.append("        return when (canonical.firstOrNull()) {")
for ch in sorted({n[0] for n, _, _ in entries}):
    fn = "iconUnderscore" if ch == "_" else f"icon{ch.upper()}"
    lines.append(f"            '{ch}' -> {fn}(canonical)")
lines.append("            else -> Icons.Filled.Category")
lines.append("        }")
lines.append("    }")
for ch in sorted({n[0] for n, _, _ in entries}):
    fn = "iconUnderscore" if ch == "_" else f"icon{ch.upper()}"
    lines.append("")
    lines.append(f"    private fun {fn}(key: String): ImageVector = when (key) {{")
    for n, _, _ in entries:
        if n[0] == ch:
            lines.append(f'        "{n}" -> Icons.Filled.{n}')
    lines.append("        else -> Icons.Filled.Category")
    lines.append("    }")
lines.append("}")
out.write_text("\n".join(lines) + "\n", encoding="utf-8")
print(f"wrote {len(entries)} symbols in {len(ordered_groups)} groups to {out}")
