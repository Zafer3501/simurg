package com.simurg.asistani.modules.quake

object EarthquakeNotifier {
    const val DEFAULT_THRESHOLD = 4.0

    fun thresholdMet(events: List<Earthquake>, threshold: Double = DEFAULT_THRESHOLD): List<Earthquake> =
        events.filter { it.magnitude >= threshold }
}
