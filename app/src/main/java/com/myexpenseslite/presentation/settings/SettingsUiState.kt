package com.myexpenseslite.presentation.settings

import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.CurrencyInfo

data class SettingsUiState(
    val isExporting: Boolean = false,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val restartRequired: Boolean = false,
    val currencyCode: String = "USD",
    val currencyChangeLocked: Boolean = false,
    val currencyChangeLockReason: String? = null,
    val currencySearchQuery: String = "",
    val availableCurrencies: List<CurrencyInfo> = CurrencyCatalog.all(),
)
