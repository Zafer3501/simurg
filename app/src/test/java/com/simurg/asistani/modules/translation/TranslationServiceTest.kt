package com.simurg.asistani.modules.translation

import com.simurg.asistani.core.HttpFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationServiceTest {
    @Test
    fun isConfiguredFalseWhenEmpty() {
        assertFalse(TranslationSetupCheck.isConfigured("", ""))
    }

    @Test
    fun isConfiguredTrueWhenEndpointAndKeyPresent() {
        assertTrue(TranslationSetupCheck.isConfigured("https://x", "k"))
    }

    @Test
    fun fetcherFailureReturnsResultFailure() {
        val svc = UserConfiguredTranslationService("https://x", "k", HttpFetcher { throw RuntimeException("net down") })
        val result = svc.translate("hello", "en", "tr")
        assertTrue(result.isFailure)
    }

    @Test
    fun successBodyReturnsResultSuccess() {
        val svc = UserConfiguredTranslationService("https://x", "k", HttpFetcher { """{"translatedText":"merhaba"}""" })
        val result = svc.translate("hello", "en", "tr")
        assertTrue(result.isSuccess)
        assertEquals("merhaba", result.getOrNull())
    }

    @Test
    fun apiKeyIsSentInHeadersNotQueryString() {
        var capturedUrl = ""
        var capturedHeaders = emptyMap<String, String>()
        val fetcher = object : HttpFetcher {
            override fun get(url: String): String = error("should use getWithHeaders")
            override fun getWithHeaders(url: String, headers: Map<String, String>): String {
                capturedUrl = url
                capturedHeaders = headers
                return """{"translatedText":"merhaba"}"""
            }
        }
        val svc = UserConfiguredTranslationService("https://example.org/tr", "secret-key", fetcher)
        val result = svc.translate("hello", "en", "tr")
        assertTrue(result.isSuccess)
        assertFalse(capturedUrl.contains("secret-key"))
        assertEquals("Bearer secret-key", capturedHeaders["Authorization"])
        assertEquals("secret-key", capturedHeaders["X-API-Key"])
    }
}
