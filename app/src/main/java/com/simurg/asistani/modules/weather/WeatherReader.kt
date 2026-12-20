package com.simurg.asistani.modules.weather

import com.simurg.asistani.core.HttpFetcher

object WeatherParser {
    fun parse(json: String): WeatherData? = runCatching {
        val current = extractObject(json, "current") ?: return null
        val temperature = extractNumber(current, "temperature_2m")?.toFloat() ?: return null
        val humidity = extractNumber(current, "relativehumidity_2m")?.toInt() ?: return null
        val code = extractNumber(current, "weather_code")?.toInt() ?: return null
        val time = extractString(current, "time") ?: return null
        WeatherData(temperature, humidity, code, time)
    }.getOrNull()

    private fun extractObject(json: String, key: String): String? {
        val marker = "\"$key\""
        val idx = json.indexOf(marker)
        if (idx < 0) return null
        val brace = json.indexOf('{', idx + marker.length)
        if (brace < 0) return null
        var depth = 0
        for (i in brace until json.length) {
            when (json[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return json.substring(brace, i + 1)
                }
            }
        }
        return null
    }

    private fun extractNumber(json: String, key: String): Double? {
        val marker = "\"$key\""
        val idx = json.indexOf(marker)
        if (idx < 0) return null
        val colon = json.indexOf(':', idx + marker.length)
        if (colon < 0) return null
        val m = Regex("-?\\d+(?:\\.\\d+)?").find(json, colon + 1) ?: return null
        return m.value.toDoubleOrNull()
    }

    private fun extractString(json: String, key: String): String? {
        val marker = "\"$key\""
        val idx = json.indexOf(marker)
        if (idx < 0) return null
        val colon = json.indexOf(':', idx + marker.length)
        if (colon < 0) return null
        val q1 = json.indexOf('"', colon + 1)
        if (q1 < 0) return null
        val q2 = json.indexOf('"', q1 + 1)
        if (q2 < 0) return null
        return json.substring(q1 + 1, q2)
    }
}

class WeatherReader(
    private val fetcher: HttpFetcher,
    private val lat: Double,
    private val lon: Double
) {
    fun fetch(): Result<WeatherData> = runCatching {
        val body = fetcher.get(endpoint(lat, lon))
        WeatherParser.parse(body) ?: error("parse_error")
    }

    companion object {
        fun endpoint(lat: Double, lon: Double): String =
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relativehumidity_2m,weather_code&timezone=auto"
    }
}
