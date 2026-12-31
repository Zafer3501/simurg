package com.simurg.asistani.modules.quake

data class Earthquake(
    val magnitude: Double,
    val place: String,
    val timeMillis: Long
)
