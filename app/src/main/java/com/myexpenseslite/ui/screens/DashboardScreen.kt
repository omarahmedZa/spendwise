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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.dashboard.DashboardUiState
import com.myexpenseslite.presentation.dashboard.DashboardViewModel
import com.myexpenseslite.ui.components.BudgetStatusSummaryCard
import com.myexpenseslite.ui.components.EmptyState

@Composable
fun DashboardScreen(
    onAddExpense: () -> Unit,
    onAccounts: () -> Unit,
    onCategories: () -> Unit,
    onTransactions: () -> Unit,
    onTemplates: () -> Unit,
    onBudgets: () -> Unit,
    onSettings: () -> Unit,
    saved: Boolean = false,
    onSavedConsumed: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(saved) {
        if (saved) {
            // Keep message visible for test/user; consumption handled by nav state.
        }
    }
    DashboardContent(
        state = state,
        saved = saved,
        onAddExpense = onAddExpense,
        onAccounts = onAccounts,
        onCategories = onCategories,
        onTransactions = onTransactions,
        onTemplates = onTemplates,
        onBudgets = onBudgets,
        onSettings = onSettings,
        onSavedConsumed = onSavedConsumed,
    )
}

@Composable
fun DashboardContent(
    state: DashboardUiState,
    saved: Boolean,
    onAddExpense: () -> Unit,
    onAccounts: () -> Unit,
    onCategories: () -> Unit,
    onTransactions: () -> Unit,
    onTemplates: () -> Unit,
    onBudgets: () -> Unit,
    onSettings: () -> Unit,
    onSavedConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Spendwise", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Dashboard",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (saved) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Saved",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { contentDescription = "Expense saved" },
                    )
                    OutlinedButton(onClick = onSavedConsumed) { Text("Dismiss") }
                }
            }
        }

        Button(
            onClick = onAddExpense,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Add expense" },
        ) { Text("Add expense") }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTransactions, modifier = Modifier.weight(1f)) { Text("Transactions") }
            OutlinedButton(onClick = onBudgets, modifier = Modifier.weight(1f)) { Text("Budgets") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onAccounts, modifier = Modifier.weight(1f)) { Text("Accounts") }
            OutlinedButton(onClick = onCategories, modifier = Modifier.weight(1f)) { Text("Categories") }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTemplates, modifier = Modifier.weight(1f)) { Text("Templates") }
            OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f)) { Text("Settings") }
        }

        Text("This month", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Expenses: ${MoneyFormatter.formatPlain(state.monthExpenseTotal, CurrencyCatalog.get(state.currencyCode))} ${state.currencyCode}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Income: ${MoneyFormatter.formatPlain(state.monthIncomeTotal, CurrencyCatalog.get(state.currencyCode))} ${state.currencyCode}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text("Budget status", style = MaterialTheme.typography.titleMedium)
        if (state.budgetItems.isEmpty()) {
            EmptyState(
                title = "No budgets yet",
                message = "Create a budget to track spending by category.",
            )
        } else {
            state.budgetItems.take(3).forEach { item ->
                BudgetStatusSummaryCard(item = item, currencyCode = state.currencyCode)
            }
            if (state.budgetItems.size > 3) {
                OutlinedButton(onClick = onBudgets, modifier = Modifier.fillMaxWidth()) {
                    Text("View all budgets")
                }
            }
        }

        Text("Recent transactions", style = MaterialTheme.typography.titleMedium)
        if (state.recentTransactions.isEmpty()) {
            EmptyState(
                title = "No transactions yet",
                message = "Add your first expense to see it here.",
            )
        } else {
            state.recentTransactions.forEach { item ->
                val tx = item.transaction
                val sign = when (tx.type) {
                    TransactionType.EXPENSE -> "-"
                    TransactionType.INCOME -> "+"
                    TransactionType.TRANSFER -> ""
                }
                Card(
                    modifier = Modifier.fillMaxWidth().semantics {
                        contentDescription = "${tx.type.name} ${MoneyFormatter.formatPlain(tx.amountMinor, CurrencyCatalog.get(state.currencyCode))} on ${tx.date}"
                    },
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = item.categoryName ?: tx.type.name,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = "$sign${MoneyFormatter.formatPlain(tx.amountMinor, CurrencyCatalog.get(state.currencyCode))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (tx.type == TransactionType.EXPENSE) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = "${tx.date} • ${item.accountName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
