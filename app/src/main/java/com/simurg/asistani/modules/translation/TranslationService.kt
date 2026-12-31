package com.simurg.asistani.modules.translation

import com.simurg.asistani.core.HttpFetcher
import java.net.URLEncoder

interface TranslationService {
    fun translate(text: String, sourceLang: String, targetLang: String): Result<String>
}

object TranslationSetupCheck {
    fun isConfigured(endpoint: String, apiKey: String): Boolean =
        endpoint.isNotBlank() && apiKey.isNotBlank()
}

class UserConfiguredTranslationService(
    private val endpoint: String,
    private val apiKey: String,
    private val fetcher: HttpFetcher
) : TranslationService {
    override fun translate(text: String, sourceLang: String, targetLang: String): Result<String> {
        if (!TranslationSetupCheck.isConfigured(endpoint, apiKey)) {
            return Result.failure(IllegalStateException("not_configured"))
        }
        return runCatching {
            val sep = if (endpoint.contains("?")) "&" else "?"
            val url = endpoint + sep +
                "q=" + enc(text) + "&source=" + enc(sourceLang) + "&target=" + enc(targetLang)
            val headers = mapOf(
                "Authorization" to "Bearer $apiKey",
                "X-API-Key" to apiKey
            )
            val body = fetcher.getWithHeaders(url, headers)
            parseTranslatedText(body) ?: error("parse_error")
        }
    }

    private fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")
}

fun parseTranslatedText(body: String): String? {
    // minimal JSON extraction for {"translatedText":"..."}
    val marker = "\"translatedText\""
    val idx = body.indexOf(marker)
    if (idx < 0) return null
    val colon = body.indexOf(':', idx + marker.length)
    if (colon < 0) return null
    val q1 = body.indexOf('"', colon + 1)
    if (q1 < 0) return null
    val sb = StringBuilder()
    var i = q1 + 1
    while (i < body.length) {
        val c = body[i]
        if (c == '\\' && i + 1 < body.length) { sb.append(body[i + 1]); i += 2; continue }
        if (c == '"') return sb.toString()
        sb.append(c); i++
    }
    return null
}
