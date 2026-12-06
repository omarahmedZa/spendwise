package com.myexpenseslite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.presentation.onboarding.OnboardingUiState
import com.myexpenseslite.presentation.onboarding.OnboardingViewModel
import com.myexpenseslite.ui.components.GlassPageSurface

@Composable
fun OnboardingScreen(
    onCompleted: () -> Unit,
    onRestoreBackup: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.completed) {
        if (state.completed) onCompleted()
    }
    OnboardingContent(
        state = state,
        onRestoreBackup = onRestoreBackup,
        onCurrencySelect = viewModel::onCurrencySelect,
        onCurrencySearchQueryChange = viewModel::onCurrencySearchQueryChange,
        onAccountNameChange = viewModel::onAccountNameChange,
        onInitialBalanceChange = viewModel::onInitialBalanceChange,
        onStarterCategoryChange = viewModel::onStarterCategoryChange,
        onRemoveStarterCategory = viewModel::onRemoveStarterCategory,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChange,
        onAddStarterCategory = viewModel::onAddStarterCategory,
        onComplete = viewModel::completeOnboarding,
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onCurrencySelect: (String) -> Unit,
    onCurrencySearchQueryChange: (String) -> Unit,
    onAccountNameChange: (String) -> Unit,
    onInitialBalanceChange: (String) -> Unit,
    onStarterCategoryChange: (Int, String) -> Unit,
    onRemoveStarterCategory: (Int) -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onAddStarterCategory: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    onRestoreBackup: () -> Unit = {},
) {
    var currencyPickerOpen by rememberSaveable { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(currencyPickerOpen) {
        if (currencyPickerOpen) searchFocusRequester.requestFocus()
    }

    GlassPageSurface(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Welcome to Spendwise",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onRestoreBackup,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.70f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Filled.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("Restore", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text(
            "Set up your currency, default account, and starter categories to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Currency", style = MaterialTheme.typography.titleMedium)
        val selectedCurrency = CurrencyCatalog.get(state.currencyCode)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = "${selectedCurrency.code} - ${selectedCurrency.displayName}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Currency") },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            // Transparent overlay so a tap opens the picker; a read-only text field
            // consumes its own clicks, so the overlay must sit on top of it.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        currencyPickerOpen = !currencyPickerOpen
                        onCurrencySearchQueryChange("")
                    }
                    .semantics { contentDescription = "Currency selection" },
            )
        }

        if (currencyPickerOpen) {
            OutlinedTextField(
                value = state.currencySearchQuery,
                onValueChange = onCurrencySearchQueryChange,
                label = { Text("Search currencies") },
                placeholder = { Text("Code or name, e.g. EUR") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            currencyPickerOpen = false
                            onCurrencySearchQueryChange("")
                        },
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close currency search")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(searchFocusRequester)
                    .semantics { contentDescription = "Currency search" },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search,
                ),
            )
            if (state.availableCurrencies.isEmpty()) {
                Text(
                    "No currencies match \"${state.currencySearchQuery}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                ) {
                    items(state.availableCurrencies, key = { it.code }) { currency ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCurrencySelect(currency.code)
                                    currencyPickerOpen = false
                                    onCurrencySearchQueryChange("")
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${currency.code} - ${currency.displayName}")
                            Text(
                                currency.symbol,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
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
        OutlinedTextField(
            value = state.initialBalanceInput,
            onValueChange = onInitialBalanceChange,
            label = { Text("Opening balance (${state.currencyCode})") },
            isError = state.balanceError != null,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Opening balance" },
            singleLine = true,
        )
        state.balanceError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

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
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Complete onboarding" },
        ) {
            Text(if (state.isSaving) "Setting up..." else "Get started")
        }
        }
    }
}
