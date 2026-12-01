package com.myexpenseslite.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myexpenseslite.domain.model.MoneyMinor

@Composable
fun AccountSummaryDropdown(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    openingBalance: MoneyMinor,
    income: MoneyMinor,
    expenses: MoneyMinor,
    currentBalance: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        DropdownMenuItem(
            text = { Text("Opening balance: ${format(openingBalance)}") },
            onClick = onDismissRequest,
            enabled = false,
        )
        DropdownMenuItem(
            text = { Text("Income: ${format(income)}") },
            onClick = onDismissRequest,
            enabled = false,
        )
        DropdownMenuItem(
            text = { Text("Expenses: ${format(expenses)}") },
            onClick = onDismissRequest,
            enabled = false,
        )
        DropdownMenuItem(
            text = { Text("Current balance: ${format(currentBalance)}") },
            onClick = onDismissRequest,
            enabled = false,
        )
    }
}

@Composable
fun AccountSummaryCard(
    openingBalance: MoneyMinor,
    income: MoneyMinor,
    expenses: MoneyMinor,
    currentBalance: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Opening balance: ${format(openingBalance)}", style = MaterialTheme.typography.bodyMedium)
            Text("Income: ${format(income)}", style = MaterialTheme.typography.bodyMedium)
            Text("Expenses: ${format(expenses)}", style = MaterialTheme.typography.bodyMedium)
            Text("Current balance: ${format(currentBalance)}", style = MaterialTheme.typography.titleSmall)
        }
    }
}
