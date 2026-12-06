package com.myexpenseslite.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myexpenseslite.domain.model.MoneyMinor

data class AccountBreakdown(
    val name: String,
    val isArchived: Boolean,
    val income: MoneyMinor,
    val expenses: MoneyMinor,
    val transfers: MoneyMinor,
    val current: MoneyMinor,
)

@Composable
fun AccountSummaryDropdown(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    openingBalance: MoneyMinor,
    income: MoneyMinor,
    expenses: MoneyMinor,
    transfers: MoneyMinor,
    currentBalance: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
    accountBreakdowns: List<AccountBreakdown> = emptyList(),
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.width(300.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryLine("Opening balance", format(openingBalance))
            SummaryLine("Income", format(income))
            SummaryLine("Expenses", format(expenses))
            SummaryLine("Transfers (net)", format(transfers))
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            SummaryLine("Current balance", format(currentBalance), emphasized = true)

            if (accountBreakdowns.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Text(
                    "Accounts",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                accountBreakdowns.forEach { account ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = if (account.isArchived) {
                                    "${account.name} (Archived)"
                                } else {
                                    account.name
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = format(account.current),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "In ${format(account.income)}  ·  Out ${format(account.expenses)}  ·  " +
                                "Transfers ${format(account.transfers)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AccountSummaryCard(
    openingBalance: MoneyMinor,
    income: MoneyMinor,
    expenses: MoneyMinor,
    transfers: MoneyMinor,
    currentBalance: MoneyMinor,
    format: (MoneyMinor) -> String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SummaryLine("Opening balance", format(openingBalance))
            SummaryLine("Income", format(income))
            SummaryLine("Expenses", format(expenses))
            SummaryLine("Transfers (net)", format(transfers))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SummaryLine("Current balance", format(currentBalance), emphasized = true)
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    emphasized: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = if (emphasized) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = (if (emphasized) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
                .copy(fontFeatureSettings = "tnum"),
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.End,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
