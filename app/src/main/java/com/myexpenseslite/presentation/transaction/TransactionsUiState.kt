package com.myexpenseslite.presentation.transaction

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val editingTransactionId: Long? = null,
    val editingOriginalAmount: MoneyMinor? = null,
    val editingOriginalCategoryId: Long? = null,
    val editingOriginalDate: java.time.LocalDate? = null,
    val editingTemplateId: Long? = null,
    val editingTemplateScheduledDate: LocalDate? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime? = null,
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
    // Budget feedback for an expense draft
    val applicableBudgets: List<ApplicableBudget> = emptyList(),
    val primaryImpact: BudgetImpact? = null,
    val secondaryParentImpact: BudgetImpact? = null,
    val overBudgetWarning: String? = null,
    // Summary / scope state
    val selectedScopeAccountId: Long? = null,
    val isGrandTotalSelected: Boolean = false,
    val showGrandTotal: Boolean = false,
    val activeAccountId: Long? = null,
    val scopedTransactions: List<Transaction> = emptyList(),
    val monthIncome: MoneyMinor = MoneyMinor.ZERO,
    val monthExpense: MoneyMinor = MoneyMinor.ZERO,
    val monthNet: MoneyMinor = MoneyMinor.ZERO,
    val monthStartBalance: MoneyMinor = MoneyMinor.ZERO,
    val monthExpensesToDate: MoneyMinor = MoneyMinor.ZERO,
    val leftToday: MoneyMinor = MoneyMinor.ZERO,
    val allTimeIncome: MoneyMinor = MoneyMinor.ZERO,
    val allTimeExpense: MoneyMinor = MoneyMinor.ZERO,
    val allTimeTransferred: MoneyMinor = MoneyMinor.ZERO,
    val openingBalance: MoneyMinor = MoneyMinor.ZERO,
    val currentBalance: MoneyMinor = MoneyMinor.ZERO,
    val currencyCode: String = "USD",
    // Reconcile / account actions
    val reconcileError: String? = null,
    val isReconciling: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null,
    val transactionSaved: Boolean = false,
)
