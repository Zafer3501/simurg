package com.simurg.asistani.modules.notifications

data class NotificationRecord(
    val packageName: String,
    val title: String,
    val text: String,
    val postedAt: Long,
    val category: String
)
