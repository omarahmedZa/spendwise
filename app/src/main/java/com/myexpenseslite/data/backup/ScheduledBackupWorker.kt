package com.myexpenseslite.data.backup

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.ZonedDateTime

@HiltWorker
class ScheduledBackupWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val backupRunner: BackupRunner,
    private val preferences: BackupPreferences,
    private val scheduler: ScheduledBackupScheduler,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!preferences.enabled) return Result.success()

        val now = ZonedDateTime.now()
        val generation = preferences.scheduleGeneration
        if (RestoreRestartState.isRestartRequired()) {
            preferences.recordResult(
                atMillis = now.toInstant().toEpochMilli(),
                message = "Skipped: restart the app after restoring a backup.",
                failed = false,
            )
            if (preferences.scheduleGeneration == generation) scheduler.enqueueNext(now)
            return Result.success()
        }

        backupRunner.run(now)
        if (preferences.scheduleGeneration == generation) scheduler.enqueueNext(now)
        return Result.success()
    }
}
