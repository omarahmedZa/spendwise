package com.myexpenseslite.presentation.onboarding

import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.CurrencyInfo
import com.myexpenseslite.domain.model.MoneyFormatter

data class OnboardingUiState(
    val currencyCode: String = "USD",
    val currencySearchQuery: String = "",
    val availableCurrencies: List<CurrencyInfo> = CurrencyCatalog.all(),
    val accountName: String = "Main account",
    val initialBalanceInput: String = "0",
    val starterCategories: List<String> = listOf("Food", "Transport", "Housing", "Utilities", "Health"),
    val newCategoryName: String = "",
    val isSaving: Boolean = false,
    val completed: Boolean = false,
    val balanceError: String? = null,
    val error: String? = null,
) {
    val canComplete: Boolean
        get() = accountName.trim().isNotEmpty() &&
            starterCategories.any { it.trim().isNotEmpty() } &&
            MoneyFormatter.parseToMinor(initialBalanceInput, CurrencyCatalog.get(currencyCode)) != null &&
            !isSaving
}
