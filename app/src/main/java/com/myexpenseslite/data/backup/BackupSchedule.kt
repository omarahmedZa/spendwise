package com.myexpenseslite.data.backup

import java.time.LocalDate
import java.time.ZonedDateTime

object BackupSchedule {

    fun nextRun(
        now: ZonedDateTime,
        anchor: LocalDate,
        frequency: BackupFrequency,
        customInterval: Int,
        customUnit: BackupIntervalUnit,
        hour: Int,
        minute: Int,
    ): ZonedDateTime {
        val interval = customInterval.coerceAtLeast(1)
        var step = 0L
        while (step < MAX_STEPS) {
            val date = when (frequency) {
                BackupFrequency.DAILY -> anchor.plusDays(step)
                BackupFrequency.WEEKLY -> anchor.plusWeeks(step)
                BackupFrequency.MONTHLY -> anchor.plusMonths(step)
                BackupFrequency.CUSTOM -> when (customUnit) {
                    BackupIntervalUnit.DAYS -> anchor.plusDays(step * interval)
                    BackupIntervalUnit.WEEKS -> anchor.plusWeeks(step * interval)
                    BackupIntervalUnit.MONTHS -> anchor.plusMonths(step * interval)
                }
            }
            val candidate = date.atTime(hour, minute).atZone(now.zone)
            if (candidate.isAfter(now)) return candidate
            step++
        }
        return now.plusDays(1).withHour(hour).withMinute(minute).withSecond(0).withNano(0)
    }

    private const val MAX_STEPS = 10_000L
}
