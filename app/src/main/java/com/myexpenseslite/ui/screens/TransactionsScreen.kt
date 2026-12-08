package com.myexpenseslite.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.myexpenseslite.ui.components.CategorySymbols
import com.myexpenseslite.ui.components.categoryLabels
import com.myexpenseslite.ui.components.GlassCard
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
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.myexpenseslite.ui.components.AccountBreakdown
import com.myexpenseslite.ui.components.AccountSummaryDropdown
import com.myexpenseslite.ui.components.BalancePoint
import com.myexpenseslite.ui.components.ChartPeriod
import com.myexpenseslite.ui.components.HistoryGraphDialog
import com.myexpenseslite.ui.components.PieChartDialog
import com.myexpenseslite.ui.components.PieSlice
import com.myexpenseslite.ui.components.RowSwatch
import com.myexpenseslite.ui.components.SpendwiseDateField
import com.myexpenseslite.ui.components.amountColor
import com.myexpenseslite.ui.components.chartPeriodRange
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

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
    var sortNewestFirst by rememberSaveable { mutableStateOf(true) }
    var showFilterDialog by rememberSaveable { mutableStateOf(false) }
    var filterCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var filterAmountMin by rememberSaveable { mutableStateOf("") }
    var filterAmountMax by rememberSaveable { mutableStateOf("") }
    var filterNote by rememberSaveable { mutableStateOf("") }
    var filterDateFrom by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var filterDateTo by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var chartPeriod by rememberSaveable { mutableStateOf(ChartPeriod.MONTH) }
    var chartCustomFrom by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var chartCustomTo by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var pendingDelete by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(state.actionMessage) {
        val message = state.actionMessage
        if (showReconcileDialog && (message == "Account reconciled." || message == "Account is already balanced.")) {
            showReconcileDialog = false
            reconcileInput = ""
            onClearReconcileError()
        }
    }

    val accountsById = remember(state.accounts) { state.accounts.associateBy { it.id } }
    val categoriesById = remember(state.categories) { state.categories.associateBy { it.id } }
    val categoryPaths = remember(state.categories) { categoryLabels(state.categories) }
    val selectedAccountName = when {
        state.isGrandTotalSelected -> "Grand Total"
        state.selectedScopeAccountId != null -> accountsById[state.selectedScopeAccountId]?.name ?: "Account"
        else -> state.accounts.firstOrNull()?.name ?: "No account"
    }

    val format: (MoneyMinor) -> String = remember(state.currencyCode) {
        { MoneyFormatter.formatPlain(it, CurrencyCatalog.get(state.currencyCode)) }
    }

    val accountBreakdowns = remember(state.accounts, state.transactions) {
        state.accounts.map { account ->
        var income = MoneyMinor.ZERO
        var expenses = MoneyMinor.ZERO
        var transfersIn = MoneyMinor.ZERO
        var transfersOut = MoneyMinor.ZERO
        state.transactions.forEach { tx ->
            when (tx.type) {
                TransactionType.INCOME -> if (tx.accountId == account.id) income += tx.amountMinor
                TransactionType.EXPENSE -> if (tx.accountId == account.id) expenses += tx.amountMinor
                TransactionType.TRANSFER -> {
                    if (tx.accountId == account.id) transfersOut += tx.amountMinor
                    if (tx.transferToAccountId == account.id) transfersIn += tx.amountMinor
                }
            }
        }
        AccountBreakdown(
            name = account.name,
            isArchived = account.isArchived,
            income = income,
            expenses = expenses,
            transfers = transfersIn - transfersOut,
            current = account.initialBalanceMinor + income - expenses + transfersIn - transfersOut,
        )
        }
    }

    val currency = remember(state.currencyCode) { CurrencyCatalog.get(state.currencyCode) }
    val minAmountCents = remember(filterAmountMin, currency) {
        filterAmountMin.trim().takeIf { it.isNotEmpty() }
            ?.let { MoneyFormatter.parseToMinor(it, currency.fractionDigits)?.cents }
    }
    val maxAmountCents = remember(filterAmountMax, currency) {
        filterAmountMax.trim().takeIf { it.isNotEmpty() }
            ?.let { MoneyFormatter.parseToMinor(it, currency.fractionDigits)?.cents }
    }
    val dateFrom = filterDateFrom
    val dateTo = filterDateTo
    val hasActiveFilters = filterCategoryId != null || filterNote.isNotBlank() || filterAmountMin.isNotBlank() ||
        filterAmountMax.isNotBlank() || filterDateFrom != null || filterDateTo != null

    val displayedTransactions = remember(
        state.scopedTransactions,
        sortNewestFirst,
        filterCategoryId,
        filterNote,
        minAmountCents,
        maxAmountCents,
        dateFrom,
        dateTo,
    ) {
        state.scopedTransactions
        .let { list ->
            val comparator = if (sortNewestFirst) {
                compareByDescending<Transaction> { it.date }
                    .thenByDescending { it.time ?: LocalTime.MIN }
                    .thenByDescending { it.id }
            } else {
                compareBy<Transaction> { it.date }
                    .thenBy { it.time ?: LocalTime.MIN }
                    .thenBy { it.id }
            }
            list.sortedWith(comparator)
        }
        .filter { tx ->
            val categoryOk = filterCategoryId == null || tx.categoryId == filterCategoryId
            val noteOk = filterNote.isBlank() || tx.note.orEmpty().contains(filterNote, ignoreCase = true)
            val amountOk = (minAmountCents == null || tx.amountMinor.cents >= minAmountCents) &&
                (maxAmountCents == null || tx.amountMinor.cents <= maxAmountCents)
            val dateOk = (dateFrom == null || !tx.date.isBefore(dateFrom)) &&
                (dateTo == null || !tx.date.isAfter(dateTo))
            categoryOk && noteOk && amountOk && dateOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 120.dp),
    ) {
        if (saved) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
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
        }
        item {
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
                                enabled = !state.isGrandTotalSelected &&
                                    state.selectedScopeAccountId != null &&
                                    accountsById[state.selectedScopeAccountId]?.isArchived != true,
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
                    transfers = state.allTimeTransferred,
                    currentBalance = state.currentBalance,
                    format = format,
                    accountBreakdowns = if (state.isGrandTotalSelected) accountBreakdowns else emptyList(),
                )
            }
        }
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }

        if (hasActiveFilters) {
            item {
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
                        filterDateFrom = null
                        filterDateTo = null
                    }) { Text("Clear") }
                }
            }
        }

        if (state.showGrandTotal) {
            item {
                val tabs: List<Pair<String, () -> Unit>> = state.accounts.map { acct ->
                    acct.name to { onSelectScopeAccount(acct.id) }
                } + ("Grand Total" to { onSelectGrandTotal() })
                val selectedIndex = when {
                    state.isGrandTotalSelected -> tabs.lastIndex
                    else -> state.accounts.indexOfFirst { it.id == state.selectedScopeAccountId }.takeIf { it >= 0 } ?: 0
                }.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
                if (tabs.size <= 4) {
                    TabRow(selectedTabIndex = selectedIndex) {
                        tabs.forEachIndexed { index, (label, onClick) ->
                            Tab(
                                selected = index == selectedIndex,
                                onClick = onClick,
                                text = { Text(label, maxLines = 1) },
                            )
                        }
                    }
                } else {
                    ScrollableTabRow(selectedTabIndex = selectedIndex, edgePadding = 0.dp) {
                        tabs.forEachIndexed { index, (label, onClick) ->
                            Tab(
                                selected = index == selectedIndex,
                                onClick = onClick,
                                text = { Text(label, maxLines = 1) },
                            )
                        }
                    }
                }
            }
        }

        item {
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
        }

        item {
            Text(
                "Transactions",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        if (displayedTransactions.isEmpty()) {
            item {
                Text(
                    "No transactions for this scope.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            displayedTransactions.groupBy { it.date }.forEach { (date, dayTransactions) ->
                item(key = "day-$date") { DayHeader(date) }
                items(dayTransactions, key = { "tx-${it.id}" }) { tx ->
                    val category = tx.categoryId?.let { categoriesById[it] }
                    val categoryPath = tx.categoryId?.let { categoryPaths[it] }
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
        val (rangeStart, rangeEnd) = chartPeriodRange(chartPeriod, today, chartCustomFrom, chartCustomTo)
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
                    val label = catId?.let { categoryPaths[it] } ?: "Uncategorized"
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
            categoryPaths[id]
        } ?: "All categories"
        val selectedCategoryIcon = filterCategoryId?.let { categoriesById[it]?.icon }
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
                    filterDateFrom = null
                    filterDateTo = null
                    showFilterDialog = false
                }) { Text("Clear all") }
            },
            title = { Text("Filter transactions") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            leadingIcon = selectedCategoryIcon?.let { key ->
                                {
                                    Icon(
                                        imageVector = CategorySymbols.iconFor(key),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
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
                                val label = categoryPaths[category.id] ?: category.name
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = CategorySymbols.iconFor(category.icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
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
                    SpendwiseDateField(
                        label = "Date from",
                        date = filterDateFrom,
                        onDateChange = { filterDateFrom = it },
                        optional = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SpendwiseDateField(
                        label = "Date to",
                        date = filterDateTo,
                        onDateChange = { filterDateTo = it },
                        optional = true,
                        modifier = Modifier.fillMaxWidth(),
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
            text = "Month start − spent · ${format(leftToday)}",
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
    val isRefund = tx.type == TransactionType.EXPENSE && tx.amountMinor.cents < 0L
    val color = if (isRefund) MaterialTheme.colorScheme.primary else amountColor(tx.type)
    val sign = when {
        isRefund -> "+"
        tx.type == TransactionType.EXPENSE -> "-"
        tx.type == TransactionType.INCOME -> "+"
        else -> ""
    }
    val displayAmount = if (isRefund) MoneyMinor(-tx.amountMinor.cents) else tx.amountMinor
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
                Icon(
                    imageVector = CategorySymbols.iconFor(categoryIcon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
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
                text = "$sign${format(displayAmount)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            if (tx.time != null) {
                Text(
                    text = tx.time.format(RowTimeFormatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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

private val RowTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
private val DayHeaderFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy")

@Composable
private fun DayHeader(date: LocalDate) {
    val today = LocalDate.now()
    val label = when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DayHeaderFormatter)
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}
