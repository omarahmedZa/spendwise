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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.presentation.account.AccountsUiState
import com.myexpenseslite.presentation.account.AccountsViewModel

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
    onStartCreate: () -> Unit,
    onEdit: (Account) -> Unit,
    onArchive: (Account) -> Unit,
    onUnarchive: (Account) -> Unit,
    onDelete: (Account) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Accounts", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = onStartCreate) { Text("New account") }
        OutlinedTextField(value = state.nameInput, onValueChange = onNameChange, label = { Text("Name") }, isError = state.nameError != null, modifier = Modifier.fillMaxWidth())
        state.nameError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(value = state.initialBalanceInput, onValueChange = onBalanceChange, label = { Text("Initial balance") }, isError = state.balanceError != null, modifier = Modifier.fillMaxWidth())
        state.balanceError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = onSave, enabled = state.canSave && !state.isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.editingAccountId == null) "Add account" else "Save account")
        }
        state.accounts.forEach { account ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (account.isArchived) "${account.name} (Archived)" else account.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text("Initial: ${MoneyFormatter.formatPlain(account.initialBalanceMinor, CurrencyCatalog.get(state.currencyCode))}")
                    if (account.isArchived) {
                        Text("Archived — hidden from new-entry pickers", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(account) }) { Text("Edit") }
                        if (account.isArchived) {
                            OutlinedButton(onClick = { onUnarchive(account) }) { Text("Unarchive") }
                        } else {
                            OutlinedButton(onClick = { onArchive(account) }) { Text("Archive") }
                        }
                        OutlinedButton(onClick = { onDelete(account) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}
