package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.presentation.transaction.TransactionsUiState
import com.myexpenseslite.presentation.transaction.TransactionsViewModel
import java.time.LocalDate

@Composable
fun TransactionsScreen(
    initialType: TransactionType? = null,
    initialAccountId: Long? = null,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(initialType, initialAccountId) {
        if (initialType != null) {
            viewModel.startCreate(type = initialType, accountId = initialAccountId)
        }
    }
    TransactionsContent(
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
fun TransactionsContent(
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

        state.transactions.forEach { tx ->
            TransactionCard(tx = tx, accountName = accountsById[tx.accountId]?.name, categoryName = tx.categoryId?.let { categoriesById[it]?.displayName() }, transferToName = tx.transferToAccountId?.let { accountsById[it]?.name }, onEdit = { onEdit(tx); dateInput = tx.date.toString() }, onDelete = { onDelete(tx) })
        }
    }
}

@Composable
private fun TransactionCard(
    tx: Transaction,
    accountName: String?,
    categoryName: String?,
    transferToName: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${tx.type} ${tx.amountMinor.formatPlain()}", style = MaterialTheme.typography.titleMedium)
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
