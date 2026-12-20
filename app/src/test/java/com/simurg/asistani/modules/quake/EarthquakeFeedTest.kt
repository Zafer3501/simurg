package com.simurg.asistani.modules.quake

import com.simurg.asistani.core.HttpFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EarthquakeFeedTest {
    private val usgs = """
        {"features":[{"properties":{"mag":4.5,"place":"Hatay","time":1797774670733}}]}
    """.trimIndent()
    private val afad = """
        {"features":[{"properties":{"mag":3.1,"place":"AFAD Yer","time":1000}}]}
    """.trimIndent()

    @Test
    fun primaryFailAndFallbackFailReturnsEmptyList() {
        val feed = EarthquakeFeed(HttpFetcher { throw RuntimeException("down") }, "http://p", "http://f")
        assertTrue(feed.read().isEmpty())
    }

    @Test
    fun primaryFailFallbackOkReturnsFallbackEvents() {
        val feed = EarthquakeFeed(HttpFetcher { url -> if (url == "http://p") error("down") else usgs }, "http://p", "http://f")
        val list = feed.read()
        assertEquals(1, list.size)
        assertEquals("Hatay", list[0].place)
    }

    @Test
    fun primaryOkReturnsPrimaryAndSkipsFallback() {
        var fallbackCalled = false
        val feed = EarthquakeFeed(HttpFetcher { url ->
            if (url == "http://f") { fallbackCalled = true; usgs } else afad
        }, "http://p", "http://f")
        val list = feed.read()
        assertEquals("AFAD Yer", list[0].place)
        assertEquals(false, fallbackCalled)
    }

    @Test
    fun thresholdMetFiltersByMagnitude() {
        val events = listOf(
            Earthquake(4.0, "A", 1),
            Earthquake(3.9, "B", 2),
            Earthquake(5.2, "C", 3)
        )
        val met = EarthquakeNotifier.thresholdMet(events, 4.0)
        assertEquals(listOf(1L, 3L), met.map { it.timeMillis })
    }

    @Test
    fun primaryOkButUnparseableFallsBack() {
        val feed = EarthquakeFeed(HttpFetcher { url -> if (url == "http://p") "not json" else usgs }, "http://p", "http://f")
        val list = feed.read()
        assertEquals("Hatay", list[0].place)
    }
}
