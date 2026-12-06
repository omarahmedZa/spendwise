package com.myexpenseslite.presentation.account

import com.myexpenseslite.domain.model.Account

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    val accountBalances: List<AccountBalance> = emptyList(),
    val isEditorOpen: Boolean = false,
    val editingAccountId: Long? = null,
    val nameInput: String = "",
    val initialBalanceInput: String = "0.00",
    val nameError: String? = null,
    val balanceError: String? = null,
    val currencyCode: String = "USD",
    val actionError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
)
