package com.myexpenseslite.presentation.onboarding

import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.CurrencyInfo

data class OnboardingUiState(
    val currencyCode: String = "USD",
    val currencySearchQuery: String = "",
    val availableCurrencies: List<CurrencyInfo> = CurrencyCatalog.all(),
    val accountName: String = "Main account",
    val starterCategories: List<String> = listOf("Food", "Transport", "Housing", "Utilities", "Health"),
    val newCategoryName: String = "",
    val isSaving: Boolean = false,
    val completed: Boolean = false,
    val error: String? = null,
) {
    val canComplete: Boolean
        get() = accountName.trim().isNotEmpty() &&
            starterCategories.any { it.trim().isNotEmpty() } &&
            !isSaving
}
