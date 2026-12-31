package com.simurg.asistani.modules.calendar

import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.modules.messages.ContentQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpcomingEventFilterTest {
    private val day = 24L * 60 * 60 * 1000

    @Test
    fun selectsEventsFromNowThroughSevenDaysOrderedByBegin() {
        val now = 1_000_000L
        val events = listOf(
            CalendarEvent(3, "diger", now + 7 * day, now + 7 * day + day),
            CalendarEvent(1, "yetiskin", now, now + day),
            CalendarEvent(2, "gelecek", now + 3 * day, now + 3 * day + day),
            CalendarEvent(4, "gecmis", now - 1, now + day),
            CalendarEvent(5, "sekiz", now + 8 * day, now + 9 * day)
        )
        val result = UpcomingEventFilter.select(events, now, 7)
        assertEquals(listOf(1L, 2L, 3L), result.map { it.id })
    }

    @Test
    fun readerFailsWhenPermissionIsMissing() {
        val reader = CalendarReader(ContentQuery { _, _ -> emptyList() }, PermissionGate { false })
        val result = reader.upcoming(1L)
        assertTrue(result.isFailure)
    }
}
