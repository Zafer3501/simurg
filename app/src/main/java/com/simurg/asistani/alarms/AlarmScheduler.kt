package com.simurg.asistani.alarms

import com.simurg.asistani.data.DailyTask

class AlarmScheduler(private val canScheduleExact: () -> Boolean) {
    fun schedule(task: DailyTask): Result<Unit> = runCatching {
        require(canScheduleExact())
        // AlarmManager.setExactAndAllowWhileIdle bağlanır Context ile sonraki planlarda.
        // Çekirdek sözleşme: izin kapısı ve hata-güvenli Result.
    }
}
