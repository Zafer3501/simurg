package com.simurg.asistani.core

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

fun interface HttpFetcher {
    fun get(url: String): String

    fun getWithHeaders(url: String, headers: Map<String, String>): String = get(url)
}

class DefaultHttpFetcher : HttpFetcher {
    override fun get(url: String): String = getWithHeaders(url, emptyMap())

    override fun getWithHeaders(url: String, headers: Map<String, String>): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
            headers.forEach { (name, value) -> setRequestProperty(name, value) }
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.use { readBounded(it, MAX_RESPONSE_BYTES) } ?: ""
            if (code !in 200..299) error("http_$code")
            return body
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val TIMEOUT_MS = 30_000
        const val USER_AGENT = "Simurg/1.0"
        const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024

        internal fun readBounded(stream: InputStream, maxBytes: Int): String {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val read = stream.read(buffer)
                if (read <= 0) break
                if (out.size() + read > maxBytes) {
                    error("response_too_large")
                }
                out.write(buffer, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
        }
    }
}
