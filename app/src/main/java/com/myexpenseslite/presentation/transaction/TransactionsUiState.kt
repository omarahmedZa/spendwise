package com.myexpenseslite.presentation.transaction

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val editingTransactionId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val date: LocalDate = LocalDate.now(),
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val noteInput: String = "",
    val amountError: String? = null,
    val accountError: String? = null,
    val categoryError: String? = null,
    val transferError: String? = null,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
)
