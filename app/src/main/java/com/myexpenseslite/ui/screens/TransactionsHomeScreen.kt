package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.myexpenseslite.ui.components.EmptyState

@Composable
fun TransactionsHomeScreen(
    saved: Boolean = false,
    onSavedConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TransactionsHomeContent(
        state = state,
        saved = saved,
        onSavedConsumed = onSavedConsumed,
        modifier = modifier,
    )
}

@Composable
fun TransactionsHomeContent(
    state: DashboardUiState,
    saved: Boolean = false,
    onSavedConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Transactions", style = MaterialTheme.typography.headlineSmall)
        }
        if (saved) {
            item {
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
        }
        item {
            Text("This month", style = MaterialTheme.typography.titleMedium)
        }
        item {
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
        }
        item {
            Text("Recent transactions", style = MaterialTheme.typography.titleMedium)
        }
        if (state.recentTransactions.isEmpty()) {
            item {
                EmptyState(
                    title = "No transactions yet",
                    message = "Add your first expense to see it here.",
                )
            }
        } else {
            items(state.recentTransactions, key = { it.transaction.id }) { item ->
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
