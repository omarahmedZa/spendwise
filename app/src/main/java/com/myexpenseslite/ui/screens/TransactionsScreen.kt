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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FilterList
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
import androidx.compose.material3.MenuAnchorType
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
import com.myexpenseslite.ui.components.BalancePoint
import com.myexpenseslite.ui.components.ChartPeriod
import com.myexpenseslite.ui.components.HistoryGraphDialog
import com.myexpenseslite.ui.components.PieChartDialog
import com.myexpenseslite.ui.components.PieSlice
import com.myexpenseslite.ui.components.RowSwatch
import com.myexpenseslite.ui.components.amountColor
import com.myexpenseslite.ui.components.chartPeriodRange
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
    var showFilterDialog by remember { mutableStateOf(false) }
    var filterCategoryId by remember { mutableStateOf<Long?>(null) }
    var filterAmountMin by remember { mutableStateOf("") }
    var filterAmountMax by remember { mutableStateOf("") }
    var filterNote by remember { mutableStateOf("") }
    var filterDateFrom by remember { mutableStateOf("") }
    var filterDateTo by remember { mutableStateOf("") }
    var chartPeriod by remember { mutableStateOf(ChartPeriod.MONTH) }
    var chartCustomFrom by remember { mutableStateOf("") }
    var chartCustomTo by remember { mutableStateOf("") }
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

    val currency = CurrencyCatalog.get(state.currencyCode)
    val minAmountCents = filterAmountMin.trim().takeIf { it.isNotEmpty() }
        ?.let { MoneyFormatter.parseToMinor(it, currency.fractionDigits)?.cents }
    val maxAmountCents = filterAmountMax.trim().takeIf { it.isNotEmpty() }
        ?.let { MoneyFormatter.parseToMinor(it, currency.fractionDigits)?.cents }
    val dateFrom = filterDateFrom.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val dateTo = filterDateTo.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val hasActiveFilters = filterCategoryId != null || filterNote.isNotBlank() || filterAmountMin.isNotBlank() ||
        filterAmountMax.isNotBlank() || filterDateFrom.isNotBlank() || filterDateTo.isNotBlank()

    val displayedTransactions = state.scopedTransactions
        .let { list -> if (sortNewestFirst) list else list.sortedWith(compareBy<Transaction> { it.date }.thenBy { it.id }) }
        .filter { tx ->
            val categoryOk = filterCategoryId == null || tx.categoryId == filterCategoryId
            val noteOk = filterNote.isBlank() || tx.note.orEmpty().contains(filterNote, ignoreCase = true)
            val amountOk = (minAmountCents == null || tx.amountMinor.cents >= minAmountCents) &&
                (maxAmountCents == null || tx.amountMinor.cents <= maxAmountCents)
            val dateOk = (dateFrom == null || !tx.date.isBefore(dateFrom)) &&
                (dateTo == null || !tx.date.isAfter(dateTo))
            categoryOk && noteOk && amountOk && dateOk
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
                IconButton(onClick = { showFilterDialog = true }) {
                    Icon(
                        Icons.Filled.FilterList,
                        contentDescription = "Filter transactions",
                        tint = if (hasActiveFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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

        if (hasActiveFilters) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Filters active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = {
                    filterCategoryId = null
                    filterAmountMin = ""
                    filterAmountMax = ""
                    filterNote = ""
                    filterDateFrom = ""
                    filterDateTo = ""
                }) { Text("Clear") }
            }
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

    if (showInfoDialog == "pie" || showInfoDialog == "graph") {
        val today = LocalDate.now()
        val customFromDate = chartCustomFrom.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val customToDate = chartCustomTo.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val (rangeStart, rangeEnd) = chartPeriodRange(chartPeriod, today, customFromDate, customToDate)
        val scopeIds: Set<Long>? = if (state.isGrandTotalSelected) null else state.selectedScopeAccountId?.let { setOf(it) }
        fun inScope(accountId: Long): Boolean = scopeIds == null || accountId in scopeIds
        fun Transaction.deltaForScope(): MoneyMinor = when (type) {
            TransactionType.INCOME -> if (inScope(accountId)) amountMinor else MoneyMinor.ZERO
            TransactionType.EXPENSE -> if (inScope(accountId)) -amountMinor else MoneyMinor.ZERO
            TransactionType.TRANSFER -> {
                var delta = MoneyMinor.ZERO
                if (inScope(accountId)) delta -= amountMinor
                val to = transferToAccountId
                if (to != null && inScope(to)) delta += amountMinor
                delta
            }
        }

        if (showInfoDialog == "pie") {
            val palette = listOf(
                Color(0xFF4E79A7), Color(0xFFF28E2B), Color(0xFFE15759), Color(0xFF76B7B2),
                Color(0xFF59A14F), Color(0xFFEDC948), Color(0xFFB07AA1), Color(0xFFFF9DA7),
                Color(0xFF9C755F), Color(0xFFBAB0AC),
            )
            val byCategory = state.transactions
                .filter { it.type == TransactionType.EXPENSE && inScope(it.accountId) && !it.date.isBefore(rangeStart) && !it.date.isAfter(rangeEnd) }
                .groupBy { it.categoryId }
            val slices = byCategory.entries
                .map { (catId, txs) ->
                    val label = catId?.let { categoriesById[it]?.name } ?: "Uncategorized"
                    val total = txs.fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }
                    label to total
                }
                .filter { it.second.cents > 0L }
                .sortedByDescending { it.second.cents }
                .mapIndexed { index, (label, value) ->
                    PieSlice(label = label, value = value, color = palette[index % palette.size])
                }
            PieChartDialog(
                slices = slices,
                period = chartPeriod,
                onPeriodChange = { chartPeriod = it },
                customFrom = chartCustomFrom,
                customTo = chartCustomTo,
                onCustomFromChange = { chartCustomFrom = it },
                onCustomToChange = { chartCustomTo = it },
                format = format,
                onDismiss = { showInfoDialog = null },
            )
        } else {
            // History graph: daily closing balance over range
            val opening = state.openingBalance
            val balanceAtStart = opening + state.transactions
                .filter { it.date.isBefore(rangeStart) }
                .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.deltaForScope() }
            val inRange = state.transactions
                .filter { !it.date.isBefore(rangeStart) && !it.date.isAfter(rangeEnd) }
                .sortedBy { it.date }
            val points = mutableListOf<BalancePoint>()
            run {
                var running = balanceAtStart
                var day = rangeStart
                var idx = 0
                points.add(BalancePoint(day.toString(), running))
                val maxDays = 366L
                var steps = 0L
                while (!day.isAfter(rangeEnd) && steps < maxDays) {
                    while (idx < inRange.size && inRange[idx].date == day) {
                        running += inRange[idx].deltaForScope()
                        idx++
                    }
                    val step = when {
                        chartPeriod == ChartPeriod.YEAR || java.time.temporal.ChronoUnit.DAYS.between(rangeStart, rangeEnd) > 120 -> 7L
                        java.time.temporal.ChronoUnit.DAYS.between(rangeStart, rangeEnd) > 45 -> 2L
                        else -> 1L
                    }
                    if (steps % step == 0L || day == rangeEnd) {
                        if (points.lastOrNull()?.label != day.toString()) points.add(BalancePoint(day.toString(), running))
                    }
                    day = day.plusDays(1)
                    steps++
                }
                while (idx < inRange.size) { running += inRange[idx].deltaForScope(); idx++ }
                if (points.lastOrNull()?.label != rangeEnd.toString()) points.add(BalancePoint(rangeEnd.toString(), running))
            }
            HistoryGraphDialog(
                points = points,
                period = chartPeriod,
                onPeriodChange = { chartPeriod = it },
                customFrom = chartCustomFrom,
                customTo = chartCustomTo,
                onCustomFromChange = { chartCustomFrom = it },
                onCustomToChange = { chartCustomTo = it },
                format = format,
                onDismiss = { showInfoDialog = null },
            )
        }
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

    if (showFilterDialog) {
        var categoryExpanded by remember { mutableStateOf(false) }
        val selectedCategoryLabel = filterCategoryId?.let { id ->
            categoriesById[id]?.let { c ->
                val parent = c.parentId?.let { categoriesById[it]?.name }
                if (parent != null) "$parent > ${c.name}" else c.name
            }
        } ?: "All categories"
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            confirmButton = {
                TextButton(onClick = { showFilterDialog = false }) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = {
                    filterCategoryId = null
                    filterAmountMin = ""
                    filterAmountMax = ""
                    filterNote = ""
                    filterDateFrom = ""
                    filterDateTo = ""
                    showFilterDialog = false
                }) { Text("Clear all") }
            },
            title = { Text("Filter transactions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("All categories") },
                                onClick = { filterCategoryId = null; categoryExpanded = false },
                            )
                            state.categories.filter { !it.isArchived }.forEach { category ->
                                val parent = category.parentId?.let { categoriesById[it]?.name }
                                val label = if (parent != null) "$parent > ${category.name}" else category.name
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { filterCategoryId = category.id; categoryExpanded = false },
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = filterAmountMin,
                        onValueChange = { filterAmountMin = it },
                        label = { Text("Amount min") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = filterAmountMax,
                        onValueChange = { filterAmountMax = it },
                        label = { Text("Amount max") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = filterNote,
                        onValueChange = { filterNote = it },
                        label = { Text("Notes contain") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = filterDateFrom,
                        onValueChange = { filterDateFrom = it },
                        label = { Text("Date from (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = filterDateTo,
                        onValueChange = { filterDateTo = it },
                        label = { Text("Date to (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            },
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
    onAddCategory: () -> Unit = {},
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
        onAddCategory = onAddCategory,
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
    onAddCategory: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val accountsById = state.accounts.associateBy { it.id }
    val categoriesById = state.categories.associateBy { it.id }
    var typeExpanded by remember { mutableStateOf(false) }
    var accountExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var transferExpanded by remember { mutableStateOf(false) }
    var dateInput by remember(state.editingTransactionId, state.date) { mutableStateOf(state.date.toString()) }
    var showCalculator by remember { mutableStateOf(false) }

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

        OutlinedTextField(
            value = state.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Amount") },
            isError = state.amountError != null,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { showCalculator = true }) {
                    Icon(Icons.Filled.Calculate, contentDescription = "Calculator")
                }
            },
        )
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
            OutlinedButton(onClick = onAddCategory, modifier = Modifier.fillMaxWidth()) {
                Text("Add category")
            }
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
    }

    if (showCalculator) {
        AmountCalculatorDialog(
            initialValue = state.amountInput,
            onDismiss = { showCalculator = false },
            onApply = { value ->
                onAmountChange(value)
                showCalculator = false
            },
        )
    }
}

@Composable
private fun AmountCalculatorDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit,
) {
    var expression by remember { mutableStateOf(initialValue.ifBlank { "" }) }

    fun evaluateExpression(raw: String): String? {
        val s = raw.trim().replace(',', '.')
        if (s.isEmpty()) return null
        // Simple left-to-right? No, better standard precedence. Tiny evaluator.
        return try {
            val tokens = tokenizeCalc(s) ?: return null
            val value = evalCalc(tokens) ?: return null
            if (value.isNaN() || value.isInfinite() || value < 0) return null
            // format without trailing .0 where possible, keep up to 6 decimals
            val asLong = value.toLong()
            if (value == asLong.toDouble()) asLong.toString()
            else {
                val scaled = kotlin.math.round(value * 1_000_000.0) / 1_000_000.0
                if (scaled == scaled.toLong().toDouble()) scaled.toLong().toString()
                else scaled.toString().trimEnd('0').trimEnd('.')
            }
        } catch (_: Throwable) {
            null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calculator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = expression,
                    onValueChange = { expression = it },
                    label = { Text("Expression") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                val keys = listOf(
                    listOf("7", "8", "9", "/"),
                    listOf("4", "5", "6", "*"),
                    listOf("1", "2", "3", "-"),
                    listOf("0", ".", "C", "+"),
                )
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            OutlinedButton(
                                onClick = {
                                    expression = when (key) {
                                        "C" -> ""
                                        else -> expression + key
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) { Text(key) }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            if (expression.isNotEmpty()) expression = expression.dropLast(1)
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("⌫") }
                    OutlinedButton(
                        onClick = {
                            evaluateExpression(expression)?.let { expression = it }
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("=") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val result = evaluateExpression(expression) ?: expression.trim()
                if (result.isNotEmpty()) onApply(result)
                else onDismiss()
            }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun tokenizeCalc(input: String): List<String>? {
    val tokens = mutableListOf<String>()
    var i = 0
    while (i < input.length) {
        val c = input[i]
        when {
            c.isWhitespace() -> i++
            c.isDigit() || c == '.' -> {
                val start = i
                var dots = 0
                while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                    if (input[i] == '.') dots++
                    i++
                }
                if (dots > 1) return null
                tokens.add(input.substring(start, i))
            }
            c == '+' || c == '*' || c == '/' -> {
                tokens.add(c.toString()); i++
            }
            c == '-' -> {
                // unary minus if at start or after operator
                val prev = tokens.lastOrNull()
                if (prev == null || prev in setOf("+", "-", "*", "/", "(")) {
                    // read negative number
                    val start = i
                    i++
                    var dots = 0
                    var hasDigit = false
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dots++ else hasDigit = true
                        i++
                    }
                    if (!hasDigit) { tokens.add("-") } // binary minus
                    else if (dots > 1) return null
                    else tokens.add(input.substring(start, i))
                } else {
                    tokens.add("-"); i++
                }
            }
            else -> return null
        }
    }
    return tokens
}

private fun evalCalc(tokens: List<String>): Double? {
    // Shunting-yard to RPN, then eval
    val output = mutableListOf<String>()
    val ops = ArrayDeque<String>()
    fun prec(op: String) = when (op) { "+", "-" -> 1; "*", "/" -> 2; else -> 0 }
    for (t in tokens) {
        if (t.toDoubleOrNull() != null) output.add(t)
        else if (t in setOf("+", "-", "*", "/")) {
            while (ops.isNotEmpty() && prec(ops.last()) >= prec(t)) output.add(ops.removeLast())
            ops.addLast(t)
        } else return null
    }
    while (ops.isNotEmpty()) output.add(ops.removeLast())
    val stack = ArrayDeque<Double>()
    for (t in output) {
        val n = t.toDoubleOrNull()
        if (n != null) { stack.addLast(n); continue }
        if (stack.size < 2) return null
        val b = stack.removeLast()
        val a = stack.removeLast()
        val r = when (t) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b == 0.0) return null else a / b
            else -> return null
        }
        stack.addLast(r)
    }
    return if (stack.size == 1) stack.last() else null
}
