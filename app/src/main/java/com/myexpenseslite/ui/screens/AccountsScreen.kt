package com.myexpenseslite.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myexpenseslite.ui.theme.LocalSpendwiseThemeSettings
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.presentation.account.AccountBalance
import com.myexpenseslite.presentation.account.AccountsUiState
import com.myexpenseslite.presentation.account.AccountsViewModel
import com.myexpenseslite.ui.components.AccountAvatar

@Composable
fun AccountsScreen(
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountsContent(
        state = state,
        onNameChange = viewModel::onNameChange,
        onBalanceChange = viewModel::onInitialBalanceChange,
        onSave = viewModel::onSave,
        onCancel = viewModel::onCancel,
        onStartCreate = viewModel::startCreate,
        onEdit = viewModel::startEdit,
        onArchive = viewModel::onArchive,
        onUnarchive = viewModel::onUnarchive,
        onDelete = viewModel::onDelete,
    )
}

@Composable
fun AccountsContent(
    state: AccountsUiState,
    onNameChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onStartCreate: () -> Unit,
    onEdit: (Account) -> Unit,
    onArchive: (Account) -> Unit,
    onUnarchive: (Account) -> Unit,
    onDelete: (Account) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = CurrencyCatalog.get(state.currencyCode)
    val format: (MoneyMinor) -> String = { MoneyFormatter.formatPlain(it, currency) }
    val balances = state.accountBalances.associateBy { it.accountId }
    val expanded = remember { mutableStateMapOf<Long, Boolean>() }
    var pendingDelete by remember { mutableStateOf<Account?>(null) }
    val clipboard = LocalClipboardManager.current
    val active = state.accounts.filterNot { it.isArchived }
    val archived = state.accounts.filter { it.isArchived }

    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Accounts",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onStartCreate) {
                Icon(Icons.Filled.Add, contentDescription = "New account")
            }
        }

        state.actionError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        if (active.isEmpty() && archived.isEmpty()) {
            Text(
                "No accounts yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        if (active.isNotEmpty()) {
            SectionLabel("Bank")
            active.forEach { account ->
                val balance = balances[account.id]
                AccountRow(
                    account = account,
                    balance = balance,
                    expanded = expanded[account.id] == true,
                    onToggle = { expanded[account.id] = !(expanded[account.id] == true) },
                    onEdit = onEdit,
                    onArchive = onArchive,
                    onUnarchive = onUnarchive,
                    onDelete = { pendingDelete = it },
                    onCopy = {
                        clipboard.setText(
                            AnnotatedString(
                                "${account.name}: ${format(balance?.current ?: account.initialBalanceMinor)}",
                            ),
                        )
                    },
                    format = format,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }

        if (archived.isNotEmpty()) {
            SectionLabel("Archived")
            archived.forEach { account ->
                val balance = balances[account.id]
                AccountRow(
                    account = account,
                    balance = balance,
                    expanded = expanded[account.id] == true,
                    onToggle = { expanded[account.id] = !(expanded[account.id] == true) },
                    onEdit = onEdit,
                    onArchive = onArchive,
                    onUnarchive = onUnarchive,
                    onDelete = { pendingDelete = it },
                    onCopy = {
                        clipboard.setText(
                            AnnotatedString(
                                "${account.name}: ${format(balance?.current ?: account.initialBalanceMinor)}",
                            ),
                        )
                    },
                    format = format,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
        Spacer(Modifier.height(120.dp).navigationBarsPadding())
    }

    pendingDelete?.let { account ->
        val balance = balances[account.id]
        val count = (balance?.transactionCount ?: 0) + (balance?.templateCount ?: 0)
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (count > 0) "Account is in use" else "Delete account") },
            text = {
                Text(
                    if (count > 0) {
                        "${account.name} has $count linked transaction or template record" +
                            "${if (count == 1) "" else "s"}. " +
                            "Delete is blocked to protect your history. Archive the account instead?"
                    } else {
                        "Delete ${account.name}? This cannot be undone."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (count > 0) onArchive(account) else onDelete(account)
                    pendingDelete = null
                }) { Text(if (count > 0) "Archive" else "Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (state.isEditorOpen) {
        AccountEditorDialog(
            state = state,
            onNameChange = onNameChange,
            onBalanceChange = onBalanceChange,
            onSave = onSave,
            onCancel = onCancel,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun AccountRow(
    account: Account,
    balance: AccountBalance?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: (Account) -> Unit,
    onArchive: (Account) -> Unit,
    onUnarchive: (Account) -> Unit,
    onDelete: (Account) -> Unit,
    onCopy: () -> Unit,
    format: (MoneyMinor) -> String,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val reduceMotion = LocalSpendwiseThemeSettings.current.reduceEffects
    val expandDuration = if (reduceMotion) 0 else 220
    val collapseDuration = if (reduceMotion) 0 else 180
    val current = balance?.current ?: account.initialBalanceMinor

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("account_row_${account.id}")
                .clickable(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccountAvatar(name = account.name)
            Column(
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (expanded) "Hide details" else "Show details",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = format(current),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (current.isNegative()) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse ${account.name}" else "Expand ${account.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Actions for ${account.name}")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = { menuOpen = false; onEdit(account) },
                    )
                    if (account.isArchived) {
                        DropdownMenuItem(
                            text = { Text("Unarchive") },
                            onClick = { menuOpen = false; onUnarchive(account) },
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Archive") },
                            onClick = { menuOpen = false; onArchive(account) },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = { menuOpen = false; onDelete(account) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(expandDuration)) + fadeIn(tween(expandDuration)),
            exit = shrinkVertically(tween(collapseDuration)) + fadeOut(tween(collapseDuration)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 54.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BalanceLine("Opening balance", account.initialBalanceMinor, format)
                BalanceLine("Income", balance?.income ?: MoneyMinor.ZERO, format, signed = true)
                BalanceLine("Expenses", balance?.expense ?: MoneyMinor.ZERO, format, signed = true, negative = true)
                val transferred = balance?.transferredNet ?: MoneyMinor.ZERO
                if (!transferred.isZero()) {
                    BalanceLine("Transfers", transferred, format, signed = true)
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Current balance",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = format(current),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (current.isNegative()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onCopy) { Text("Copy to clipboard") }
                    TextButton(onClick = { onEdit(account) }) { Text("Edit account") }
                }
            }
        }
    }
}

@Composable
private fun BalanceLine(
    label: String,
    amount: MoneyMinor,
    format: (MoneyMinor) -> String,
    signed: Boolean = false,
    negative: Boolean = false,
) {
    val display = when {
        negative -> "−${format(amount)}"
        signed && amount.cents >= 0 -> "+${format(amount)}"
        else -> format(amount)
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = display,
            style = MaterialTheme.typography.bodySmall,
            color = when {
                negative -> MaterialTheme.colorScheme.error
                signed && amount.cents > 0 -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun AccountEditorDialog(
    state: AccountsUiState,
    onNameChange: (String) -> Unit,
    onBalanceChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val isEditing = state.editingAccountId != null
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (isEditing) "Edit account" else "New account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.nameInput,
                    onValueChange = onNameChange,
                    label = { Text("Label") },
                    isError = state.nameError != null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                state.nameError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = state.initialBalanceInput,
                    onValueChange = onBalanceChange,
                    label = { Text("Opening balance") },
                    isError = state.balanceError != null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                state.balanceError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !state.isSaving) {
                Text(if (state.isSaving) "Saving..." else if (isEditing) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !state.isSaving) { Text("Cancel") }
        },
    )
}
