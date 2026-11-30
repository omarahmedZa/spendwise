package com.myexpenseslite.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.presentation.onboarding.OnboardingUiState
import com.myexpenseslite.presentation.onboarding.OnboardingViewModel

@Composable
fun OnboardingScreen(
    onCompleted: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.completed) {
        if (state.completed) onCompleted()
    }
    OnboardingContent(
        state = state,
        onCurrencySelect = viewModel::onCurrencySelect,
        onAccountNameChange = viewModel::onAccountNameChange,
        onStarterCategoryChange = viewModel::onStarterCategoryChange,
        onRemoveStarterCategory = viewModel::onRemoveStarterCategory,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChange,
        onAddStarterCategory = viewModel::onAddStarterCategory,
        onComplete = viewModel::completeOnboarding,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onCurrencySelect: (String) -> Unit,
    onAccountNameChange: (String) -> Unit,
    onStarterCategoryChange: (Int, String) -> Unit,
    onRemoveStarterCategory: (Int) -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onAddStarterCategory: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currencyExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Welcome to MyExpenses-lite", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Set up your currency, default account, and starter categories to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Currency", style = MaterialTheme.typography.titleMedium)
        ExposedDropdownMenuBox(
            expanded = currencyExpanded,
            onExpandedChange = { currencyExpanded = !currencyExpanded },
        ) {
            OutlinedTextField(
                value = state.currencyCode,
                onValueChange = {},
                readOnly = true,
                label = { Text("Currency") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .semantics { contentDescription = "Currency selection" },
            )
            ExposedDropdownMenu(
                expanded = currencyExpanded,
                onDismissRequest = { currencyExpanded = false },
            ) {
                state.availableCurrencies.forEach { code ->
                    DropdownMenuItem(
                        text = { Text(code) },
                        onClick = {
                            onCurrencySelect(code)
                            currencyExpanded = false
                        },
                    )
                }
            }
        }

        Text("Default account", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = state.accountName,
            onValueChange = onAccountNameChange,
            label = { Text("Account name") },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Default account name" },
            singleLine = true,
        )

        Text("Starter categories", style = MaterialTheme.typography.titleMedium)
        state.starterCategories.forEachIndexed { index, name ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { onStarterCategoryChange(index, it) },
                    label = { Text("Category ${index + 1}") },
                    modifier = Modifier.weight(1f).semantics { contentDescription = "Starter category ${index + 1}" },
                    singleLine = true,
                )
                OutlinedButton(
                    onClick = { onRemoveStarterCategory(index) },
                    modifier = Modifier.semantics { contentDescription = "Remove category ${index + 1}" },
                ) {
                    Text("Remove")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.newCategoryName,
                onValueChange = onNewCategoryNameChange,
                label = { Text("New category") },
                modifier = Modifier.weight(1f).semantics { contentDescription = "New starter category name" },
                singleLine = true,
            )
            OutlinedButton(
                onClick = onAddStarterCategory,
                enabled = state.newCategoryName.trim().isNotEmpty(),
            ) {
                Text("Add")
            }
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onComplete,
            enabled = state.canComplete,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Complete onboarding" },
        ) {
            Text(if (state.isSaving) "Setting up..." else "Get started")
        }
    }
}
