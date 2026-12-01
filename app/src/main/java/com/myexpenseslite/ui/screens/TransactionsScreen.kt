package com.myexpenseslite.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.transaction.TransactionsUiState
import com.myexpenseslite.presentation.transaction.TransactionsViewModel
import com.myexpenseslite.ui.components.AccountAvatar
import com.myexpenseslite.ui.components.AccountSummaryDropdown
import com.myexpenseslite.ui.components.RowSwatch
import com.myexpenseslite.ui.components.amountColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TransactionsScreen(
    saved: Boolean = false,
    onSavedConsumed: () -> Unit = {},
    onActiveAccountChanged: (Long?) -> Unit = {},
    onEditTransaction: (Long) -> Unit = {},
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.activeAccountId) {
        onActiveAccountChanged(state.activeAccountId)
    }
    TransactionsSummaryContent(
        state = state,
        saved = saved,
        onSavedConsumed = onSavedConsumed,
        onSelectScopeAccount = viewModel::selectScopeAccount,
        onSelectGrandTotal = viewModel::selectGrandTotal,
        onReconcile = viewModel::onReconcile,
        onClearReconcileError = viewModel::clearReconcileError,
        onArchiveActiveAccount = viewModel::onArchiveActiveAccount,
        onUnarchiveActiveAccount = viewModel::onUnarchiveActiveAccount,
        onConsumeActionMessage = viewModel::consumeActionMessage,
        onConsumeActionError = viewModel::consumeActionError,
        onEditTransaction = onEditTransaction,
        onDeleteTransaction = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsSummaryContent(
    state: TransactionsUiState,
    onSelectScopeAccount: (Long) -> Unit,
    onSelectGrandTotal: () -> Unit,
    modifier: Modifier = Modifier,
    saved: Boolean = false,
    onSavedConsumed: () -> Unit = {},
    onReconcile: (String) -> Unit = {},
    onClearReconcileError: () -> Unit = {},
    onArchiveActiveAccount: () -> Unit = {},
    onUnarchiveActiveAccount: () -> Unit = {},
    onConsumeActionMessage: () -> Unit = {},
    onConsumeActionError: () -> Unit = {},
    onEditTransaction: (Long) -> Unit = {},
    onDeleteTransaction: (Transaction) -> Unit = {},
) {
    var showSummaryDropdown by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<String?>(null) }
    var showReconcileDialog by remember { mutableStateOf(false) }
    var showArchiveConfirm by remember { mutableStateOf(false) }
    var reconcileInput by remember { mutableStateOf("") }
    var sortNewestFirst by remember { mutableStateOf(true) }
    var filterQuery by remember { mutableStateOf("") }
    var showFilter by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(state.actionMessage) {
        val message = state.actionMessage
        if (showReconcileDialog && (message == "Account reconciled." || message == "Account is already balanced.")) {
            showReconcileDialog = false
            reconcileInput = ""
            onClearReconcileError()
        }
    }

    val accountsById = state.accounts.associateBy { it.id }
    val categoriesById = state.categories.associateBy { it.id }
    val selectedAccountName = when {
        state.isGrandTotalSelected -> "Grand Total"
        state.selectedScopeAccountId != null -> accountsById[state.selectedScopeAccountId]?.name ?: "Account"
        else -> state.accounts.firstOrNull()?.name ?: "No account"
    }

    val format: (MoneyMinor) -> String = { MoneyFormatter.formatPlain(it, CurrencyCatalog.get(state.currencyCode)) }

    val displayedTransactions = state.scopedTransactions
        .let { list -> if (sortNewestFirst) list else list.sortedWith(compareBy<Transaction> { it.date }.thenBy { it.id }) }
        .filter { tx ->
            if (filterQuery.isBlank()) true
            else {
                val cat = tx.categoryId?.let { categoriesById[it]?.displayName() }.orEmpty()
                val acct = accountsById[tx.accountId]?.name.orEmpty()
                val note = tx.note.orEmpty()
                listOf(cat, acct, note, tx.type.name).any { it.contains(filterQuery, ignoreCase = true) }
            }
        }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        if (saved) {
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Saved", color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(onClick = onSavedConsumed) { Text("Dismiss") }
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AccountAvatar(name = selectedAccountName)
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        text = selectedAccountName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "= ${format(state.currentBalance)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                IconButton(onClick = { showSummaryDropdown = true }) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Account summary")
                }
                IconButton(onClick = { showFilter = !showFilter }) {
                    Icon(Icons.Filled.Search, contentDescription = "Filter or search")
                }
                IconButton(onClick = { showInfoDialog = "pie" }) {
                    Icon(Icons.Filled.PieChart, contentDescription = "Pie chart")
                }
                Box {
                    IconButton(onClick = { showOverflow = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More actions")
                    }
                    DropdownMenu(expanded = showOverflow, onDismissRequest = { showOverflow = false }) {
                        DropdownMenuItem(text = { Text("Account history graph") }, onClick = { showOverflow = false; showInfoDialog = "graph" })
                        DropdownMenuItem(
                            text = { Text("Balance / Reconcile account") },
                            onClick = {
                                showOverflow = false
                                onClearReconcileError()
                                reconcileInput = ""
                                showReconcileDialog = true
                            },
                            enabled = !state.isGrandTotalSelected && state.selectedScopeAccountId != null,
                        )
                        DropdownMenuItem(text = { Text(if (sortNewestFirst) "Sort: oldest first" else "Sort: newest first") }, onClick = {
                            sortNewestFirst = !sortNewestFirst
                            showOverflow = false
                        })
                        val activeAccount = (state.selectedScopeAccountId ?: state.activeAccountId)?.let { accountsById[it] }
                        val archiveLabel = if (activeAccount?.isArchived == true) "Unarchive account" else "Archive account"
                        DropdownMenuItem(
                            text = { Text(archiveLabel) },
                            onClick = {
                                showOverflow = false
                                showArchiveConfirm = true
                            },
                            enabled = activeAccount != null,
                        )
                    }
                }
            }
            AccountSummaryDropdown(
                expanded = showSummaryDropdown,
                onDismissRequest = { showSummaryDropdown = false },
                openingBalance = state.openingBalance,
                income = state.allTimeIncome,
                expenses = state.allTimeExpense,
                currentBalance = state.currentBalance,
                format = format,
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        if (showFilter) {
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                label = { Text("Search transactions") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        if (state.showGrandTotal) {
            val tabs: List<Pair<String, () -> Unit>> = state.accounts.map { acct ->
                acct.name to { onSelectScopeAccount(acct.id) }
            } + ("Grand Total" to { onSelectGrandTotal() })
            val selectedIndex = when {
                state.isGrandTotalSelected -> tabs.lastIndex
                else -> state.accounts.indexOfFirst { it.id == state.selectedScopeAccountId }.takeIf { it >= 0 } ?: 0
            }
            ScrollableTabRow(selectedTabIndex = selectedIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)), edgePadding = 0.dp) {
                tabs.forEachIndexed { index, (label, onClick) ->
                    Tab(
                        selected = index == selectedIndex,
                        onClick = onClick,
                        text = { Text(label, maxLines = 1) },
                    )
                }
            }
        }

        TotalHeader(
            openingBalance = state.openingBalance,
            income = state.allTimeIncome,
            expense = state.allTimeExpense,
            transferred = state.allTimeTransferred,
            currentBalance = state.currentBalance,
            monthIncome = state.monthIncome,
            monthExpense = state.monthExpense,
            monthNet = state.monthNet,
            leftToday = state.leftToday,
            format = format,
        )

        Text(
            "Transactions",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (displayedTransactions.isEmpty()) {
            Text(
                "No transactions for this scope.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            Column {
                displayedTransactions.forEach { tx ->
                    val category = tx.categoryId?.let { categoriesById[it] }
                    val categoryPath = category?.let { cat ->
                        val parent = cat.parentId?.let { categoriesById[it]?.name }
                        if (parent != null) "$parent > ${cat.name}" else cat.name
                    }
                    TransactionRow(
                        tx = tx,
                        categoryPath = categoryPath,
                        categoryIcon = category?.icon,
                        accountName = accountsById[tx.accountId]?.name,
                        transferToName = tx.transferToAccountId?.let { accountsById[it]?.name },
                        format = format,
                        onEdit = { onEditTransaction(tx.id) },
                        onDelete = { pendingDelete = tx },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }

    showInfoDialog?.let { kind ->
        val (title, message) = when (kind) {
            "pie" -> "Pie chart" to "Pie chart view is planned. Use the totals above for the current scope breakdown."
            "filter" -> "Filter" to "Use the search field to filter by account, category, note, or type. More filters can be added in a follow-up."
            "graph" -> "Account history graph" to "Account history graph is planned as a follow-up. Current balance and all-time totals are shown above."
            else -> "Info" to ""
        }
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            confirmButton = { TextButton(onClick = { showInfoDialog = null }) { Text("OK") } },
            title = { Text(title) },
            text = { Text(message) },
        )
    }

    if (showReconcileDialog) {
        val account = state.selectedScopeAccountId?.let { accountsById[it] }
        AlertDialog(
            onDismissRequest = {
                if (!state.isReconciling) {
                    showReconcileDialog = false
                    onClearReconcileError()
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onReconcile(reconcileInput) },
                    enabled = !state.isReconciling,
                ) { Text(if (state.isReconciling) "Saving..." else "Reconcile") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReconcileDialog = false
                        onClearReconcileError()
                    },
                    enabled = !state.isReconciling,
                ) { Text("Cancel") }
            },
            title = { Text("Reconcile account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Account: ${account?.name ?: "Selected account"}")
                    Text("Current balance: ${format(state.currentBalance)}")
                    OutlinedTextField(
                        value = reconcileInput,
                        onValueChange = {
                            reconcileInput = it
                            if (state.reconcileError != null) onClearReconcileError()
                        },
                        label = { Text("Target balance") },
                        isError = state.reconcileError != null,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    state.reconcileError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Saves an adjustment transaction for the difference.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }

    if (showArchiveConfirm) {
        val account = (state.selectedScopeAccountId ?: state.activeAccountId)?.let { accountsById[it] }
        val isArchived = account?.isArchived == true
        AlertDialog(
            onDismissRequest = { showArchiveConfirm = false },
            confirmButton = {
                TextButton(onClick = {
                    showArchiveConfirm = false
                    if (isArchived) onUnarchiveActiveAccount() else onArchiveActiveAccount()
                }) { Text(if (isArchived) "Unarchive" else "Archive") }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveConfirm = false }) { Text("Cancel") }
            },
            title = { Text(if (isArchived) "Unarchive account" else "Archive account") },
            text = {
                Text(
                    if (isArchived) {
                        "Unarchive ${account?.name ?: "this account"}? It will appear in active account lists again."
                    } else {
                        "Archive ${account?.name ?: "this account"}? Archived accounts can be unarchived later."
                    },
                )
            },
        )
    }

    state.actionMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onConsumeActionMessage,
            confirmButton = { TextButton(onClick = onConsumeActionMessage) { Text("OK") } },
            title = { Text("Account action") },
            text = { Text(message) },
        )
    }

    state.actionError?.let { message ->
        AlertDialog(
            onDismissRequest = onConsumeActionError,
            confirmButton = { TextButton(onClick = onConsumeActionError) { Text("OK") } },
            title = { Text("Action failed") },
            text = { Text(message) },
        )
    }

    pendingDelete?.let { tx ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTransaction(tx)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
            title = { Text("Delete transaction") },
            text = { Text("Delete this ${tx.type.name.lowercase()} of ${format(tx.amountMinor)}? This cannot be undone.") },
        )
    }
}

