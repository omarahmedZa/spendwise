package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.presentation.budget.BudgetEditorUiState
import com.myexpenseslite.presentation.budget.BudgetEditorViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun BudgetEditorScreen(
    budgetId: Long? = null,
    onSaved: () -> Unit = {},
    viewModel: BudgetEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(budgetId) {
        if (budgetId != null) viewModel.loadBudget(budgetId)
    }
    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) onSaved()
    }

    BudgetEditorContent(
        state = state,
        onAmountChange = viewModel::onAmountChange,
        onCategorySelect = viewModel::onCategorySelect,
        onPeriodTypeSelect = viewModel::onPeriodTypeSelect,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onRolloverModeSelect = viewModel::onRolloverModeSelect,
        onSave = viewModel::onSave,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditorContent(
    state: BudgetEditorUiState,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (Long) -> Unit,
    onPeriodTypeSelect: (BudgetPeriodType) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onRolloverModeSelect: (RolloverMode) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (state.budgetId == null) "Add budget" else "Edit budget",
            style = MaterialTheme.typography.headlineSmall,
        )

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Budget amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = state.amountError != null,
            supportingText = state.amountError?.let { { Text(it) } },
        )

        EnumSelector(
            label = "Category (parent or subcategory)",
            options = state.categories
                .filter { !it.isArchived || it.id == state.selectedCategoryId }
                .map { it.id to if (it.isArchived) "${it.displayName()} (Archived)" else it.displayName() },
            selectedId = state.selectedCategoryId,
            onSelect = onCategorySelect,
            isError = state.categoryError != null,
            supportingText = state.categoryError,
        )

        EnumSelector(
            label = "Period",
            options = BudgetPeriodType.entries.map { it.name to it.displayLabel() },
            selectedId = state.periodType.name,
            onSelect = { onPeriodTypeSelect(BudgetPeriodType.valueOf(it)) },
        )

        DateField(
            label = "Start date",
            date = state.startDate,
            onDateChange = onStartDateChange,
        )

        if (state.periodType == BudgetPeriodType.CUSTOM_RANGE) {
            DateField(
                label = "End date",
                date = state.endDate ?: state.startDate,
                onDateChange = onEndDateChange,
                isError = state.dateRangeError != null,
                supportingText = state.dateRangeError,
            )
        }

        EnumSelector(
            label = "Rollover",
            options = RolloverMode.entries.map { it.name to it.displayLabel() },
            selectedId = state.rolloverMode.name,
            onSelect = { onRolloverModeSelect(RolloverMode.valueOf(it)) },
        )

        state.saveError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSave,
            enabled = state.canSave && !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.isSaving) "Saving..." else "Save budget")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> EnumSelector(
    label: String,
    options: List<Pair<T, String>>,
    selectedId: T?,
    onSelect: (T) -> Unit,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = options.firstOrNull { it.first == selectedId }?.second ?: ""

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            isError = isError,
            supportingText = supportingText?.let { { Text(it) } },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    var showDialog by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = date.toString(),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        trailingIcon = {
            TextButton(onClick = { showDialog = true }) { Text("Pick") }
        },
    )

    if (showDialog) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        onDateChange(
                            Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate(),
                        )
                    }
                    showDialog = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun BudgetPeriodType.displayLabel(): String = when (this) {
    BudgetPeriodType.WEEKLY -> "Weekly"
    BudgetPeriodType.MONTHLY -> "Monthly"
    BudgetPeriodType.QUARTERLY -> "Quarterly"
    BudgetPeriodType.YEARLY -> "Yearly"
    BudgetPeriodType.CUSTOM_RANGE -> "Custom range"
}

private fun RolloverMode.displayLabel(): String = when (this) {
    RolloverMode.NONE -> "None"
    RolloverMode.CARRY_UNUSED -> "Carry unused"
    RolloverMode.CARRY_OVERSPEND -> "Carry overspend"
    RolloverMode.BOTH -> "Both"
}
