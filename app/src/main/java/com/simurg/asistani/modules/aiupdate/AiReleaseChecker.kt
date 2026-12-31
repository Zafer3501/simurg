package com.simurg.asistani.modules.aiupdate

import com.simurg.asistani.core.HttpFetcher

data class ReleaseInfo(
    val repo: String,
    val tagName: String,
    val publishedAt: String
)

class AiReleaseChecker(private val fetcher: HttpFetcher) {
    fun latest(repo: String, token: String? = null): Result<ReleaseInfo> = runCatching {
        val url = "https://api.github.com/repos/$repo/releases/latest"
        val body = if (!token.isNullOrBlank()) {
            fetcher.getWithHeaders(url, mapOf("Authorization" to "Bearer $token"))
        } else {
            fetcher.get(url)
        }
        val tag = extractString(body, "tag_name") ?: error("parse_error")
        val published = extractString(body, "published_at") ?: ""
        ReleaseInfo(repo = repo, tagName = tag, publishedAt = published)
    }
}

private fun extractString(json: String, key: String): String? {
    val marker = "\"$key\""
    val idx = json.indexOf(marker)
    if (idx < 0) return null
    val colon = json.indexOf(':', idx + marker.length)
    if (colon < 0) return null
    val q1 = json.indexOf('"', colon + 1)
    if (q1 < 0) return null
    val sb = StringBuilder()
    var i = q1 + 1
    while (i < json.length) {
        val c = json[i]
        if (c == '\\' && i + 1 < json.length) { sb.append(json[i + 1]); i += 2; continue }
        if (c == '"') return sb.toString()
        sb.append(c); i++
    }
    return null
}
