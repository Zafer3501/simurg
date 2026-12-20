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
}
