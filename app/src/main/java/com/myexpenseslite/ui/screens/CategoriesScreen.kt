package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.presentation.category.CategoriesUiState
import com.myexpenseslite.presentation.category.CategoriesViewModel
import com.myexpenseslite.ui.components.CategoryIconPicker

@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onParentChange = viewModel::onParentChange,
        onIconChange = viewModel::onIconChange,
        onSave = viewModel::onSave,
        onStartCreate = { viewModel.startCreate() },
        onEdit = viewModel::startEdit,
        onArchive = viewModel::onArchive,
        onUnarchive = viewModel::onUnarchive,
        onDelete = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesContent(
    state: CategoriesUiState,
    onNameChange: (String) -> Unit,
    onParentChange: (Long?) -> Unit,
    onIconChange: (String?) -> Unit,
    onSave: () -> Unit,
    onStartCreate: () -> Unit,
    onEdit: (Category) -> Unit,
    onArchive: (Category) -> Unit,
    onUnarchive: (Category) -> Unit,
    onDelete: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    val byId = state.categories.associateBy { it.id }
    var parentExpanded by remember { mutableStateOf(false) }
    val parentLabel = state.parentId?.let { byId[it]?.displayName() } ?: "No parent (top-level)"

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Categories", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = onStartCreate) { Text("New category") }
        OutlinedTextField(value = state.nameInput, onValueChange = onNameChange, label = { Text("Name") }, isError = state.nameError != null, modifier = Modifier.fillMaxWidth())
        state.nameError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        ExposedDropdownMenuBox(expanded = parentExpanded, onExpandedChange = { parentExpanded = it }) {
            OutlinedTextField(
                value = parentLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text("Parent category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = parentExpanded, onDismissRequest = { parentExpanded = false }) {
                DropdownMenuItem(text = { Text("No parent (top-level)") }, onClick = { onParentChange(null); parentExpanded = false })
                state.categories
                    .filter { it.id != state.editingCategoryId && (!it.isArchived || it.id == state.parentId) }
                    .forEach { cat ->
                        val label = buildString {
                            cat.icon?.let { append(it).append(' ') }
                            append(cat.name)
                            if (cat.isArchived) append(" (Archived)")
                        }
                        DropdownMenuItem(text = { Text(label) }, onClick = { onParentChange(cat.id); parentExpanded = false })
                    }
            }
        }

        CategoryIconPicker(
            selectedIcon = state.iconInput,
            onIconSelected = onIconChange,
        )

        Button(onClick = onSave, enabled = state.canSave && !state.isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.editingCategoryId == null) "Add category" else "Save category")
        }

        state.categories.forEach { category ->
            val parentName = category.parentId?.let { byId[it]?.displayName() }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = buildString {
                            category.icon?.let { append(it).append(' ') }
                            append(category.name)
                            if (category.isArchived) append(" (Archived)")
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(if (parentName != null) "Subcategory of $parentName" else "Top-level category")
                    if (category.isArchived) {
                        Text("Archived — hidden from new-entry pickers", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(category) }) { Text("Edit") }
                        if (category.isArchived) {
                            OutlinedButton(onClick = { onUnarchive(category) }) { Text("Unarchive") }
                        } else {
                            OutlinedButton(onClick = { onArchive(category) }) { Text("Archive") }
                        }
                        OutlinedButton(onClick = { onDelete(category) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}
