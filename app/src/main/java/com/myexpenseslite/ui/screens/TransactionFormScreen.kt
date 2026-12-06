package com.myexpenseslite.ui.screens

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.Button
import com.myexpenseslite.ui.components.CategorySymbols
import com.myexpenseslite.ui.components.GlassCard
import com.myexpenseslite.ui.components.categoryLabels
import com.myexpenseslite.ui.components.isGlassTheme
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.transaction.TransactionsUiState
import com.myexpenseslite.presentation.transaction.TransactionsViewModel
import com.myexpenseslite.ui.components.SpendwiseDateField
import com.myexpenseslite.ui.components.SpendwiseTimeField
import java.time.LocalDate
import java.time.LocalTime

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
    onBack: () -> Unit = {},
    onAddCategory: () -> Unit = {},
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(editTransactionId) {
        if (editTransactionId != null) viewModel.loadForEdit(editTransactionId)
    }
    LaunchedEffect(
        initialType,
        initialAccountId,
        initialAmountInput,
        initialCategoryId,
        initialTransferToAccountId,
        initialNote,
        editTransactionId,
    ) {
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
        onTimeChange = viewModel::onTimeChange,
        onAccountChange = viewModel::onAccountChange,
        onCategoryChange = viewModel::onCategoryChange,
        onTransferToAccountChange = viewModel::onTransferToAccountChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onBack = onBack,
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
    onTimeChange: (LocalTime?) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onTransferToAccountChange: (Long?) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onAddCategory: () -> Unit = {},
) {
    val currency = CurrencyCatalog.get(state.currencyCode)
    var accountExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    val categoryPaths = remember(state.categories) { categoryLabels(state.categories) }
    var transferExpanded by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }
    val isEditing = state.editingTransactionId != null

    BackHandler(enabled = state.isSaving) { }
    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit transaction" else "New transaction") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isGlassTheme()) Color.Transparent else MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !state.isSaving) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(if (state.isSaving) "Saving..." else if (isEditing) "Save transaction" else "Add transaction")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val types = TransactionType.entries
                types.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = state.type == type,
                        onClick = { onTypeChange(type) },
                        shape = SegmentedButtonDefaults.itemShape(index, types.size),
                        label = {
                            Text(
                                when (type) {
                                    TransactionType.EXPENSE -> "Expense"
                                    TransactionType.INCOME -> "Income"
                                    TransactionType.TRANSFER -> "Transfer"
                                },
                            )
                        },
                    )
                }
            }

            OutlinedTextField(
                value = state.amountInput,
                onValueChange = onAmountChange,
                label = { Text("Amount") },
                leadingIcon = { Text(currency.symbol, style = MaterialTheme.typography.titleMedium) },
                isError = state.amountError != null,
                supportingText = state.amountError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingIcon = {
                    IconButton(onClick = { showCalculator = true }) {
                        Icon(Icons.Filled.Calculate, contentDescription = "Calculator")
                    }
                },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Amount" },
                singleLine = true,
            )

            if (state.type == TransactionType.EXPENSE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val refund = state.amountInput.trim().startsWith("-")
                    FilterChip(
                        selected = refund,
                        onClick = {
                            val raw = state.amountInput.trim()
                            onAmountChange(
                                if (raw.startsWith("-")) raw.removePrefix("-") else "-$raw",
                            )
                        },
                        label = { Text("Refund") },
                    )
                    Text(
                        "Negative expense, reduces category spending",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpendwiseDateField(
                    label = "Date",
                    date = state.date,
                    onDateChange = { it?.let(onDateChange) },
                    modifier = Modifier.weight(1.5f),
                )
                SpendwiseTimeField(
                    label = "Time",
                    time = state.time,
                    onTimeChange = onTimeChange,
                    modifier = Modifier.weight(1f),
                )
            }

            SelectorField(
                label = "Account",
                options = state.accounts
                    .filter {
                        !it.isArchived ||
                            (state.editingTransactionId != null && it.id == state.accountId)
                    }
                    .map { it.id to if (it.isArchived) "${it.name} (Archived)" else it.name },
                selectedId = state.accountId,
                onSelect = onAccountChange,
                isError = state.accountError != null,
                supportingText = state.accountError,
                expanded = accountExpanded,
                onExpandedChange = { accountExpanded = it },
            )

            if (state.type != TransactionType.TRANSFER) {
                SelectorField(
                    label = "Category",
                    options = state.categories
                        .filter { !it.isArchived || it.id == state.categoryId }
                        .map { category ->
                            val label = categoryPaths[category.id] ?: category.displayName()
                            category.id to if (category.isArchived) "$label (Archived)" else label
                        },
                    selectedId = state.categoryId,
                    onSelect = onCategoryChange,
                    isError = state.categoryError != null,
                    supportingText = state.categoryError,
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it },
                    optionIcon = { id -> state.categories.firstOrNull { it.id == id }?.icon },
                )
                OutlinedButton(onClick = onAddCategory, modifier = Modifier.fillMaxWidth()) {
                    Text("Add category")
                }
            } else {
                SelectorField(
                    label = "Transfer to",
                    options = state.accounts
                        .filter { it.id != state.accountId && (!it.isArchived || it.id == state.transferToAccountId) }
                        .map { it.id to if (it.isArchived) "${it.name} (Archived)" else it.name },
                    selectedId = state.transferToAccountId,
                    onSelect = onTransferToAccountChange,
                    isError = state.transferError != null,
                    supportingText = state.transferError,
                    expanded = transferExpanded,
                    onExpandedChange = { transferExpanded = it },
                )
            }

            OutlinedTextField(
                value = state.noteInput,
                onValueChange = onNoteChange,
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            if (state.type == TransactionType.EXPENSE && state.applicableBudgets.isNotEmpty()) {
                BudgetImpactCard(
                    state = state,
                    format = { MoneyFormatter.formatPlain(it, currency) },
                )
            }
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
private fun BudgetImpactCard(
    state: TransactionsUiState,
    format: (MoneyMinor) -> String,
) {
    val primary = state.applicableBudgets.firstOrNull { it.scope == BudgetScope.DIRECT }
        ?: state.applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
    val secondary = if (primary?.scope == BudgetScope.DIRECT) {
        state.applicableBudgets.firstOrNull { it.scope == BudgetScope.ANCESTOR_ROLLUP }
    } else {
        null
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Budget impact", style = MaterialTheme.typography.titleSmall)
            primary?.let {
                BudgetImpactLine(
                    budget = it,
                    impact = state.primaryImpact,
                    format = format,
                )
            }
            secondary?.takeIf { it.budget.id != primary?.budget?.id }?.let {
                BudgetImpactLine(
                    budget = it,
                    impact = state.secondaryParentImpact,
                    format = format,
                    prefix = "Parent: ",
                )
            }
            state.overBudgetWarning?.let { warning ->
                Text(
                    warning,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun BudgetImpactLine(
    budget: ApplicableBudget,
    impact: BudgetImpact?,
    format: (MoneyMinor) -> String,
    prefix: String = "",
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = CategorySymbols.iconFor(budget.category.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                "$prefix${budget.category.displayName()}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (impact != null) {
            Text(
                "After this: ${format(impact.remainingAfter)} remaining" +
                    if (impact.isOverBudget) " (over by ${format(impact.overBy)})" else "",
                style = MaterialTheme.typography.bodySmall,
                color = if (impact.isOverBudget) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorField(
    label: String,
    options: List<Pair<Long, String>>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    isError: Boolean,
    supportingText: String?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    optionIcon: ((Long) -> String?)? = null,
) {
    val selectedName = options.firstOrNull { it.first == selectedId }?.second ?: ""
    val selectedIcon = if (optionIcon != null && selectedId != null) optionIcon(selectedId) else null

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = isError,
            supportingText = supportingText?.let { { Text(it) } },
            leadingIcon = selectedIcon?.let { key ->
                {
                    Icon(
                        imageVector = CategorySymbols.iconFor(key),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .semantics { contentDescription = label },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            options.forEach { (id, name) ->
                val iconKey = optionIcon?.invoke(id)
                DropdownMenuItem(
                    text = { Text(name) },
                    leadingIcon = iconKey?.let { key ->
                        {
                            Icon(
                                imageVector = CategorySymbols.iconFor(key),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    onClick = {
                        onSelect(id)
                        onExpandedChange(false)
                    },
                )
            }
        }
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
        return try {
            val tokens = tokenizeCalc(s) ?: return null
            val value = evalCalc(tokens) ?: return null
            if (value.isNaN() || value.isInfinite() || value < 0) return null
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

    androidx.compose.material3.AlertDialog(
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
                val prev = tokens.lastOrNull()
                if (prev == null || prev in setOf("+", "-", "*", "/", "(")) {
                    val start = i
                    i++
                    var dots = 0
                    var hasDigit = false
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dots++ else hasDigit = true
                        i++
                    }
                    if (!hasDigit) { tokens.add("-") }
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
