package com.myexpenseslite.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    init {
        observeTransactions()
        observeAccounts()
        observeCategories()
    }

    fun startCreate(
        type: TransactionType = TransactionType.EXPENSE,
        accountId: Long? = null,
    ) {
        _uiState.update {
            it.copy(
                editingTransactionId = null,
                type = type,
                amountInput = "",
                date = LocalDate.now(),
                accountId = accountId ?: it.accountId,
                categoryId = null,
                transferToAccountId = null,
                noteInput = "",
                amountError = null,
                accountError = null,
                categoryError = null,
                transferError = null,
            ).withDefaults().validated()
        }
    }

    fun startEdit(transaction: Transaction) {
        _uiState.update {
            it.copy(
                editingTransactionId = transaction.id,
                type = transaction.type,
                amountInput = transaction.amountMinor.formatPlain(),
                date = transaction.date,
                accountId = transaction.accountId,
                categoryId = transaction.categoryId,
                transferToAccountId = transaction.transferToAccountId,
                noteInput = transaction.note.orEmpty(),
                amountError = null,
                accountError = null,
                categoryError = null,
                transferError = null,
            ).validated()
        }
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.update {
            it.copy(
                type = type,
                categoryId = if (type == TransactionType.TRANSFER) null else it.categoryId,
                transferToAccountId = if (type == TransactionType.TRANSFER) it.transferToAccountId else null,
                categoryError = null,
                transferError = null,
            ).validated()
        }
    }

    fun onAmountChange(value: String) { _uiState.update { it.copy(amountInput = value, amountError = null).validated() } }
    fun onDateChange(value: LocalDate) { _uiState.update { it.copy(date = value).validated() } }
    fun onAccountChange(id: Long) { _uiState.update { it.copy(accountId = id, accountError = null).validated() } }
    fun onCategoryChange(id: Long?) { _uiState.update { it.copy(categoryId = id, categoryError = null).validated() } }
    fun onTransferToAccountChange(id: Long?) { _uiState.update { it.copy(transferToAccountId = id, transferError = null).validated() } }
    fun onNoteChange(value: String) { _uiState.update { it.copy(noteInput = value) } }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val amount = parseAmount(validated.amountInput) ?: return
        val accountId = validated.accountId ?: return
        val transaction = Transaction(
            id = validated.editingTransactionId ?: 0L,
            type = validated.type,
            amountMinor = amount,
            date = validated.date,
            accountId = accountId,
            categoryId = if (validated.type == TransactionType.TRANSFER) null else validated.categoryId,
            transferToAccountId = if (validated.type == TransactionType.TRANSFER) validated.transferToAccountId else null,
            note = validated.noteInput.trim().ifEmpty { null },
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                // Upsert through repository; budget overview recomputes from reactive flows.
                transactionRepository.upsert(transaction)
                _uiState.update {
                    it.copy(
                        editingTransactionId = null,
                        amountInput = "",
                        noteInput = "",
                        categoryId = null,
                        transferToAccountId = null,
                        amountError = null,
                        accountError = null,
                        categoryError = null,
                        transferError = null,
                        isSaving = false,
                    ).withDefaults().validated()
                }
            } catch (_: Throwable) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun onDelete(transaction: Transaction) {
        viewModelScope.launch {
            // Delete through repository; budget overview recomputes from reactive flows.
            transactionRepository.delete(transaction)
            _uiState.update { state ->
                if (state.editingTransactionId == transaction.id) state.copy(editingTransactionId = null).withDefaults() else state
            }
        }
    }

    private fun observeTransactions() {
        viewModelScope.launch {
            transactionRepository.observeTransactions().collectLatest { transactions ->
                _uiState.update { it.copy(transactions = transactions) }
            }
        }
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            accountRepository.observeAccounts().collectLatest { accounts ->
                _uiState.update { state ->
                    val selected = state.accountId?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull { !it.isArchived }?.id
                    state.copy(accounts = accounts, accountId = selected).validated()
                }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collectLatest { categories ->
                _uiState.update { state ->
                    val selectedCategory = state.categoryId?.takeIf { id -> categories.any { it.id == id } }
                    state.copy(categories = categories, categoryId = selectedCategory).validated()
                }
            }
        }
    }

    private fun TransactionsUiState.withDefaults(): TransactionsUiState =
        copy(accountId = accountId ?: accounts.firstOrNull()?.id)

    private fun TransactionsUiState.validated(): TransactionsUiState {
        val amount = parseAmount(amountInput)
        val hasAmount = amount != null && amount.cents > 0
        val hasAccount = accountId != null
        val categoryOk = type == TransactionType.TRANSFER || categoryId != null
        val transferOk = type != TransactionType.TRANSFER || (transferToAccountId != null && transferToAccountId != accountId)
        return copy(canSave = hasAmount && hasAccount && categoryOk && transferOk)
    }

    private fun TransactionsUiState.withValidationErrors(): TransactionsUiState {
        val amount = parseAmount(amountInput)
        val amountError = when {
            amountInput.trim().isEmpty() -> "Amount is required"
            amount == null || amount.cents <= 0 -> "Amount must be greater than 0"
            else -> null
        }
        val accountError = if (accountId == null) "Account is required" else null
        val categoryError = if (type != TransactionType.TRANSFER && categoryId == null) "Category is required" else null
        val transferError = if (type == TransactionType.TRANSFER) {
            when {
                transferToAccountId == null -> "Destination account is required"
                transferToAccountId == accountId -> "Destination account must differ"
                else -> null
            }
        } else null
        return copy(
            amountError = amountError,
            accountError = accountError,
            categoryError = categoryError,
            transferError = transferError,
            canSave = amountError == null && accountError == null && categoryError == null && transferError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val match = Regex("""^(\d+)(?:\.(\d{0,2}))?$""").matchEntire(trimmed) ?: return null
        val whole = match.groupValues[1].toLongOrNull() ?: return null
        val fracPart = match.groupValues[2]
        val frac = when (fracPart.length) {
            0 -> 0L
            1 -> (fracPart.toLongOrNull() ?: return null) * 10
            2 -> fracPart.toLongOrNull() ?: return null
            else -> return null
        }
        return MoneyMinor(whole * 100 + frac)
    }
}
