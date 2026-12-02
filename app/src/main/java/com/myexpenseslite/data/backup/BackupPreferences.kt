package com.myexpenseslite.data.backup

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

enum class BackupFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    CUSTOM("Custom"),
}

enum class BackupIntervalUnit(val label: String) {
    DAYS("days"),
    WEEKS("weeks"),
    MONTHS("months"),
}

@Singleton
class BackupPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var enabled: Boolean
        // On by default; an explicitly stored false is still respected.
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    var frequency: BackupFrequency
        get() = prefs.getString(KEY_FREQUENCY, null)
            ?.let { runCatching { BackupFrequency.valueOf(it) }.getOrNull() }
            ?: BackupFrequency.DAILY
        set(value) = prefs.edit().putString(KEY_FREQUENCY, value.name).apply()

    var customInterval: Int
        get() = prefs.getInt(KEY_CUSTOM_INTERVAL, DEFAULT_INTERVAL).coerceIn(1, 365)
        set(value) = prefs.edit().putInt(KEY_CUSTOM_INTERVAL, value.coerceIn(1, 365)).apply()

    var customUnit: BackupIntervalUnit
        get() = prefs.getString(KEY_CUSTOM_UNIT, null)
            ?.let { runCatching { BackupIntervalUnit.valueOf(it) }.getOrNull() }
            ?: BackupIntervalUnit.DAYS
        set(value) = prefs.edit().putString(KEY_CUSTOM_UNIT, value.name).apply()

    var hour: Int
        get() = prefs.getInt(KEY_HOUR, DEFAULT_HOUR).coerceIn(0, 23)
        set(value) = prefs.edit().putInt(KEY_HOUR, value.coerceIn(0, 23)).apply()

    var minute: Int
        get() = prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE).coerceIn(0, 59)
        set(value) = prefs.edit().putInt(KEY_MINUTE, value.coerceIn(0, 59)).apply()

    var retention: Int
        get() = prefs.getInt(KEY_RETENTION, DEFAULT_RETENTION).coerceIn(1, 50)
        set(value) = prefs.edit().putInt(KEY_RETENTION, value.coerceIn(1, 50)).apply()

    var folderUri: String?
        get() = prefs.getString(KEY_FOLDER_URI, null)
        set(value) = prefs.edit().putString(KEY_FOLDER_URI, value).apply()

    var anchorEpochDay: Long
        get() = prefs.getLong(KEY_ANCHOR, LocalDate.now().toEpochDay())
        set(value) = prefs.edit().putLong(KEY_ANCHOR, value).apply()

    var scheduleGeneration: Long
        get() = prefs.getLong(KEY_GENERATION, 0L)
        set(value) = prefs.edit().putLong(KEY_GENERATION, value).apply()

    fun bumpScheduleGeneration(): Long {
        val next = scheduleGeneration + 1L
        scheduleGeneration = next
        return next
    }

    var lastBackupAtMillis: Long
        get() = prefs.getLong(KEY_LAST_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_AT, value).apply()

    var lastBackupMessage: String?
        get() = prefs.getString(KEY_LAST_MESSAGE, null)
        set(value) = prefs.edit().putString(KEY_LAST_MESSAGE, value).apply()

    var lastBackupFailed: Boolean
        get() = prefs.getBoolean(KEY_LAST_FAILED, false)
        set(value) = prefs.edit().putBoolean(KEY_LAST_FAILED, value).apply()

    var lastBackupWasPrivateOnly: Boolean
        get() = prefs.getBoolean(KEY_LAST_PRIVATE_ONLY, false)
        set(value) = prefs.edit().putBoolean(KEY_LAST_PRIVATE_ONLY, value).apply()

    fun recordResult(atMillis: Long, message: String, failed: Boolean, privateOnly: Boolean = false) {
        prefs.edit()
            .putLong(KEY_LAST_AT, atMillis)
            .putString(KEY_LAST_MESSAGE, message)
            .putBoolean(KEY_LAST_FAILED, failed)
            .putBoolean(KEY_LAST_PRIVATE_ONLY, privateOnly)
            .apply()
    }

    fun resetAnchor(date: LocalDate = LocalDate.now()) {
        anchorEpochDay = date.toEpochDay()
    }

    fun ensureAnchor(date: LocalDate = LocalDate.now()) {
        if (!prefs.contains(KEY_ANCHOR)) {
            anchorEpochDay = date.toEpochDay()
        }
    }

    companion object {
        private const val PREFS_NAME = "spendwise_backup"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_FREQUENCY = "frequency"
        private const val KEY_CUSTOM_INTERVAL = "custom_interval"
        private const val KEY_CUSTOM_UNIT = "custom_unit"
        private const val KEY_HOUR = "hour"
        private const val KEY_MINUTE = "minute"
        private const val KEY_RETENTION = "retention"
        private const val KEY_FOLDER_URI = "folder_uri"
        private const val KEY_ANCHOR = "anchor_epoch_day"
        private const val KEY_GENERATION = "schedule_generation"
        private const val KEY_LAST_AT = "last_at"
        private const val KEY_LAST_MESSAGE = "last_message"
        private const val KEY_LAST_FAILED = "last_failed"
        private const val KEY_LAST_PRIVATE_ONLY = "last_private_only"

        private const val DEFAULT_INTERVAL = 3
        private const val DEFAULT_HOUR = 2
        private const val DEFAULT_MINUTE = 0
        private const val DEFAULT_RETENTION = 7
    }
}
