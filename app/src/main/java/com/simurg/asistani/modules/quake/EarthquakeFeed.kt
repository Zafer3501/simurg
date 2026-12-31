package com.simurg.asistani.modules.quake

import com.simurg.asistani.core.HttpFetcher

class EarthquakeFeed(
    private val fetcher: HttpFetcher,
    private val primaryUrl: String,
    private val fallbackUrl: String
) {
    fun read(): List<Earthquake> {
        val primary = fetchAndParse(primaryUrl)
        if (primary.isNotEmpty()) return primary
        return fetchAndParse(fallbackUrl)
    }

    private fun fetchAndParse(url: String): List<Earthquake> = runCatching {
        EarthquakeParser.parse(fetcher.get(url))
    }.getOrElse { emptyList() }

    companion object {
        const val PRIMARY_URL = "https://www.afad.gov.tr/tr/deprem/son-depremler"
        const val FALLBACK_URL = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson"
    }
}