@Composable
private fun TotalHeader(
    openingBalance: MoneyMinor,
    income: MoneyMinor,
    expense: MoneyMinor,
    transferred: MoneyMinor,
    currentBalance: MoneyMinor,
    monthIncome: MoneyMinor,
    monthExpense: MoneyMinor,
    monthNet: MoneyMinor,
    leftToday: MoneyMinor,
    format: (MoneyMinor) -> String,
) {
    val transferNet = currentBalance - openingBalance - income + expense
    val equation = buildString {
        append(format(openingBalance))
        append(" + ")
        append(format(income))
        append(" − ")
        append(format(expense))
        if (!transferNet.isZero()) {
            append(if (transferNet.cents > 0) " + " else " − ")
            append(format(if (transferNet.cents > 0) transferNet else -transferNet))
        }
        append(" = ")
        append(format(currentBalance))
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = equation,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TotalFigure("⊕", income, MaterialTheme.colorScheme.primary, format)
            TotalFigure("⊖", expense, MaterialTheme.colorScheme.error, format)
            TotalFigure("⇄", transferred, MaterialTheme.colorScheme.secondary, format)
        }
        // Compact month roll-up: keeps the previous "This month" / "Left today"
        // figures without three full-width cards.
        Row(
            modifier = Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "This month",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "+${format(monthIncome)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "−${format(monthExpense)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = "= ${format(monthNet)}",
                style = MaterialTheme.typography.labelSmall,
                color = if (monthNet.isNegative()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "Left today · ${format(leftToday)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun TotalFigure(
    symbol: String,
    amount: MoneyMinor,
    color: Color,
    format: (MoneyMinor) -> String,
) {
    Text(
        text = "$symbol ${format(amount)}",
        style = MaterialTheme.typography.bodySmall,
        color = color,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun TransactionRow(
    tx: Transaction,
    categoryPath: String?,
    categoryIcon: String?,
    accountName: String?,
    transferToName: String?,
    format: (MoneyMinor) -> String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val color = amountColor(tx.type)
    val sign = when (tx.type) {
        TransactionType.EXPENSE -> "-"
        TransactionType.INCOME -> "+"
        TransactionType.TRANSFER -> ""
    }
    val arrow = when (tx.type) {
        TransactionType.EXPENSE -> "↑"
        TransactionType.INCOME -> "↓"
        TransactionType.TRANSFER -> "⇄"
    }
    val title = when {
        tx.type == TransactionType.TRANSFER -> "Transfer to ${transferToName ?: "account"}"
        categoryPath != null -> categoryPath
        else -> tx.type.name.lowercase().replaceFirstChar { it.uppercase() }
    }
    val note = tx.note?.takeIf { it.isNotBlank() }
    val subtitle = note ?: accountName

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            if (categoryIcon != null) {
                Text(categoryIcon, fontSize = 20.sp)
            } else {
                Icon(
                    imageVector = if (tx.type == TransactionType.TRANSFER) {
                        Icons.Filled.SwapHoriz
                    } else {
                        Icons.AutoMirrored.Filled.ReceiptLong
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        RowSwatch()
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(arrow, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = if (note != null) FontStyle.Italic else FontStyle.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$sign${format(tx.amountMinor)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Text(
                text = tx.date.format(RowDateFormatter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = "Actions for transaction",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = { menuOpen = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = { menuOpen = false; onDelete() },
                )
            }
        }
    }
}

private val RowDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

// --- Form screen kept for TRANSACTION_FORM route ---

@Composable
fun TransactionFormScreen(
    initialType: TransactionType? = null,
    initialAccountId: Long? = null,
    initialAmountInput: String = "",
    initialCategoryId: Long? = null,
    initialTransferToAccountId: Long? = null,
    initialNote: String = "",
    editTransactionId: Long? = null,
    onSaved: (() -> Unit)? = null,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(editTransactionId) {
        if (editTransactionId != null) viewModel.loadForEdit(editTransactionId)
    }
    LaunchedEffect(initialType, initialAccountId, initialAmountInput, initialCategoryId, initialTransferToAccountId, initialNote, editTransactionId) {
        if (editTransactionId == null && initialType != null) {
            viewModel.startCreate(
                type = initialType,
                accountId = initialAccountId,
                amountInput = initialAmountInput,
                categoryId = initialCategoryId,
                transferToAccountId = initialTransferToAccountId,
                noteInput = initialNote,
            )
        }
    }
    LaunchedEffect(state.transactionSaved) {
        if (state.transactionSaved) {
            viewModel.consumeTransactionSaved()
            onSaved?.invoke()
        }
    }
    TransactionFormContent(
        state = state,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onDateChange = viewModel::onDateChange,
        onAccountChange = viewModel::onAccountChange,
        onCategoryChange = viewModel::onCategoryChange,
        onTransferToAccountChange = viewModel::onTransferToAccountChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onStartCreate = { viewModel.startCreate() },
        onEdit = viewModel::startEdit,
        onDelete = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormContent(
    state: TransactionsUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onTransferToAccountChange: (Long?) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onStartCreate: () -> Unit,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accountsById = state.accounts.associateBy { it.id }
    val categoriesById = state.categories.associateBy { it.id }
    var typeExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var transferExpanded by remember { mutableStateOf(false) }
    var dateInput by remember(state.editingTransactionId, state.date) { mutableStateOf(state.date.toString()) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Transactions", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = { onStartCreate(); dateInput = LocalDate.now().toString() }) { Text("New transaction") }

        ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
            OutlinedTextField(value = state.type.name, onValueChange = {}, readOnly = true, label = { Text("Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                TransactionType.entries.forEach { type ->
                    DropdownMenuItem(text = { Text(type.name) }, onClick = { onTypeChange(type); typeExpanded = false })
                }
            }
        }

        OutlinedTextField(value = state.amountInput, onValueChange = onAmountChange, label = { Text("Amount") }, isError = state.amountError != null, modifier = Modifier.fillMaxWidth())
        state.amountError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        OutlinedTextField(
            value = dateInput,
            onValueChange = {
                dateInput = it
                runCatching { LocalDate.parse(it.trim()) }.getOrNull()?.let(onDateChange)
            },
            label = { Text("Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
        )

        ExposedDropdownMenuBox(expanded = accountExpanded, onExpandedChange = { accountExpanded = it }) {
            OutlinedTextField(value = state.accountId?.let { accountsById[it]?.name } ?: "Select account", onValueChange = {}, readOnly = true, label = { Text("Account") }, isError = state.accountError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(accountExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = accountExpanded, onDismissRequest = { accountExpanded = false }) {
                state.accounts.filter { !it.isArchived || it.id == state.accountId }.forEach { account ->
                    val label = if (account.isArchived) "${account.name} (Archived)" else account.name
                    DropdownMenuItem(text = { Text(label) }, onClick = { onAccountChange(account.id); accountExpanded = false })
                }
            }
        }
        state.accountError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (state.type != TransactionType.TRANSFER) {
            ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                OutlinedTextField(value = state.categoryId?.let { categoriesById[it]?.displayName() } ?: "Select category", onValueChange = {}, readOnly = true, label = { Text("Category") }, isError = state.categoryError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    state.categories.filter { !it.isArchived || it.id == state.categoryId }.forEach { category ->
                        val label = buildString {
                            category.icon?.let { append(it).append(' ') }
                            append(category.name)
                            if (category.isArchived) append(" (Archived)")
                        }
                        DropdownMenuItem(text = { Text(label) }, onClick = { onCategoryChange(category.id); categoryExpanded = false })
                    }
                }
            }
            state.categoryError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } else {
            ExposedDropdownMenuBox(expanded = transferExpanded, onExpandedChange = { transferExpanded = it }) {
                OutlinedTextField(value = state.transferToAccountId?.let { accountsById[it]?.name } ?: "Select destination", onValueChange = {}, readOnly = true, label = { Text("Transfer to") }, isError = state.transferError != null, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(transferExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = transferExpanded, onDismissRequest = { transferExpanded = false }) {
                    state.accounts
                        .filter { it.id != state.accountId && (!it.isArchived || it.id == state.transferToAccountId) }
                        .forEach { account ->
                            val label = if (account.isArchived) "${account.name} (Archived)" else account.name
                            DropdownMenuItem(text = { Text(label) }, onClick = { onTransferToAccountChange(account.id); transferExpanded = false })
                        }
                }
            }
            state.transferError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        OutlinedTextField(value = state.noteInput, onValueChange = onNoteChange, label = { Text("Note (optional)") }, modifier = Modifier.fillMaxWidth())

        Button(onClick = onSave, enabled = state.canSave && !state.isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.editingTransactionId == null) "Add transaction" else "Save transaction")
        }

        val format: (MoneyMinor) -> String = { MoneyFormatter.formatPlain(it, CurrencyCatalog.get(state.currencyCode)) }
        state.transactions.forEach { tx ->
            TransactionCard(tx = tx, accountName = accountsById[tx.accountId]?.name, categoryName = tx.categoryId?.let { categoriesById[it]?.displayName() }, transferToName = tx.transferToAccountId?.let { accountsById[it]?.name }, format = format, onEdit = { onEdit(tx); dateInput = tx.date.toString() }, onDelete = { onDelete(tx) })
        }
    }
}

@Composable
private fun TransactionCard(
    tx: Transaction,
    accountName: String?,
    categoryName: String?,
    transferToName: String?,
    format: (MoneyMinor) -> String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${tx.type} ${format(tx.amountMinor)}", style = MaterialTheme.typography.titleMedium)
            Text("${tx.date} • ${accountName ?: "Account ${tx.accountId}"}")
            when (tx.type) {
                TransactionType.TRANSFER -> Text("To: ${transferToName ?: tx.transferToAccountId}")
                else -> Text("Category: ${categoryName ?: tx.categoryId}")
            }
            tx.note?.let { Text(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit) { Text("Edit") }
                OutlinedButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
