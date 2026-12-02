package com.myexpenseslite.presentation.settings

import com.myexpenseslite.data.backup.BackupFrequency
import com.myexpenseslite.data.backup.BackupIntervalUnit
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.CurrencyInfo

data class SettingsUiState(
    val isExporting: Boolean = false,
    val isImporting: Boolean = false,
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
    // Automatic backups
    val backupEnabled: Boolean = false,
    val backupFrequency: BackupFrequency = BackupFrequency.DAILY,
    val backupCustomInterval: Int = 3,
    val backupCustomUnit: BackupIntervalUnit = BackupIntervalUnit.DAYS,
    val backupHour: Int = 2,
    val backupMinute: Int = 0,
    val backupRetention: Int = 7,
    val backupFolderName: String? = null,
    val backupLastRunLabel: String? = null,
    val backupLastMessage: String? = null,
    val backupLastFailed: Boolean = false,
    val hasPrivateBackup: Boolean = false,
    val latestPrivateBackupLabel: String? = null,
    val pendingFolderRestoreName: String? = null,
    val pendingFolderRestoreUri: String? = null,
)
