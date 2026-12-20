package com.simurg.asistani.modules.calendar

data class CalendarEvent(
    val id: Long,
    val title: String,
    val beginMillis: Long,
    val endMillis: Long
)
