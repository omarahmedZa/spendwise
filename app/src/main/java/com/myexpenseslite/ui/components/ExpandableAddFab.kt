package com.myexpenseslite.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.myexpenseslite.ui.theme.LocalSpendwiseThemeSettings

private val FabShape = RoundedCornerShape(18.dp)

@Composable
fun ExpandableAddFab(
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAddTransfer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val reduceMotion = LocalSpendwiseThemeSettings.current.reduceEffects
    val enterDuration = if (reduceMotion) 0 else 180
    val exitDuration = if (reduceMotion) 0 else 130

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(enterDuration)) + scaleIn(tween(enterDuration), initialScale = 0.92f),
            exit = fadeOut(tween(exitDuration)) + scaleOut(tween(exitDuration), targetScale = 0.92f),
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FabAction(
                    label = "Add expense",
                    icon = Icons.Filled.ShoppingCart,
                    onClick = { expanded = false; onAddExpense() },
                )
                FabAction(
                    label = "Add income",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    onClick = { expanded = false; onAddIncome() },
                )
                FabAction(
                    label = "Add transfer",
                    icon = Icons.Filled.SwapHoriz,
                    onClick = { expanded = false; onAddTransfer() },
                )
            }
        }

        FloatingActionButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.semantics { contentDescription = "Add actions" },
            shape = FabShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.Add,
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun FabAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        text = { Text(label) },
        icon = { Icon(icon, contentDescription = null) },
        shape = FabShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.semantics { contentDescription = label },
    )
}
