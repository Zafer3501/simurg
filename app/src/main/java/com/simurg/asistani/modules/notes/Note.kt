package com.simurg.asistani.modules.notes

data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAt: Long
)
