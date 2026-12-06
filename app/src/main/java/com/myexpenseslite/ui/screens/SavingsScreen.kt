package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import com.myexpenseslite.ui.components.GlassCard
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.SavingsGoal
import com.myexpenseslite.presentation.savings.SavingsUiState
import com.myexpenseslite.presentation.savings.SavingsViewModel
import com.myexpenseslite.ui.components.SpendwiseDateField
import java.time.LocalDate

@Composable
fun SavingsScreen(
    onBack: () -> Unit = {},
    viewModel: SavingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SavingsContent(
        state = state,
        onBack = onBack,
        onStartCreate = viewModel::startCreate,
        onEdit = viewModel::startEdit,
        onDelete = viewModel::onDelete,
        onNameChange = viewModel::onNameChange,
        onTargetChange = viewModel::onTargetChange,
        onSavedChange = viewModel::onSavedChange,
        onDeadlineChange = viewModel::onDeadlineChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onCancel = viewModel::onCancel,
    )
}

@Composable
fun SavingsContent(
    state: SavingsUiState,
    onBack: () -> Unit,
    onStartCreate: () -> Unit,
    onEdit: (SavingsGoal) -> Unit,
    onDelete: (SavingsGoal) -> Unit,
    onNameChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onSavedChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = CurrencyCatalog.get(state.currencyCode)
    val format: (MoneyMinor) -> String = { MoneyFormatter.formatPlain(it, currency) }
    var pendingDelete by remember { mutableStateOf<SavingsGoal?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Savings goals",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            IconButton(onClick = onStartCreate) { Icon(Icons.Filled.Add, contentDescription = "New goal") }
        }

        state.actionError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        if (state.goals.isEmpty()) {
            Text(
                "No savings goals yet. Add one to track your progress.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            state.goals.forEach { goal ->
                SavingsGoalCard(goal = goal, format = format, onEdit = onEdit, onDelete = { pendingDelete = it })
            }
        }
    }

    pendingDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete savings goal") },
            text = { Text("Delete \"${goal.name}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(goal)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (state.isEditorOpen) {
        SavingsGoalDialog(
            state = state,
            onNameChange = onNameChange,
            onTargetChange = onTargetChange,
            onSavedChange = onSavedChange,
            onDeadlineChange = onDeadlineChange,
            onNoteChange = onNoteChange,
            onSave = onSave,
            onCancel = onCancel,
        )
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoal,
    format: (MoneyMinor) -> String,
    onEdit: (SavingsGoal) -> Unit,
    onDelete: (SavingsGoal) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val target = goal.targetAmountMinor.cents.coerceAtLeast(0L)
    val saved = goal.savedAmountMinor.cents.coerceAtLeast(0L)
    val progress = if (target == 0L) 0f else (saved.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val remaining = (target - saved).coerceAtLeast(0L)

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    goal.deadline?.let {
                        Text("Deadline: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Actions for ${goal.name}")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Edit") }, onClick = { menuOpen = false; onEdit(goal) })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDelete(goal) })
                    }
                }
            }
            goal.note?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Saved", style = MaterialTheme.typography.bodySmall)
                Text(format(goal.savedAmountMinor), style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Target", style = MaterialTheme.typography.bodySmall)
                Text(format(goal.targetAmountMinor), style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Remaining", style = MaterialTheme.typography.bodySmall)
                Text(format(MoneyMinor(remaining)), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(2.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = if (progress >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text("${(progress * 100).toInt()}% saved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SavingsGoalDialog(
    state: SavingsUiState,
    onNameChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onSavedChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val isEditing = state.editingGoalId != null
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (isEditing) "Edit goal" else "New savings goal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = state.nameInput, onValueChange = onNameChange, label = { Text("Goal name") }, isError = state.nameError != null, modifier = Modifier.fillMaxWidth(), singleLine = true)
                state.nameError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                OutlinedTextField(value = state.targetInput, onValueChange = onTargetChange, label = { Text("Target amount") }, isError = state.targetError != null, modifier = Modifier.fillMaxWidth(), singleLine = true)
                state.targetError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                OutlinedTextField(value = state.savedInput, onValueChange = onSavedChange, label = { Text("Current saved") }, isError = state.savedError != null, modifier = Modifier.fillMaxWidth(), singleLine = true)
                state.savedError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                val deadline = state.deadlineInput.trim().takeIf { it.isNotEmpty() }
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                SpendwiseDateField(
                    label = "Deadline (optional)",
                    date = deadline,
                    onDateChange = { onDeadlineChange(it?.toString().orEmpty()) },
                    optional = true,
                    isError = state.deadlineError != null,
                    supportingText = state.deadlineError,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = state.noteInput, onValueChange = onNoteChange, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !state.isSaving) {
                Text(if (state.isSaving) "Saving..." else if (isEditing) "Save" else "Add")
            }
        },
        dismissButton = { TextButton(onClick = onCancel, enabled = !state.isSaving) { Text("Cancel") } },
    )
}
