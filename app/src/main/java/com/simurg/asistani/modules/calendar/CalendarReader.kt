package com.simurg.asistani.modules.calendar

import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.core.SimurgPermission
import com.simurg.asistani.modules.messages.ContentQuery

class CalendarReader(
    private val query: ContentQuery,
    private val gate: PermissionGate
) {
    fun upcoming(nowMillis: Long): Result<List<CalendarEvent>> {
        if (!gate.isGranted(SimurgPermission.READ_CALENDAR)) {
            return Result.failure(IllegalStateException("permission_required"))
        }
        val rows = query.query(CALENDAR_URI, arrayOf("_id", "title", "begin", "end"))
        val events = rows.map { row ->
            CalendarEvent(
                id = (row["_id"] as? Long)?.toLong() ?: row["_id"]?.toString()?.toLongOrNull() ?: 0L,
                title = row["title"]?.toString() ?: "",
                beginMillis = (row["begin"] as? Long)?.toLong() ?: row["begin"]?.toString()?.toLongOrNull() ?: 0L,
                endMillis = (row["end"] as? Long)?.toLong() ?: row["end"]?.toString()?.toLongOrNull() ?: 0L
            )
        }
        return Result.success(UpcomingEventFilter.select(events, nowMillis, 7))
    }

    companion object {
        const val CALENDAR_URI = "calendar"
    }
}
