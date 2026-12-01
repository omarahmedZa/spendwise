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
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.presentation.expense.AddExpenseUiState
import com.myexpenseslite.presentation.expense.AddExpenseViewModel

@Composable
fun AddExpenseScreen(
    initialAccountId: Long? = null,
    onSaved: () -> Unit = {},
    viewModel: AddExpenseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialAccountId) {
        viewModel.setInitialAccountId(initialAccountId)
    }

    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) onSaved()
    }

    AddExpenseContent(
        state = state,
        onAmountChange = viewModel::onAmountChange,
        onDateChange = viewModel::onDateChange,
        onNoteChange = viewModel::onNoteChange,
        onCategorySelect = viewModel::onCategorySelect,
        onAccountSelect = viewModel::onAccountSelect,
        onSave = viewModel::onSave,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseContent(
    state: AddExpenseUiState,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCategorySelect: (Long) -> Unit,
    onAccountSelect: (Long) -> Unit,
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
        Text(text = "Add expense", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Amount" },
            singleLine = true,
        )

        OutlinedTextField(
            value = state.dateInput,
            onValueChange = onDateChange,
            label = { Text("Date (YYYY-MM-DD)") },
            isError = state.dateError != null,
            supportingText = state.dateError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Date" },
            singleLine = true,
        )

        SelectorField(
            label = "Account",
            options = state.accounts
                .filter { !it.isArchived || it.id == state.selectedAccountId }
                .map { it.id to if (it.isArchived) "${it.name} (Archived)" else it.name },
            selectedId = state.selectedAccountId,
            onSelect = onAccountSelect,
        )

        SelectorField(
            label = "Category",
            options = state.categories
                .filter { !it.isArchived || it.id == state.selectedCategoryId }
                .map { it.id to if (it.isArchived) "${it.displayName()} (Archived)" else it.displayName() },
            selectedId = state.selectedCategoryId,
            onSelect = onCategorySelect,
        )

        OutlinedTextField(
            value = state.noteInput,
            onValueChange = onNoteChange,
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Note" },
        )

        if (state.applicableBudgets.isNotEmpty()) {
            BudgetFeedbackBlock(
                applicableBudgets = state.applicableBudgets,
                primaryImpact = state.primaryImpact,
                secondaryParentImpact = state.secondaryParentImpact,
                overBudgetWarning = state.overBudgetWarning,
                currencyCode = state.currencyCode,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSave,
            enabled = state.canSave && !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.isSaving) "Saving..." else "Save")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorField(
    label: String,
    options: List<Pair<Long, String>>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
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
                .fillMaxWidth()
                .semantics { contentDescription = label },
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

@Composable
private fun BudgetFeedbackBlock(
    applicableBudgets: List<ApplicableBudget>,
    primaryImpact: BudgetImpact?,
    secondaryParentImpact: BudgetImpact?,
    overBudgetWarning: String?,
    currencyCode: String,
) {
    val primaryBudget = applicableBudgets.firstOrNull { it.scope == BudgetScope.DIRECT }
        ?: applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
    val secondaryBudget = if (primaryBudget?.scope == BudgetScope.DIRECT) {
        applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
    } else {
        null
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "Budget impact", style = MaterialTheme.typography.titleSmall)

            primaryBudget?.let { budget ->
                BudgetImpactRow(
                    label = budget.category.displayName(),
                    impact = primaryImpact,
                    currencyCode = currencyCode,
                )
            }

            secondaryBudget?.takeIf { it != primaryBudget }?.let { budget ->
                secondaryParentImpact?.let { impact ->
                    CompactSecondaryImpactLine(
                        label = "Parent: ${budget.category.displayName()}",
                        impact = impact,
                        currencyCode = currencyCode,
                    )
                }
            }

            overBudgetWarning?.let { warning ->
                Text(
                    text = warning,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { contentDescription = "Budget warning: $warning" },
                )
            }
        }
    }
}

@Composable
private fun BudgetImpactRow(label: String, impact: BudgetImpact?, currencyCode: String) {
    val currency = CurrencyCatalog.get(currencyCode)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        if (impact != null) {
            val remainingNow = MoneyFormatter.formatPlain(impact.remainingNow, currency)
            val remainingAfter = MoneyFormatter.formatPlain(impact.remainingAfter, currency)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Remaining now", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = remainingNow,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { contentDescription = "Remaining now $remainingNow" },
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "After this expense", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = remainingAfter,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { contentDescription = "After this expense $remainingAfter" },
                )
            }
        }
    }
}

@Composable
private fun CompactSecondaryImpactLine(label: String, impact: BudgetImpact, currencyCode: String) {
    val currency = CurrencyCatalog.get(currencyCode)
    val remainingNow = MoneyFormatter.formatPlain(impact.remainingNow, currency)
    val remainingAfter = MoneyFormatter.formatPlain(impact.remainingAfter, currency)
    Text(
        text = "$label: $remainingNow now, $remainingAfter after",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
