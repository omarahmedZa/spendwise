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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Full-screen symbol picker backed by the Material Symbols in material-icons-extended.
 * Icons are constructed lazily by CategorySymbols.iconFor as tiles become visible.
 */
@Composable
fun CategoryIconPickerDialog(
    selectedIcon: String?,
    onIconSelected: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query, selectedGroup) {
        val normalized = query.trim().lowercase()
        CategorySymbols.all.filter { symbol ->
            (selectedGroup == null || symbol.group == selectedGroup) &&
                (
                    normalized.isEmpty() ||
                        symbol.label.lowercase().contains(normalized) ||
                        symbol.group.lowercase().contains(normalized) ||
                        symbol.key.lowercase().contains(normalized)
                    )
        }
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
                    selectedTabIndex = selectedGroup
                        ?.let { group -> CategorySymbols.groups.indexOf(group).let { if (it < 0) 0 else it + 1 } }
                        ?: 0,
                    edgePadding = 8.dp,
                ) {
                    Tab(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        text = { Text("All") },
                    )
                    CategorySymbols.groups.forEach { group ->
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
                            SymbolTile(
                                symbol = null,
                                label = "None",
                                selected = selectedIcon == null,
                            ) {
                                onIconSelected(null)
                                onDismiss()
                            }
                        }
                    }
                    items(filtered, key = { it.key }) { symbol ->
                        SymbolTile(
                            symbol = symbol,
                            label = symbol.label,
                            selected = selectedIcon == symbol.key,
                        ) {
                            onIconSelected(symbol.key)
                            onDismiss()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SymbolTile(
    symbol: CategorySymbol?,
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
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (symbol == null) {
            Text(
                text = "—",
                style = MaterialTheme.typography.titleLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(4.dp),
            )
        } else {
            Icon(
                imageVector = CategorySymbols.iconFor(symbol.key),
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp),
            )
        }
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
