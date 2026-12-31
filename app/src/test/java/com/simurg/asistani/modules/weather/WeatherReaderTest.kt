package com.simurg.asistani.modules.weather

import com.simurg.asistani.core.HttpFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherReaderTest {
    @Test
    fun parseSampleJson() {
        val json = """{"current":{"time":"2026-12-20T14:00","temperature_2m":15.1,"relativehumidity_2m":67,"weather_code":0}}"""
        val data = WeatherParser.parse(json)
        assertEquals(15.1f, data!!.temperatureC)
        assertEquals(67, data.humidityPct)
        assertEquals(0, data.weatherCode)
        assertEquals("2026-12-20T14:00", data.observedAt)
    }

    @Test
    fun missingTemperatureReturnsNull() {
        val json = """{"current":{"time":"2026-12-20T14:00","relativehumidity_2m":67,"weather_code":0}}"""
        assertNull(WeatherParser.parse(json))
    }

    @Test
    fun brokenJsonReturnsNull() {
        assertNull(WeatherParser.parse("{nope"))
    }

    @Test
    fun fetcherFailureReturnsResultFailure() {
        val reader = WeatherReader(HttpFetcher { throw RuntimeException("net down") }, 41.0, 29.0)
        val result = reader.fetch()
        assertTrue(result.isFailure)
    }
}
