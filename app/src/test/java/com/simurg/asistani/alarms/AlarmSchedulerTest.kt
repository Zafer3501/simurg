package com.simurg.asistani.alarms

import com.simurg.asistani.data.DailyTask
import com.simurg.asistani.data.DueTaskFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmSchedulerTest {
    @Test
    fun exactPermissionMissingFails() {
        val scheduler = AlarmScheduler(canScheduleExact = { false })
        val task = DailyTask(1, "Görev", 1000L, false)
        assertEquals(true, scheduler.schedule(task).isFailure)
    }

    @Test
    fun exactPermissionGrantedSucceeds() {
        val scheduler = AlarmScheduler(canScheduleExact = { true })
        val task = DailyTask(1, "Görev", 1000L, false)
        assertEquals(true, scheduler.schedule(task).isSuccess)
    }

    @Test
    fun dueFilterSelectsWindowExcludesDoneAndOutside() {
        val now = 10_000L
        val tasks = listOf(
            DailyTask(1, "now", now, false),
            DailyTask(2, "in window", now + 30 * 60_000L, false),
            DailyTask(3, "done", now, true),
            DailyTask(4, "outside", now + 61 * 60_000L, false)
        )
        val result = DueTaskFilter.select(tasks, now)
        assertEquals(listOf(1L, 2L), result.map { it.id })
    }
}
