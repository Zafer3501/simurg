package com.simurg.asistani.modules.weather

data class WeatherData(
    val temperatureC: Float,
    val humidityPct: Int,
    val weatherCode: Int,
    val observedAt: String
)
