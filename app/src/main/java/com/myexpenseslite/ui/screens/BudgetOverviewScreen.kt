package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import com.myexpenseslite.ui.components.CategorySymbols
import com.myexpenseslite.ui.components.GlassCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.BudgetOverviewItem
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.presentation.budget.BudgetOverviewUiState
import com.myexpenseslite.presentation.budget.BudgetOverviewViewModel

@Composable
fun BudgetOverviewScreen(
    onAddBudget: () -> Unit = {},
    onEditBudget: (Long) -> Unit = {},
    viewModel: BudgetOverviewViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<BudgetOverviewItem?>(null) }
    BudgetOverviewContent(
        state = state,
        onAddBudget = onAddBudget,
        onEditBudget = onEditBudget,
        onDeleteBudget = { id -> pendingDelete = state.items.firstOrNull { it.budget.id == id } },
    )
    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete budget?") },
            text = {
                Text("Delete the budget for ${item.category.displayName()}? This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBudget(item.budget.id)
                        pendingDelete = null
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun BudgetOverviewContent(
    state: BudgetOverviewUiState,
    onAddBudget: () -> Unit,
    onEditBudget: (Long) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Budgets", style = MaterialTheme.typography.headlineSmall)

        Button(onClick = onAddBudget, modifier = Modifier.fillMaxWidth()) {
            Text("Add budget")
        }

        state.deleteError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (state.items.isEmpty()) {
            Text(
                text = "No budgets yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val grouped = state.itemsByStatus.ifEmpty { state.items.groupBy { it.status } }
            BudgetStatus.entries.forEach { status ->
                val items = grouped[status].orEmpty()
                if (items.isNotEmpty()) {
                    StatusSection(
                        status = status,
                        items = items,
                        currencyCode = state.currencyCode,
                        onEditBudget = onEditBudget,
                        onDeleteBudget = onDeleteBudget,
                    )
                }
            }
        }
        Spacer(Modifier.height(120.dp).navigationBarsPadding())
    }
}

@Composable
private fun StatusSection(
    status: BudgetStatus,
    items: List<BudgetOverviewItem>,
    currencyCode: String,
    onEditBudget: (Long) -> Unit,
    onDeleteBudget: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = status.label(),
            style = MaterialTheme.typography.titleMedium,
            color = status.color(),
        )
        items.forEach { item ->
            BudgetOverviewCard(
                item = item,
                currencyCode = currencyCode,
                onEditBudget = onEditBudget,
                onDeleteBudget = onDeleteBudget,
            )
        }
    }
}

@Composable
private fun BudgetOverviewCard(
    item: BudgetOverviewItem,
    currencyCode: String,
    onEditBudget: (Long) -> Unit,
    onDeleteBudget: (Long) -> Unit,
) {
    val currency = CurrencyCatalog.get(currencyCode)
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = CategorySymbols.iconFor(item.category.icon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(text = item.category.displayName(), style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = item.period.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = item.status.label(),
                    style = MaterialTheme.typography.labelMedium,
                    color = item.status.color(),
                )
            }

            HorizontalDivider()

            AmountRow(label = "Base", value = MoneyFormatter.formatPlain(item.baseMinor, currency))
            AmountRow(label = "Rollover", value = MoneyFormatter.formatPlain(item.rolloverInMinor, currency))
            AmountRow(label = "Available (base + rollover)", value = MoneyFormatter.formatPlain(item.availableMinor, currency))
            AmountRow(label = "Spent", value = MoneyFormatter.formatPlain(item.spentMinor, currency))
            AmountRow(
                label = "Remaining",
                value = MoneyFormatter.formatPlain(item.remainingMinor, currency),
                valueColor = if (item.remainingMinor.cents < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )

            val available = item.availableMinor.cents.coerceAtLeast(0L)
            val spent = item.spentMinor.cents.coerceAtLeast(0L)
            val progress = if (available == 0L) {
                if (spent > 0L) 1f else 0f
            } else {
                (spent.toFloat() / available.toFloat()).coerceIn(0f, 1f)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = item.status.color(),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onEditBudget(item.budget.id) }) {
                    Text("Edit")
                }
                TextButton(onClick = { onDeleteBudget(item.budget.id) }) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
private fun AmountRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = valueColor)
    }
}

private fun BudgetStatus.label(): String = when (this) {
    BudgetStatus.OVER_BUDGET -> "Over budget"
    BudgetStatus.NEAR_LIMIT -> "Near limit"
    BudgetStatus.ON_TRACK -> "On track"
    BudgetStatus.NO_ACTIVITY -> "No activity"
}

@Composable
private fun BudgetStatus.color(): androidx.compose.ui.graphics.Color = when (this) {
    BudgetStatus.OVER_BUDGET -> MaterialTheme.colorScheme.error
    BudgetStatus.NEAR_LIMIT -> MaterialTheme.colorScheme.tertiary
    BudgetStatus.ON_TRACK -> MaterialTheme.colorScheme.primary
    BudgetStatus.NO_ACTIVITY -> MaterialTheme.colorScheme.onSurfaceVariant
}
