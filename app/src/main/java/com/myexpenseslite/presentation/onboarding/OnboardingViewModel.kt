package com.myexpenseslite.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OnboardingUiState(
            currencyCode = userPreferencesRepository.getCurrencyCode(),
            availableCurrencies = CurrencyCatalog.all(),
        )
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onCurrencySelect(currencyCode: String) {
        _uiState.update { it.copy(currencyCode = currencyCode, balanceError = null) }
    }

    fun onCurrencySearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                currencySearchQuery = query,
                availableCurrencies = CurrencyCatalog.search(query),
            )
        }
    }

    fun onAccountNameChange(name: String) {
        _uiState.update { it.copy(accountName = name, error = null) }
    }

    fun onInitialBalanceChange(value: String) {
        _uiState.update { it.copy(initialBalanceInput = value, balanceError = null, error = null) }
    }

    fun onStarterCategoryChange(index: Int, name: String) {
        _uiState.update { state ->
            val updated = state.starterCategories.toMutableList()
            if (index in updated.indices) updated[index] = name
            state.copy(starterCategories = updated, error = null)
        }
    }

    fun onRemoveStarterCategory(index: Int) {
        _uiState.update { state ->
            val updated = state.starterCategories.toMutableList()
            if (index in updated.indices) updated.removeAt(index)
            state.copy(starterCategories = updated)
        }
    }

    fun onNewCategoryNameChange(name: String) {
        _uiState.update { it.copy(newCategoryName = name) }
    }

    fun onAddStarterCategory() {
        val name = _uiState.value.newCategoryName.trim()
        if (name.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                starterCategories = state.starterCategories + name,
                newCategoryName = "",
                error = null,
            )
        }
    }

    fun completeOnboarding() {
        val state = _uiState.value
        if (state.isSaving) return
        val balance = MoneyFormatter.parseToMinor(
            state.initialBalanceInput,
            CurrencyCatalog.get(state.currencyCode),
        )
        if (balance == null) {
            _uiState.update { it.copy(balanceError = "Invalid amount", error = null) }
            return
        }
        if (state.accountName.trim().isEmpty()) {
            _uiState.update { it.copy(balanceError = null, error = "Account name is required.") }
            return
        }
        if (state.starterCategories.none { it.trim().isNotEmpty() }) {
            _uiState.update { it.copy(balanceError = null, error = "Add at least one category.") }
            return
        }
        if (!state.canComplete) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                if (userPreferencesRepository.isOnboardingCompleted()) {
                    _uiState.update { it.copy(isSaving = false, completed = true) }
                    return@launch
                }

                val accountName = state.accountName.trim()
                val existingAccounts = accountRepository.observeAccounts().first()
                if (existingAccounts.none { it.name.equals(accountName, ignoreCase = true) }) {
                    accountRepository.upsert(
                        Account(name = accountName, initialBalanceMinor = balance),
                    )
                }

                val desiredCategories = state.starterCategories
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                val existingCategoryNames = categoryRepository.observeCategories()
                    .first()
                    .map { it.name.trim().lowercase() }
                    .toSet()
                desiredCategories.forEach { name ->
                    if (name.lowercase() !in existingCategoryNames) {
                        categoryRepository.upsert(Category(name = name, icon = Category.defaultIconFor(name)))
                    }
                }

                userPreferencesRepository.setOnboardingCompleted(state.currencyCode)
                _uiState.update { it.copy(isSaving = false, completed = true) }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = t.message?.takeIf { m -> m.isNotBlank() } ?: "Failed to complete onboarding.",
                    )
                }
            }
        }
    }
}
