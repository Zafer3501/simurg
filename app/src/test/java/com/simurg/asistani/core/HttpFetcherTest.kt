package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpFetcherTest {

    @Test
    fun fakeFetcherFailureMapsToNetworkResultFail() {
        val fetcher = HttpFetcher { throw IllegalStateException("boom") }
        val result = runCatching { fetcher.get("https://example.invalid") }
        val fail = result.exceptionOrNull()
        assertTrue(fail is IllegalStateException)
        val mapped = if (fail != null) NetworkResult.Fail(fail.message ?: "error") else NetworkResult.Ok
        assertEquals(NetworkResult.Fail("boom"), mapped)
    }

    @Test
    fun defaultFetcherDeclaresSimurgUserAgent() {
        assertTrue(DefaultHttpFetcher.USER_AGENT.contains("Simurg"))
        assertEquals(30_000, DefaultHttpFetcher.TIMEOUT_MS)
    }
}
