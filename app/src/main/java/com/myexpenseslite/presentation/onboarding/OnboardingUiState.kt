package com.myexpenseslite.presentation.onboarding

data class OnboardingUiState(
    val currencyCode: String = "USD",
    val availableCurrencies: List<String> = listOf("USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "INR"),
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
