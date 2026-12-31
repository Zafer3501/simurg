package com.simurg.asistani.data

import com.simurg.asistani.alarms.AlarmScheduler

class DailyTaskActions(
    private val store: DailyTaskStore,
    private val scheduler: AlarmScheduler
) {
    fun add(title: String, dueAtMillis: Long): Result<DailyTask> = runCatching {
        val id = store.insert(title, dueAtMillis)
        val task = DailyTask(id, title, dueAtMillis, false)
        scheduler.schedule(task).getOrThrow()
        task
    }

    fun complete(id: Long): Result<Unit> = runCatching {
        require(store.setDone(id, true)) { "not_found" }
    }
}
