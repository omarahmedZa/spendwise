package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.myexpenseslite.ui.components.CategorySymbols
import com.myexpenseslite.ui.components.categoryLabels
import com.myexpenseslite.ui.components.GlassCard
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.template.TemplateEditApplyRequest
import com.myexpenseslite.presentation.template.TemplatesUiState
import com.myexpenseslite.presentation.template.TemplatesViewModel
import com.myexpenseslite.ui.components.SpendwiseDateField
import com.myexpenseslite.ui.theme.LocalSpendwiseThemeSettings
import com.myexpenseslite.ui.theme.ThemeStyle
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    onEditApply: (TemplateEditApplyRequest) -> Unit = {},
    viewModel: TemplatesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<Template?>(null) }

    LaunchedEffect(state.editApplyRequest) {
        val req = state.editApplyRequest ?: return@LaunchedEffect
        viewModel.onEditApplyConsumed()
        onEditApply(req)
    }

    LaunchedEffect(state.applyWarning) {
        val warning = state.applyWarning ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(warning)
        viewModel.onApplyWarningConsumed()
    }

    LaunchedEffect(state.actionError) {
        val error = state.actionError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(error)
        viewModel.onActionErrorConsumed()
    }

    val glass = LocalSpendwiseThemeSettings.current.style == ThemeStyle.LIQUID_GLASS

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::startCreate,
                // The glass dock floats over the content; keep the button above it.
                modifier = Modifier.padding(bottom = if (glass) 108.dp else 0.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create template")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Templates", style = MaterialTheme.typography.headlineSmall)
            if (state.templates.isEmpty()) {
                Text(
                    "No templates yet. Create one to quickly save or prefill transactions.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                state.templates.forEach { template ->
                    TemplateCard(
                        template = template,
                        currencyCode = state.currencyCode,
                        onApply = { viewModel.applyTemplate(template) },
                        onEdit = { viewModel.startEdit(template) },
                        onDelete = { pendingDelete = template },
                    )
                }
            }
            Spacer(Modifier.height(120.dp).navigationBarsPadding())
        }
    }

    pendingDelete?.let { template ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete template") },
            text = {
                Text(
                    "Delete \"${template.title}\"? Transactions already created from it stay in your history.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTemplate(template)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (state.isFormOpen) {
        TemplateFormDialog(
            state = state,
            onDismiss = viewModel::closeForm,
            onTitleChange = viewModel::onTitleChange,
            onAmountChange = viewModel::onAmountChange,
            onTypeChange = viewModel::onTypeChange,
            onAccountChange = viewModel::onAccountChange,
            onCategoryChange = viewModel::onCategoryChange,
            onTransferToAccountChange = viewModel::onTransferToAccountChange,
            onNoteChange = viewModel::onNoteChange,
            onDefaultActionChange = viewModel::onDefaultActionChange,
            onRepeatPlanChange = viewModel::onRepeatPlanChange,
            onFrequencyChange = viewModel::onFrequencyChange,
            onActiveChange = viewModel::onActiveChange,
            onStartDateChange = viewModel::onStartDateChange,
            onEndDateChange = viewModel::onEndDateChange,
            onSave = viewModel::onSaveTemplate,
        )
    }
}

@Composable
private fun TemplateCard(
    template: Template,
    currencyCode: String,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(template.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${template.type} • ${MoneyFormatter.formatPlain(template.amountMinor, CurrencyCatalog.get(currencyCode))}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit template")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete template")
                    }
                }
            }
            Text(
                "Default: ${template.defaultAction} • Repeat: ${template.repeatPlan}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (template.repeatPlan == TemplateRepeatPlan.PERIODIC) {
                val freq = template.frequency?.name ?: "—"
                val status = if (template.isActive) "Active" else "Inactive"
                Text(
                    "Frequency: $freq • Status: $status",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            template.note?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onApply) {
                    Text(if (template.defaultAction == TemplateDefaultAction.SAVE) "Apply & Save" else "Apply & Edit")
                }
                OutlinedButton(onClick = onEdit) { Text("Edit") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateFormDialog(
    state: TemplatesUiState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onTransferToAccountChange: (Long?) -> Unit,
    onNoteChange: (String) -> Unit,
    onDefaultActionChange: (TemplateDefaultAction) -> Unit,
    onRepeatPlanChange: (TemplateRepeatPlan) -> Unit,
    onFrequencyChange: (RecurrenceFrequency?) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate?) -> Unit,
    onSave: () -> Unit,
) {
    val accountsById = state.accounts.associateBy { it.id }
    val categoriesById = state.categories.associateBy { it.id }
    val selectedCategoryIcon = state.selectedCategoryId?.let { categoriesById[it]?.icon }
    var typeExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var transferExpanded by remember { mutableStateOf(false) }
    var defaultActionExpanded by remember { mutableStateOf(false) }
    var repeatExpanded by remember { mutableStateOf(false) }
    var frequencyExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.editingTemplateId == null) "New template" else "Edit template") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = state.titleInput,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.amountInput,
                    onValueChange = onAmountChange,
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(
                        value = state.type.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        TransactionType.entries.forEach { type ->
                            DropdownMenuItem(text = { Text(type.name) }, onClick = { onTypeChange(type); typeExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = accountExpanded, onExpandedChange = { accountExpanded = it }) {
                    OutlinedTextField(
                        value = state.selectedAccountId?.let { accountsById[it]?.name } ?: "Select account",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Account") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(accountExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = accountExpanded, onDismissRequest = { accountExpanded = false }) {
                        state.accounts.filter { !it.isArchived || it.id == state.selectedAccountId }.forEach { account ->
                            val label = if (account.isArchived) "${account.name} (Archived)" else account.name
                            DropdownMenuItem(text = { Text(label) }, onClick = { onAccountChange(account.id); accountExpanded = false })
                        }
                    }
                }

                if (state.type != TransactionType.TRANSFER) {
                    ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                        OutlinedTextField(
                            value = state.selectedCategoryId?.let { categoryLabels(state.categories)[it] }
                                ?: "Select category",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            isError = state.categoryError != null,
                            leadingIcon = selectedCategoryIcon?.let { key ->
                                {
                                    Icon(
                                        imageVector = CategorySymbols.iconFor(key),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            state.categories.filter { !it.isArchived || it.id == state.selectedCategoryId }.forEach { category ->
                                val label = buildString {
                                    append(categoryLabels(state.categories)[category.id] ?: category.name)
                                    if (category.isArchived) append(" (Archived)")
                                }
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = CategorySymbols.iconFor(category.icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    onClick = { onCategoryChange(category.id); categoryExpanded = false },
                                )
                            }
                        }
                    }
                    state.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                } else {
                    ExposedDropdownMenuBox(expanded = transferExpanded, onExpandedChange = { transferExpanded = it }) {
                        OutlinedTextField(
                            value = state.transferToAccountId?.let { accountsById[it]?.name } ?: "Select destination",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Transfer to") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(transferExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = transferExpanded, onDismissRequest = { transferExpanded = false }) {
                            state.accounts.filter { it.id != state.selectedAccountId && (!it.isArchived || it.id == state.transferToAccountId) }.forEach { account ->
                                val label = if (account.isArchived) "${account.name} (Archived)" else account.name
                                DropdownMenuItem(text = { Text(label) }, onClick = { onTransferToAccountChange(account.id); transferExpanded = false })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = state.noteInput,
                    onValueChange = onNoteChange,
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(expanded = defaultActionExpanded, onExpandedChange = { defaultActionExpanded = it }) {
                    OutlinedTextField(
                        value = state.defaultAction.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Default action") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(defaultActionExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = defaultActionExpanded, onDismissRequest = { defaultActionExpanded = false }) {
                        TemplateDefaultAction.entries.forEach { action ->
                            DropdownMenuItem(text = { Text(action.name) }, onClick = { onDefaultActionChange(action); defaultActionExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = repeatExpanded, onExpandedChange = { repeatExpanded = it }) {
                    OutlinedTextField(
                        value = state.repeatPlan.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Repeat plan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(repeatExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = repeatExpanded, onDismissRequest = { repeatExpanded = false }) {
                        TemplateRepeatPlan.entries.forEach { plan ->
                            DropdownMenuItem(text = { Text(plan.name) }, onClick = { onRepeatPlanChange(plan); repeatExpanded = false })
                        }
                    }
                }

                if (state.repeatPlan == TemplateRepeatPlan.PERIODIC) {
                    ExposedDropdownMenuBox(expanded = frequencyExpanded, onExpandedChange = { frequencyExpanded = it }) {
                        OutlinedTextField(
                            value = state.frequency?.name ?: "Select frequency",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Frequency") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(frequencyExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = frequencyExpanded, onDismissRequest = { frequencyExpanded = false }) {
                            RecurrenceFrequency.entries.forEach { freq ->
                                DropdownMenuItem(text = { Text(freq.name) }, onClick = { onFrequencyChange(freq); frequencyExpanded = false })
                            }
                        }
                    }
                    SpendwiseDateField(
                        label = "Start date",
                        date = state.startDate,
                        onDateChange = { it?.let(onStartDateChange) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SpendwiseDateField(
                        label = "End date (optional)",
                        date = state.endDate,
                        onDateChange = onEndDateChange,
                        optional = true,
                        isError = state.dateRangeError != null,
                        supportingText = state.dateRangeError,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Active")
                        Switch(
                            checked = state.isActive,
                            onCheckedChange = onActiveChange,
                            modifier = Modifier.semantics {
                                contentDescription = "Template active"
                            },
                        )
                    }
                }
                state.formError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !state.isSaving) { Text("Save template") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
