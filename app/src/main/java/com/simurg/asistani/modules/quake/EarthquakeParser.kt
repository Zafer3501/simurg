package com.simurg.asistani.modules.quake

object EarthquakeParser {
    fun parse(geojson: String): List<Earthquake> = runCatching {
        if (geojson.isBlank()) return emptyList()
        val features = extractArray(geojson, "features") ?: return emptyList()
        val out = mutableListOf<Earthquake>()
        var i = 0
        while (i < features.length) {
            val start = features.indexOf('{', i)
            if (start < 0) break
            val obj = extractBalanced(features, start, '{', '}') ?: break
            i = start + obj.length
            val props = extractObject(obj, "properties") ?: continue
            val mag = extractNumber(props, "mag") ?: continue
            val place = extractString(props, "place") ?: continue
            val time = extractNumber(props, "time")?.toLong() ?: continue
            out += Earthquake(mag, place, time)
        }
        out
    }.getOrElse { emptyList() }

    private fun extractArray(json: String, key: String): String? {
        val marker = "\"$key\""
        val idx = json.indexOf(marker)
        if (idx < 0) return null
        val bracket = json.indexOf('[', idx + marker.length)
        if (bracket < 0) return null
        return extractBalanced(json, bracket, '[', ']')
    }

    private fun extractObject(json: String, key: String): String? {
        val marker = "\"$key\""
        val idx = json.indexOf(marker)
        if (idx < 0) return null
        val brace = json.indexOf('{', idx + marker.length)
        if (brace < 0) return null
        return extractBalanced(json, brace, '{', '}')
    }

    private fun extractBalanced(json: String, start: Int, open: Char, close: Char): String? {
        var depth = 0
        var inString = false
        var escape = false
        for (i in start until json.length) {
            val c = json[i]
            if (escape) { escape = false; continue }
            if (c == '\\' && inString) { escape = true; continue }
            if (c == '"') { inString = !inString; continue }
            if (inString) continue
            if (c == open) depth++
            if (c == close) {
                depth--
                if (depth == 0) return json.substring(start, i + 1)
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
        var i = q1 + 1
        val sb = StringBuilder()
        while (i < json.length) {
            val c = json[i]
            if (c == '\\' && i + 1 < json.length) { sb.append(json[i + 1]); i += 2; continue }
            if (c == '"') return sb.toString()
            sb.append(c); i++
        }
        return null
    }
}
