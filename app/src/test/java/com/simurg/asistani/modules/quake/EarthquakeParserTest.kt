package com.simurg.asistani.modules.quake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EarthquakeParserTest {
    @Test
    fun parsesUsgsGeoJsonFeature() {
        val json = """
            {"type":"FeatureCollection","features":[
              {"type":"Feature","properties":{"mag":4.5,"place":"Hatay","time":1797774670733},"geometry":{"type":"Point","coordinates":[36.2,36.1,10.0]}}
            ]}
        """.trimIndent()
        val list = EarthquakeParser.parse(json)
        assertEquals(1, list.size)
        assertEquals(4.5, list[0].magnitude, 0.001)
        assertEquals("Hatay", list[0].place)
        assertEquals(1797774670733L, list[0].timeMillis)
    }

    @Test
    fun emptyOrBrokenJsonReturnsEmptyList() {
        assertTrue(EarthquakeParser.parse("").isEmpty())
        assertTrue(EarthquakeParser.parse("{nope").isEmpty())
        assertTrue(EarthquakeParser.parse("{\"features\":[]}").isEmpty())
    }
}
