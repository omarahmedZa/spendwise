#!/usr/bin/env python3
"""Generate CategorySymbols.kt from the material-icons-extended classes.jar.

Usage: python3 tools/generate_symbol_catalog.py <classes.jar>
The generated file stores only names/groups; icons are constructed lazily by iconFor().
"""
import re, sys, zipfile
from pathlib import Path

jar = Path(sys.argv[1])
out = Path(__file__).resolve().parent.parent / "app/src/main/java/com/myexpenseslite/ui/components/CategorySymbols.kt"

names = []
with zipfile.ZipFile(jar) as z:
    for entry in z.namelist():
        m = re.fullmatch(r"androidx/compose/material/icons/filled/(.+)Kt\.class", entry)
        if m:
            names.append(m.group(1))
names = sorted(set(names))

common = {
    "Restaurant", "ShoppingCart", "LocalCafe", "DirectionsCar", "Home", "Lightbulb",
    "LocalHospital", "Movie", "ShoppingBag", "MenuBook", "Savings", "Work",
    "ReceiptLong", "Flight", "Pets", "CardGiftcard", "AccountBalance", "Payments",
    "TrendingUp", "Smartphone", "Language", "WaterDrop", "Bolt", "Inventory2",
    "Build", "CleaningServices", "FitnessCenter", "Medication", "LocalGasStation",
    "Train", "DirectionsBus", "SportsEsports", "Category", "Label",
}
groups = [
    ("Food & Drink", ["restaurant", "cafe", "fastfood", "cake", "bar", "liquor", "grocery",
                       "bakery", "icecream", "coffee", "breakfast", "lunch", "dinner", "ramen",
                       "pizza", "egg", "meal", "tapas", "brunch", "takeout", "kebab", "wine",
                       "beer", "food", "kitchen", "water"]),
    ("Transport", ["car", "bus", "train", "flight", "gas", "bike", "taxi", "subway", "tram",
                    "sailing", "pedal", "ev_station", "airport", "directions", "transport",
                    "two_wheeler", "electric", "local_shipping"]),
    ("Home", ["home", "house", "chair", "bed", "clean", "handyman", "lightbulb", "bolt",
               "laundry", "apartment", "yard", "deck", "window", "door", "roof", "garage"]),
    ("Finance", ["account_balance", "savings", "payment", "receipt", "trending", "attach_money",
                  "credit_card", "currency", "request_quote", "chart", "money", "wallet", "paid",
                  "price", "sell", "shopping_bag", "balance", "finance"]),
    ("Health", ["hospital", "medication", "fitness", "spa", "healing", "monitor_heart", "medical",
                 "vaccines", "sick", "psychology", "self_improvement", "health"]),
    ("Leisure", ["movie", "sports", "book", "gift", "pets", "music", "theater", "celebration",
                  "park", "beach", "pool", "hiking", "camping", "game", "leisure"]),
    ("Work & Devices", ["work", "business", "computer", "laptop", "smartphone", "devices",
                         "print", "engineering", "construction", "school", "science", "code",
                         "terminal", "phone", "camera"]),
    ("People", ["person", "people", "face", "group", "man", "woman", "child", "elderly",
                 "accessibility", "sentiment", "mood"]),
    ("Symbols", ["star", "favorite", "check", "close", "add", "remove", "settings", "info",
                  "warning", "error", "help", "search", "menu", "arrow", "keyboard", "sync",
                  "refresh", "lock", "delete", "edit", "share", "download", "upload"]),
]

def group_for(key):
    if key in common:
        return "Common"
    low = key.lower()
    for label, needles in groups:
        if any(n in low for n in needles):
            return label
    return "Other"

def label_for(key):
    k = key.lstrip("_")
    s = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", k)
    s = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", " ", s)
    s = s.replace("_", " ")
    return s.strip()

entries = [(n, label_for(n), group_for(n)) for n in names]
lines = []
lines.append("package com.myexpenseslite.ui.components\n")
lines.append("import androidx.compose.material.icons.Icons\n")
lines.append("import androidx.compose.material.icons.filled.*\n")
lines.append("import androidx.compose.ui.graphics.vector.ImageVector\n")
lines.append("")
lines.append("data class CategorySymbol(val key: String, val label: String, val group: String)\n")
lines.append("/**")
lines.append(" * Material Symbols bundled with material-icons-extended. Names are stored as category")
lines.append(" * icon keys; ImageVectors are built lazily by [iconFor] as tiles become visible.")
lines.append(" */")
lines.append("object CategorySymbols {")
lines.append("    val all: List<CategorySymbol> = listOf(")
for n, label, group in entries:
    lines.append(f'        CategorySymbol("{n}", "{label}", "{group}"),')
lines.append("    )")
lines.append("")
lines.append("    private val byKey = all.associateBy { it.key.lowercase() }")
lines.append("    val groups: List<String> = listOf(\"Common\") +")
lines.append("        all.map { it.group }.filter { it != \"Common\" }.distinct().sorted()")
lines.append("")
lines.append("    fun find(key: String?): CategorySymbol? = key?.let { byKey[it.lowercase()] }")
lines.append("    fun contains(key: String?): Boolean = find(key) != null")
lines.append("")
lines.append("    fun iconFor(key: String?): ImageVector = when (key?.firstOrNull()) {")
for ch in sorted({n[0] for n, _, _ in entries}):
    fn = "iconUnderscore" if ch == "_" else f"icon{ch.upper()}"
    lines.append(f"        '{ch}' -> {fn}(key)")
lines.append("        else -> Icons.Filled.Category")
lines.append("    }")
for ch in sorted({n[0] for n, _, _ in entries}):
    fn = "iconUnderscore" if ch == "_" else f"icon{ch.upper()}"
    lines.append("")
    lines.append(f"    private fun {fn}(key: String?): ImageVector = when (key) {{")
    for n, _, _ in entries:
        if n[0] == ch:
            lines.append(f'        "{n}" -> Icons.Filled.{n}')
    lines.append("        else -> Icons.Filled.Category")
    lines.append("    }")
lines.append("}")
out.write_text("\n".join(lines) + "\n", encoding="utf-8")
print(f"wrote {len(entries)} symbols to {out}")
