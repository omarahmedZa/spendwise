package com.myexpenseslite.data.backup

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduledBackupScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: BackupPreferences,
) {

    fun ensureScheduled(now: ZonedDateTime = ZonedDateTime.now()) {
        if (!preferences.enabled) return
        val workManager = WorkManager.getInstance(context)
        val pending = runCatching {
            workManager.getWorkInfosByTag(TAG).get().any { info ->
                !info.state.isFinished
            }
        }.getOrDefault(false)
        if (!pending) enqueueNext(now)
    }

    fun reschedule(now: ZonedDateTime = ZonedDateTime.now()) {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
        if (preferences.enabled) enqueueNext(now)
    }

    fun enqueueNext(now: ZonedDateTime = ZonedDateTime.now()) {
        if (!preferences.enabled) return
        preferences.ensureAnchor(now.toLocalDate())
        val anchor = LocalDate.ofEpochDay(preferences.anchorEpochDay)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = anchor,
            frequency = preferences.frequency,
            customInterval = preferences.customInterval,
            customUnit = preferences.customUnit,
            hour = preferences.hour,
            minute = preferences.minute,
        )
        val delayMillis = Duration.between(now, next).toMillis().coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ScheduledBackupWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "$UNIQUE_PREFIX${next.toInstant().toEpochMilli()}",
            ExistingWorkPolicy.KEEP,
            request,
        )
    }

    companion object {
        const val TAG = "spendwise-scheduled-backup"
        private const val UNIQUE_PREFIX = "spendwise-backup-"
    }
}
