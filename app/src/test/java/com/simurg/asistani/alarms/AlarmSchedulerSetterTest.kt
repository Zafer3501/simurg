package com.simurg.asistani.alarms

import com.simurg.asistani.data.DailyTask
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmSchedulerSetterTest {
    private class RecordingSetter : ExactAlarmSetter {
        var scheduled: DailyTask? = null
        override fun set(task: DailyTask) {
            scheduled = task
        }
    }

    @Test
    fun grantedScheduleCallsAlarmSetter() {
        val setter = RecordingSetter()
        val task = DailyTask(7L, "Diş doktoru", 12_345L, false)
        val result = AlarmScheduler({ true }, setter).schedule(task)
        assertEquals(true, result.isSuccess)
        assertEquals(task, setter.scheduled)
    }

    @Test
    fun missingPermissionDoesNotCallSetter() {
        val setter = RecordingSetter()
        AlarmScheduler({ false }, setter).schedule(DailyTask(8L, "x", 1L, false))
        assertEquals(null, setter.scheduled)
    }
}
