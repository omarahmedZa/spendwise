package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.ui.components.categoryLabels
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.presentation.category.CategoriesUiState
import com.myexpenseslite.presentation.category.CategoriesViewModel
import com.myexpenseslite.ui.components.CategoryIconPickerDialog
import com.myexpenseslite.ui.components.CategorySymbols

@Composable
fun CategoriesScreen(
    onBack: () -> Unit = {},
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesContent(
        state = state,
        onBack = onBack,
        onStartCreate = viewModel::startCreate,
        onEdit = viewModel::startEdit,
        onNameChange = viewModel::onNameChange,
        onParentChange = viewModel::onParentChange,
        onIconChange = viewModel::onIconChange,
        onSave = viewModel::onSave,
        onCancel = viewModel::onCancel,
        onArchive = viewModel::onArchive,
        onUnarchive = viewModel::onUnarchive,
        onDelete = viewModel::onDelete,
    )
}

@Composable
fun CategoriesContent(
    state: CategoriesUiState,
    onBack: () -> Unit,
    onStartCreate: (Long?) -> Unit,
    onEdit: (Category) -> Unit,
    onNameChange: (String) -> Unit,
    onParentChange: (Long?) -> Unit,
    onIconChange: (String?) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onArchive: (Category) -> Unit,
    onUnarchive: (Category) -> Unit,
    onDelete: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Category?>(null) }
    val expanded = remember { mutableStateMapOf<Long, Boolean>() }

    val byId = state.categories.associateBy { it.id }
    val topLevel = state.categories
        .filter { it.parentId == null || it.parentId !in byId }
        .sortedBy { it.name.lowercase() }
    val childrenByParent = state.categories
        .filter { it.parentId != null }
        .groupBy { it.parentId }
    val searchResults = if (query.isBlank()) {
        emptyList()
    } else {
        state.categories
            .filter { cat ->
                val parent = cat.parentId?.let { byId[it]?.name }
                listOfNotNull(cat.name, parent, cat.icon).any { it.contains(query, ignoreCase = true) }
            }
            .sortedBy { it.name.lowercase() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Categories",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            IconButton(onClick = { showSearch = !showSearch }) {
                Icon(Icons.Filled.Search, contentDescription = "Search categories")
            }
            IconButton(onClick = { onStartCreate(null) }) {
                Icon(Icons.Filled.Add, contentDescription = "New category")
            }
        }

        state.actionError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        if (showSearch) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search categories") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
            )
        }

        if (state.categories.isEmpty()) {
            Text(
                "No categories yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        } else if (query.isNotBlank()) {
            searchResults.forEach { category ->
                CategoryTreeRow(
                    category = category,
                    depth = 0,
                    hasChildren = false,
                    expanded = false,
                    onToggle = {},
                    onEdit = onEdit,
                    onAddSubcategory = { onStartCreate(category.id) },
                    onArchive = onArchive,
                    onUnarchive = onUnarchive,
                    onDelete = { pendingDelete = it },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            if (searchResults.isEmpty()) {
                Text(
                    "No categories match \"$query\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            topLevel.forEach { category ->
                CategoryBranch(
                    category = category,
                    depth = 0,
                    childrenByParent = childrenByParent,
                    expanded = expanded,
                    onStartCreate = onStartCreate,
                    onEdit = onEdit,
                    onArchive = onArchive,
                    onUnarchive = onUnarchive,
                    onDelete = { pendingDelete = it },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }

    pendingDelete?.let { category ->
        val blocked = category.id in state.blockedCategoryIds
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (blocked) "Category is in use" else "Delete category") },
            text = {
                Text(
                    if (blocked) {
                        "${category.name} is used by transactions, templates, budgets, or subcategories. " +
                            "Delete or move them first, or archive this category instead."
                    } else {
                        "Delete ${category.name}? This cannot be undone."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (blocked) onArchive(category) else onDelete(category)
                    pendingDelete = null
                }) { Text(if (blocked) "Archive" else "Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (state.isEditorOpen) {
        CategoryEditorDialog(
            state = state,
            onNameChange = onNameChange,
            onParentChange = onParentChange,
            onIconChange = onIconChange,
            onSave = onSave,
            onCancel = onCancel,
        )
    }
}

@Composable
private fun CategoryBranch(
    category: Category,
    depth: Int,
    childrenByParent: Map<Long?, List<Category>>,
    expanded: MutableMap<Long, Boolean>,
    onStartCreate: (Long?) -> Unit,
    onEdit: (Category) -> Unit,
    onArchive: (Category) -> Unit,
    onUnarchive: (Category) -> Unit,
    onDelete: (Category) -> Unit,
) {
    val children = childrenByParent[category.id].orEmpty().sortedBy { it.name.lowercase() }
    val isExpanded = expanded[category.id] == true
    CategoryTreeRow(
        category = category,
        depth = depth,
        hasChildren = children.isNotEmpty(),
        expanded = isExpanded,
        onToggle = { expanded[category.id] = !isExpanded },
        onEdit = onEdit,
        onAddSubcategory = { onStartCreate(category.id) },
        onArchive = onArchive,
        onUnarchive = onUnarchive,
        onDelete = onDelete,
    )
    if (isExpanded) {
        children.forEach { child ->
            CategoryBranch(
                category = child,
                depth = depth + 1,
                childrenByParent = childrenByParent,
                expanded = expanded,
                onStartCreate = onStartCreate,
                onEdit = onEdit,
                onArchive = onArchive,
                onUnarchive = onUnarchive,
                onDelete = onDelete,
            )
        }
    }
}

@Composable
private fun CategoryTreeRow(
    category: Category,
    depth: Int,
    hasChildren: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: (Category) -> Unit,
    onAddSubcategory: () -> Unit,
    onArchive: (Category) -> Unit,
    onUnarchive: (Category) -> Unit,
    onDelete: (Category) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (depth == 0) 4.dp else (44 + depth * 12).dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasChildren) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse ${category.name}" else "Expand ${category.name}",
                )
            }
        } else {
            Spacer(modifier = Modifier.width(48.dp))
        }
        Box(modifier = Modifier.width(32.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = CategorySymbols.iconFor(category.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = category.name,
            style = if (depth == 0) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.tertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (category.isArchived) {
            Text(
                "Archived",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
        Column {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Actions for ${category.name}")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                    onClick = { menuOpen = false; onEdit(category) },
                )
                DropdownMenuItem(
                    text = { Text("Subcategory") },
                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    onClick = { menuOpen = false; onAddSubcategory() },
                )
                if (category.isArchived) {
                    DropdownMenuItem(
                        text = { Text("Unarchive") },
                        onClick = { menuOpen = false; onUnarchive(category) },
                    )
                } else {
                    DropdownMenuItem(
                        text = { Text("Archive") },
                        onClick = { menuOpen = false; onArchive(category) },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Delete") },
                    leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                    onClick = { menuOpen = false; onDelete(category) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryEditorDialog(
    state: CategoriesUiState,
    onNameChange: (String) -> Unit,
    onParentChange: (Long?) -> Unit,
    onIconChange: (String?) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    var showIconPicker by remember { mutableStateOf(false) }
    var parentExpanded by remember { mutableStateOf(false) }
    val byId = state.categories.associateBy { it.id }
    val parentLabels = remember(state.categories) { categoryLabels(state.categories) }
    val parentLabel = state.parentId?.let { parentLabels[it] ?: byId[it]?.name } ?: "No parent (top-level)"
    val isEditing = state.editingCategoryId != null

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (isEditing) "Edit category" else "New category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.nameInput,
                    onValueChange = onNameChange,
                    label = { Text("Label") },
                    isError = state.nameError != null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                state.nameError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                ExposedDropdownMenuBox(
                    expanded = parentExpanded,
                    onExpandedChange = { parentExpanded = it },
                ) {
                    OutlinedTextField(
                        value = parentLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Parent category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = parentExpanded, onDismissRequest = { parentExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("No parent (top-level)") },
                            onClick = { onParentChange(null); parentExpanded = false },
                        )
                        state.categories
                            .filter { it.id != state.editingCategoryId }
                            .forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(parentLabels[category.id] ?: category.name) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = CategorySymbols.iconFor(category.icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    onClick = { onParentChange(category.id); parentExpanded = false },
                                )
                            }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                        if (state.iconInput == null) {
                            Text(
                                text = "—",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        } else {
                            Icon(
                                imageVector = CategorySymbols.iconFor(state.iconInput),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    OutlinedButton(onClick = { showIconPicker = true }) { Text("Symbol") }
                    if (state.iconInput != null) {
                        TextButton(onClick = { onIconChange(null) }) { Text("Clear") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSave,
                enabled = !state.isSaving,
            ) {
                Text(if (state.isSaving) "Saving..." else if (isEditing) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !state.isSaving) { Text("Cancel") }
        },
    )

    if (showIconPicker) {
        CategoryIconPickerDialog(
            selectedIcon = state.iconInput,
            onIconSelected = onIconChange,
            onDismiss = { showIconPicker = false },
        )
    }
}
