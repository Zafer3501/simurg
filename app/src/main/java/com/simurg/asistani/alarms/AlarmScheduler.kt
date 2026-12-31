package com.simurg.asistani.alarms

import com.simurg.asistani.data.DailyTask

interface ExactAlarmSetter {
    fun set(task: DailyTask)
}

class AlarmScheduler(
    private val canScheduleExact: () -> Boolean,
    private val setter: ExactAlarmSetter? = null
) {
    fun schedule(task: DailyTask): Result<Unit> = runCatching {
        require(canScheduleExact())
        setter?.set(task)
    }
}
