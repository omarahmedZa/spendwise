package com.myexpenseslite.presentation.settings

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
)
