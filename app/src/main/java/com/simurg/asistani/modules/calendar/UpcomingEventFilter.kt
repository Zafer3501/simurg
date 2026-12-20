package com.simurg.asistani.modules.calendar

import java.util.concurrent.TimeUnit

object UpcomingEventFilter {
    fun select(events: List<CalendarEvent>, nowMillis: Long, days: Int = 7): List<CalendarEvent> {
        val horizon = TimeUnit.DAYS.toMillis(days.toLong())
        return events
            .filter { it.beginMillis >= nowMillis && it.beginMillis <= nowMillis + horizon }
            .sortedBy { it.beginMillis }
    }
}
