package com.myexpenseslite.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.myexpenseslite.domain.model.BudgetOverviewItem
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter

@Composable
fun BudgetStatusSummaryCard(
    item: BudgetOverviewItem,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val currency = CurrencyCatalog.get(currencyCode)
    val statusLabel = when (item.status) {
        BudgetStatus.OVER_BUDGET -> "Over budget"
        BudgetStatus.NEAR_LIMIT -> "Near limit"
        BudgetStatus.ON_TRACK -> "On track"
        BudgetStatus.NO_ACTIVITY -> "No activity"
    }
    val statusColor = when (item.status) {
        BudgetStatus.OVER_BUDGET -> MaterialTheme.colorScheme.error
        BudgetStatus.NEAR_LIMIT -> MaterialTheme.colorScheme.tertiary
        BudgetStatus.ON_TRACK -> MaterialTheme.colorScheme.primary
        BudgetStatus.NO_ACTIVITY -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val remaining = MoneyFormatter.formatPlain(item.remainingMinor, currency)
    val available = MoneyFormatter.formatPlain(item.availableMinor, currency)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "${item.category.displayName()} budget, $statusLabel, remaining $remaining"
            },
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = CategorySymbols.iconFor(item.category.icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(item.category.displayName(), style = MaterialTheme.typography.titleSmall)
                }
                Text(statusLabel, style = MaterialTheme.typography.labelMedium, color = statusColor)
            }
            Text(
                "Remaining $remaining of $available",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
