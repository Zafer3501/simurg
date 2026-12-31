package com.simurg.asistani.data

object DueTaskFilter {
    fun select(
        tasks: List<DailyTask>,
        nowMillis: Long,
        windowMinutes: Int = 60
    ): List<DailyTask> {
        val windowEnd = nowMillis + windowMinutes * 60_000L
        return tasks.filter { !it.done && it.dueAtMillis in nowMillis..windowEnd }
    }
}
