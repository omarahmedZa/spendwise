package com.myexpenseslite.data.backup

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupScheduleTest {

    private val utc = ZoneId.of("UTC")

    @Test
    fun `daily schedule returns later today when the time has not passed`() {
        val now = ZonedDateTime.of(2026, 12, 2, 1, 0, 0, 0, utc)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = LocalDate.of(2026, 12, 2),
            frequency = BackupFrequency.DAILY,
            customInterval = 1,
            customUnit = BackupIntervalUnit.DAYS,
            hour = 2,
            minute = 0,
        )
        assertEquals(ZonedDateTime.of(2026, 12, 2, 2, 0, 0, 0, utc), next)
    }

    @Test
    fun `daily schedule rolls to tomorrow after the chosen time`() {
        val now = ZonedDateTime.of(2026, 12, 2, 3, 0, 0, 0, utc)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = LocalDate.of(2026, 12, 2),
            frequency = BackupFrequency.DAILY,
            customInterval = 1,
            customUnit = BackupIntervalUnit.DAYS,
            hour = 2,
            minute = 0,
        )
        assertEquals(ZonedDateTime.of(2026, 12, 3, 2, 0, 0, 0, utc), next)
    }

    @Test
    fun `weekly schedule advances by seven days from the anchor`() {
        val now = ZonedDateTime.of(2026, 12, 2, 3, 0, 0, 0, utc)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = LocalDate.of(2026, 12, 2),
            frequency = BackupFrequency.WEEKLY,
            customInterval = 1,
            customUnit = BackupIntervalUnit.DAYS,
            hour = 2,
            minute = 0,
        )
        assertEquals(ZonedDateTime.of(2026, 12, 9, 2, 0, 0, 0, utc), next)
    }

    @Test
    fun `monthly schedule keeps calendar months`() {
        val now = ZonedDateTime.of(2026, 2, 1, 0, 0, 0, 0, utc)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = LocalDate.of(2026, 1, 31),
            frequency = BackupFrequency.MONTHLY,
            customInterval = 1,
            customUnit = BackupIntervalUnit.DAYS,
            hour = 2,
            minute = 0,
        )
        assertEquals(ZonedDateTime.of(2026, 2, 28, 2, 0, 0, 0, utc), next)
    }

    @Test
    fun `custom schedule uses the selected interval and unit`() {
        val now = ZonedDateTime.of(2026, 12, 2, 3, 0, 0, 0, utc)
        val next = BackupSchedule.nextRun(
            now = now,
            anchor = LocalDate.of(2026, 12, 2),
            frequency = BackupFrequency.CUSTOM,
            customInterval = 3,
            customUnit = BackupIntervalUnit.DAYS,
            hour = 2,
            minute = 0,
        )
        assertEquals(ZonedDateTime.of(2026, 12, 5, 2, 0, 0, 0, utc), next)
    }
}
