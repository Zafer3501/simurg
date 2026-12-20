package com.simurg.asistani.data

data class DailyTask(
    val id: Long,
    val title: String,
    val dueAtMillis: Long,
    val done: Boolean
)
