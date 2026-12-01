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
import androidx.compose.material3.Switch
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
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.recurring.RecurringRulesUiState
import com.myexpenseslite.presentation.recurring.RecurringRulesViewModel
import java.time.LocalDate

@Composable
fun RecurringRulesScreen(
    viewModel: RecurringRulesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    RecurringRulesContent(
        state = state,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onAccountChange = viewModel::onAccountChange,
        onCategoryChange = viewModel::onCategoryChange,
        onTransferToAccountChange = viewModel::onTransferToAccountChange,
        onNoteChange = viewModel::onNoteChange,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onFrequencyChange = viewModel::onFrequencyChange,
        onActiveChange = viewModel::onActiveChange,
        onSave = viewModel::onSave,
        onStartCreate = viewModel::startCreate,
        onEdit = viewModel::startEdit,
        onDelete = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringRulesContent(
    state: RecurringRulesUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onTransferToAccountChange: (Long?) -> Unit,
    onNoteChange: (String) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate?) -> Unit,
    onFrequencyChange: (RecurrenceFrequency) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onStartCreate: () -> Unit,
    onEdit: (RecurringRule) -> Unit,
    onDelete: (RecurringRule) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accountsById = state.accounts.associateBy { it.id }
    val categoriesById = state.categories.associateBy { it.id }
    var typeExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var transferExpanded by remember { mutableStateOf(false) }
    var freqExpanded by remember { mutableStateOf(false) }
    var startInput by remember(state.editingRuleId, state.startDate) { mutableStateOf(state.startDate.toString()) }
    var endInput by remember(state.editingRuleId, state.endDate) { mutableStateOf(state.endDate?.toString().orEmpty()) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Recurring rules", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = { onStartCreate(); startInput = LocalDate.now().toString(); endInput = "" }) { Text("New rule") }

        ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
            OutlinedTextField(value = state.type.name, onValueChange = {}, readOnly = true, label = { Text("Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                TransactionType.entries.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { onTypeChange(t); typeExpanded = false }) }
            }
        }
        OutlinedTextField(value = state.amountInput, onValueChange = onAmountChange, label = { Text("Amount") }, isError = state.amountError != null, modifier = Modifier.fillMaxWidth())
        state.amountError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        ExposedDropdownMenuBox(expanded = accountExpanded, onExpandedChange = { accountExpanded = it }) {
            OutlinedTextField(value = state.accountId?.let { accountsById[it]?.name } ?: "Select account", onValueChange = {}, readOnly = true, label = { Text("Account") }, isError = state.accountError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(accountExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = accountExpanded, onDismissRequest = { accountExpanded = false }) {
                state.accounts.filter { !it.isArchived || it.id == state.accountId }.forEach { a ->
                    val label = if (a.isArchived) "${a.name} (Archived)" else a.name
                    DropdownMenuItem(text = { Text(label) }, onClick = { onAccountChange(a.id); accountExpanded = false })
                }
            }
        }
        state.accountError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (state.type != TransactionType.TRANSFER) {
            ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                OutlinedTextField(value = state.categoryId?.let { categoriesById[it]?.displayName() } ?: "Select category", onValueChange = {}, readOnly = true, label = { Text("Category") }, isError = state.categoryError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    state.categories.filter { !it.isArchived || it.id == state.categoryId }.forEach { c ->
                        val label = buildString {
                            c.icon?.let { append(it).append(' ') }
                            append(c.name)
                            if (c.isArchived) append(" (Archived)")
                        }
                        DropdownMenuItem(text = { Text(label) }, onClick = { onCategoryChange(c.id); categoryExpanded = false })
                    }
                }
            }
            state.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } else {
            ExposedDropdownMenuBox(expanded = transferExpanded, onExpandedChange = { transferExpanded = it }) {
                OutlinedTextField(value = state.transferToAccountId?.let { accountsById[it]?.name } ?: "Select destination", onValueChange = {}, readOnly = true, label = { Text("Transfer to") }, isError = state.transferError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(transferExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = transferExpanded, onDismissRequest = { transferExpanded = false }) {
                    state.accounts
                        .filter { it.id != state.accountId && (!it.isArchived || it.id == state.transferToAccountId) }
                        .forEach { a ->
                            val label = if (a.isArchived) "${a.name} (Archived)" else a.name
                            DropdownMenuItem(text = { Text(label) }, onClick = { onTransferToAccountChange(a.id); transferExpanded = false })
                        }
                }
            }
            state.transferError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        ExposedDropdownMenuBox(expanded = freqExpanded, onExpandedChange = { freqExpanded = it }) {
            OutlinedTextField(value = state.frequency.name, onValueChange = {}, readOnly = true, label = { Text("Frequency") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(freqExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = freqExpanded, onDismissRequest = { freqExpanded = false }) {
                RecurrenceFrequency.entries.forEach { f -> DropdownMenuItem(text = { Text(f.name) }, onClick = { onFrequencyChange(f); freqExpanded = false }) }
            }
        }

        OutlinedTextField(value = startInput, onValueChange = { startInput = it; runCatching { LocalDate.parse(it.trim()) }.getOrNull()?.let(onStartDateChange) }, label = { Text("Start date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = endInput, onValueChange = { endInput = it; if (it.isBlank()) onEndDateChange(null) else runCatching { LocalDate.parse(it.trim()) }.getOrNull()?.let { d -> onEndDateChange(d) } }, label = { Text("End date (optional YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.noteInput, onValueChange = onNoteChange, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Active"); Switch(checked = state.isActive, onCheckedChange = onActiveChange) }

        Button(onClick = onSave, enabled = state.canSave && !state.isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.editingRuleId == null) "Add rule" else "Save rule")
        }

        state.rules.forEach { rule ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${rule.type} ${rule.amountMinor.formatPlain()} • ${rule.frequency}", style = MaterialTheme.typography.titleMedium)
                    Text("Start: ${rule.startDate}${rule.endDate?.let { " End: $it" } ?: ""}")
                    Text(if (rule.isActive) "Active" else "Inactive")
                    rule.note?.let { Text(it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(rule); startInput = rule.startDate.toString(); endInput = rule.endDate?.toString().orEmpty() }) { Text("Edit") }
                        OutlinedButton(onClick = { onDelete(rule) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}
