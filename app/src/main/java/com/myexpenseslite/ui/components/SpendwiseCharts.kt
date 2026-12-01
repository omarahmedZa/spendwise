package com.myexpenseslite.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myexpenseslite.domain.model.MoneyMinor
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min

enum class ChartPeriod(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year"),
    CUSTOM("Custom"),
}

fun chartPeriodRange(period: ChartPeriod, today: LocalDate, customFrom: LocalDate?, customTo: LocalDate?): Pair<LocalDate, LocalDate> {
    return when (period) {
        ChartPeriod.DAY -> today to today
        ChartPeriod.WEEK -> today.minusDays(6) to today
        ChartPeriod.MONTH -> today.withDayOfMonth(1) to today
        ChartPeriod.YEAR -> today.withDayOfYear(1) to today
        ChartPeriod.CUSTOM -> {
            val from = customFrom ?: today.minusDays(30)
            val to = customTo ?: today
            if (from.isAfter(to)) to to from else from to to
        }
    }
}

data class PieSlice(val label: String, val value: MoneyMinor, val color: Color)

@Composable
fun ChartPeriodSelector(
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    customFrom: String,
    customTo: String,
    onCustomFromChange: (String) -> Unit,
    onCustomToChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            ChartPeriod.entries.forEach { p ->
                FilterChip(
                    selected = period == p,
                    onClick = { onPeriodChange(p) },
                    label = { Text(p.label, maxLines = 1) },
                )
            }
        }
        if (period == ChartPeriod.CUSTOM) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customFrom,
                    onValueChange = onCustomFromChange,
                    label = { Text("From (YYYY-MM-DD)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = customTo,
                    onValueChange = onCustomToChange,
                    label = { Text("To (YYYY-MM-DD)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
        }
    }
}

@Composable
fun PieChartDialog(
    slices: List<PieSlice>,
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    customFrom: String,
    customTo: String,
    onCustomFromChange: (String) -> Unit,
    onCustomToChange: (String) -> Unit,
    format: (MoneyMinor) -> String,
    onDismiss: () -> Unit,
) {
    val total = slices.fold(0L) { acc, s -> acc + s.value.cents.coerceAtLeast(0L) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Expenses by category") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChartPeriodSelector(period, onPeriodChange, customFrom, customTo, onCustomFromChange, onCustomToChange)
                if (total <= 0L || slices.isEmpty()) {
                    Text("No expenses in this period.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            var startAngle = -90f
                            slices.forEach { slice ->
                                val sweep = (slice.value.cents.coerceAtLeast(0L).toFloat() / total.toFloat()) * 360f
                                if (sweep > 0f) {
                                    drawArc(
                                        color = slice.color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        size = Size(size.minDimension, size.minDimension),
                                        topLeft = Offset(
                                            (size.width - size.minDimension) / 2f,
                                            (size.height - size.minDimension) / 2f,
                                        ),
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                    }
                    slices.forEach { slice ->
                        val pct = if (total == 0L) 0 else ((slice.value.cents.coerceAtLeast(0L) * 100) / total)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(slice.color, CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text(slice.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text("${format(slice.value)} ($pct%)", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
    )
}

data class BalancePoint(val label: String, val balance: MoneyMinor)

@Composable
fun HistoryGraphDialog(
    points: List<BalancePoint>,
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    customFrom: String,
    customTo: String,
    onCustomFromChange: (String) -> Unit,
    onCustomToChange: (String) -> Unit,
    format: (MoneyMinor) -> String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Account history") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChartPeriodSelector(period, onPeriodChange, customFrom, customTo, onCustomFromChange, onCustomToChange)
                if (points.isEmpty()) {
                    Text("No data in this period.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val values = points.map { it.balance.cents }
                    val minV = values.minOrNull() ?: 0L
                    val maxV = values.maxOrNull() ?: 0L
                    val span = max(1L, maxV - minV)
                    val lineColor = MaterialTheme.colorScheme.primary
                    val gridColor = MaterialTheme.colorScheme.outlineVariant
                    Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        val padLeft = 8f
                        val padBottom = 20f
                        val padTop = 8f
                        val padRight = 8f
                        val w = size.width - padLeft - padRight
                        val h = size.height - padTop - padBottom
                        // zero line if in range
                        if (minV <= 0L && maxV >= 0L) {
                            val y0 = padTop + h * (1f - ((0L - minV).toFloat() / span.toFloat()))
                            drawLine(gridColor, Offset(padLeft, y0), Offset(padLeft + w, y0), strokeWidth = 1f)
                        }
                        if (points.size == 1) {
                            val y = padTop + h * (1f - ((points[0].balance.cents - minV).toFloat() / span.toFloat()))
                            drawCircle(lineColor, radius = 4f, center = Offset(padLeft + w / 2f, y))
                        } else {
                            val path = Path()
                            points.forEachIndexed { i, p ->
                                val x = padLeft + w * (i.toFloat() / (points.size - 1).toFloat())
                                val y = padTop + h * (1f - ((p.balance.cents - minV).toFloat() / span.toFloat()))
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = lineColor, style = Stroke(width = 3f))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Min: ${format(MoneyMinor(minV))}  Max: ${format(MoneyMinor(maxV))}", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
    )
}
