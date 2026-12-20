package com.simurg.asistani.core

import java.net.HttpURLConnection
import java.net.URL

fun interface HttpFetcher {
    fun get(url: String): String
}

class DefaultHttpFetcher : HttpFetcher {
    override fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) error("http_$code")
            return body
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val TIMEOUT_MS = 30_000
        const val USER_AGENT = "Simurg/1.0"
    }
}
