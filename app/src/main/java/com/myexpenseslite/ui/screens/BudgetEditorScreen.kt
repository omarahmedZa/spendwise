package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.myexpenseslite.ui.components.CategorySymbols
import com.myexpenseslite.ui.components.categoryLabels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.presentation.budget.BudgetEditorUiState
import com.myexpenseslite.presentation.budget.BudgetEditorViewModel
import com.myexpenseslite.ui.components.SpendwiseDateField
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun BudgetEditorScreen(
    budgetId: Long? = null,
    onSaved: () -> Unit = {},
    onBack: () -> Unit = {},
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
        onBack = onBack,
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
    onBack: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (state.budgetId == null) "Add budget" else "Edit budget",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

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
                .map {
                    val label = categoryLabels(state.categories)[it.id] ?: it.displayName()
                    it.id to if (it.isArchived) "$label (Archived)" else label
                },
            selectedId = state.selectedCategoryId,
            onSelect = onCategorySelect,
            isError = state.categoryError != null,
            supportingText = state.categoryError,
            optionIcon = { id -> state.categories.firstOrNull { it.id == id }?.icon },
        )

        EnumSelector(
            label = "Period",
            options = BudgetPeriodType.entries.map { it.name to it.displayLabel() },
            selectedId = state.periodType.name,
            onSelect = { onPeriodTypeSelect(BudgetPeriodType.valueOf(it)) },
        )

        SpendwiseDateField(
            label = "Start date",
            date = state.startDate,
            onDateChange = { it?.let(onStartDateChange) },
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.periodType == BudgetPeriodType.CUSTOM_RANGE) {
            SpendwiseDateField(
                label = "End date",
                date = state.endDate ?: state.startDate,
                onDateChange = { it?.let(onEndDateChange) },
                isError = state.dateRangeError != null,
                supportingText = state.dateRangeError,
                modifier = Modifier.fillMaxWidth(),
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
            enabled = !state.isSaving,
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
    optionIcon: ((T) -> String?)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = options.firstOrNull { it.first == selectedId }?.second ?: ""
    val selectedIcon = if (optionIcon != null && selectedId != null) optionIcon(selectedId) else null

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = selectedIcon?.let { key ->
                {
                    Icon(
                        imageVector = CategorySymbols.iconFor(key),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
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
                val iconKey = optionIcon?.invoke(id)
                DropdownMenuItem(
                    text = { Text(name) },
                    leadingIcon = iconKey?.let { key ->
                        {
                            Icon(
                                imageVector = CategorySymbols.iconFor(key),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    },
                )
            }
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
