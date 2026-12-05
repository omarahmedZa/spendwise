package com.myexpenseslite.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

data class CategoryIconOption(
    val icon: String,
    val label: String,
    val group: String,
)

object CategoryIcons {
    val options: List<CategoryIconOption> = listOf(
        CategoryIconOption("🍔", "Food", "Food & Drink"),
        CategoryIconOption("🛒", "Groceries", "Food & Drink"),
        CategoryIconOption("☕", "Coffee", "Food & Drink"),
        CategoryIconOption("🍽️", "Dining", "Food & Drink"),
        CategoryIconOption("🚗", "Car", "Transport"),
        CategoryIconOption("🚌", "Bus", "Transport"),
        CategoryIconOption("🚇", "Transit", "Transport"),
        CategoryIconOption("✈️", "Travel", "Transport"),
        CategoryIconOption("⛽", "Fuel", "Transport"),
        CategoryIconOption("🏠", "Housing", "Home"),
        CategoryIconOption("💡", "Utilities", "Home"),
        CategoryIconOption("🛠️", "Repairs", "Home"),
        CategoryIconOption("🧹", "Household", "Home"),
        CategoryIconOption("🏥", "Health", "Health"),
        CategoryIconOption("💊", "Medicine", "Health"),
        CategoryIconOption("🏋️", "Fitness", "Health"),
        CategoryIconOption("🎬", "Entertainment", "Lifestyle"),
        CategoryIconOption("🎮", "Games", "Lifestyle"),
        CategoryIconOption("📚", "Education", "Lifestyle"),
        CategoryIconOption("🛍️", "Shopping", "Lifestyle"),
        CategoryIconOption("🎁", "Gifts", "Lifestyle"),
        CategoryIconOption("🐶", "Pets", "Lifestyle"),
        CategoryIconOption("💼", "Work", "Finance"),
        CategoryIconOption("💰", "Savings", "Finance"),
        CategoryIconOption("🧾", "Bills", "Finance"),
        CategoryIconOption("📈", "Investments", "Finance"),
        CategoryIconOption("🏦", "Banking", "Finance"),
        CategoryIconOption("📱", "Phone", "Utilities"),
        CategoryIconOption("🌐", "Internet", "Utilities"),
        CategoryIconOption("💧", "Water", "Utilities"),
        CategoryIconOption("⚡", "Electricity", "Utilities"),
        CategoryIconOption("📦", "Other", "Other"),
    ).sortedWith(compareBy({ it.group }, { it.label }))

    val groups: List<String> = options.map { it.group }.distinct().sorted()

    fun defaultFor(name: String): String? = com.myexpenseslite.domain.model.Category.defaultIconFor(name)
}

/**
 * Full-screen symbol picker: search, group tabs and a three-column grid.
 * Replaces the old inline chip picker so categories get a dedicated surface.
 */
@Composable
fun CategoryIconPickerDialog(
    selectedIcon: String?,
    onIconSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val library = remember { EmojiCatalog.load(context) }
    val common = remember {
        CategoryIcons.options.map { EmojiEntry(it.icon, it.label, "Common") }
    }
    val all = remember(library) { common + library }
    val groups = remember(library) {
        listOf("Common") + library.map { it.group }.distinct().filter { it.isNotBlank() }.sorted()
    }
    val filtered = remember(query, selectedGroup, all) {
        EmojiCatalog.filter(all, query, selectedGroup)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Select symbol",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search symbols") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    singleLine = true,
                )
                ScrollableTabRow(
                    selectedTabIndex = CategoryIcons.groups.indexOf(selectedGroup).let { if (it < 0) 0 else it + 1 },
                    edgePadding = 8.dp,
                ) {
                    Tab(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        text = { Text("All") },
                    )
                    groups.forEach { group ->
                        Tab(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            text = { Text(group) },
                        )
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                ) {
                    if (query.isBlank()) {
                        item(key = "none") {
                            IconTile(icon = "—", label = "None", selected = selectedIcon == null) {
                                onIconSelected(null)
                                onDismiss()
                            }
                        }
                    }
                    items(filtered, key = { it.emoji }) { option ->
                        IconTile(
                            icon = option.emoji,
                            label = option.name,
                            selected = selectedIcon == option.emoji,
                        ) {
                            onIconSelected(option.emoji)
                            onDismiss()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconTile(
    icon: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(6.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = icon,
            fontSize = 28.sp,
            modifier = Modifier.padding(4.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
