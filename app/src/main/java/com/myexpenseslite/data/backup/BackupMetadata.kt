package com.myexpenseslite.data.backup

data class BackupMetadata(
    val schemaVersion: Int,
    val exportedAt: String,
    val currencyCode: String? = null,
)
