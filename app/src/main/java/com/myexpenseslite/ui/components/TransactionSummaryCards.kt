package com.myexpenseslite.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myexpenseslite.domain.model.MoneyMinor

@Composable
fun MonthNetCard(
    monthIncome: MoneyMinor,
    monthExpense: MoneyMinor,
    monthNet: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("This month", style = MaterialTheme.typography.titleSmall)
            Text("Income - Expense = Net", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "${format(monthIncome)} - ${format(monthExpense)} = ${format(monthNet)}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
fun MonthSummaryCard(
    monthStartBalance: MoneyMinor,
    monthExpensesToDate: MoneyMinor,
    leftToday: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Month summary", style = MaterialTheme.typography.titleSmall)
            Text("Month start: ${format(monthStartBalance)}", style = MaterialTheme.typography.bodyMedium)
            Text("Expenses: ${format(monthExpensesToDate)}", style = MaterialTheme.typography.bodyMedium)
            Text("Left today: ${format(leftToday)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Left today = month start balance - expenses so far this month",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AllTimeTotalsCard(
    income: MoneyMinor,
    expense: MoneyMinor,
    transferred: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("All-time totals", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Income", style = MaterialTheme.typography.bodyMedium)
                Text(format(income), style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Expense", style = MaterialTheme.typography.bodyMedium)
                Text(format(expense), style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Transferred", style = MaterialTheme.typography.bodyMedium)
                Text(format(transferred), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
