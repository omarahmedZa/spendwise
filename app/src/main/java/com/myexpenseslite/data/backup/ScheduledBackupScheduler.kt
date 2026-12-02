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
        runCatching {
            val workManager = WorkManager.getInstance(context)
            val pending = workManager.getWorkInfosByTag(TAG).get().any { info ->
                !info.state.isFinished
            }
            if (!pending) enqueueNext(now)
        }
    }

    fun reschedule(now: ZonedDateTime = ZonedDateTime.now()) {
        preferences.bumpScheduleGeneration()
        val workManager = WorkManager.getInstance(context)
        val cancellation = runCatching { workManager.cancelAllWorkByTag(TAG) }.getOrNull()
        if (cancellation == null) {
            if (preferences.enabled) enqueueNext(now)
        } else {
            // Enqueue only after the old chain is cancelled, otherwise the
            // cancellation can race with and remove the new request.
            cancellation.result.addListener(
                { if (preferences.enabled) enqueueNext(now) },
                androidx.core.content.ContextCompat.getMainExecutor(context),
            )
        }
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
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    companion object {
        const val TAG = "spendwise-scheduled-backup"
        private const val UNIQUE_PREFIX = "spendwise-backup-"
    }
}
