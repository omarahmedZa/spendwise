package com.myexpenseslite.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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

    fun defaultFor(name: String): String? = com.myexpenseslite.domain.model.Category.defaultIconFor(name)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryIconPicker(
    selectedIcon: String?,
    onIconSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember { mutableStateOf("") }
    val query = search.trim().lowercase()
    val filtered = remember(query) {
        if (query.isEmpty()) CategoryIcons.options
        else CategoryIcons.options.filter {
            it.label.lowercase().contains(query) ||
                it.group.lowercase().contains(query) ||
                it.icon.contains(query)
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.group }.toSortedMap() }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Icon", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search icons") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            if (selectedIcon != null) {
                TextButton(onClick = { onIconSelected(null) }) { Text("Clear") }
            }
        }
        if (selectedIcon != null) {
            Text("Selected: $selectedIcon", style = MaterialTheme.typography.bodySmall)
        }
        grouped.forEach { (group, icons) ->
            Text(group, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                icons.forEach { option ->
                    FilterChip(
                        selected = selectedIcon == option.icon,
                        onClick = {
                            onIconSelected(if (selectedIcon == option.icon) null else option.icon)
                        },
                        label = { Text("${option.icon} ${option.label}") },
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            Text("No icons match \"$search\"", style = MaterialTheme.typography.bodySmall)
        }
    }
}