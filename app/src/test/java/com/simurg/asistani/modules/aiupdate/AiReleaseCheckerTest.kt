package com.simurg.asistani.modules.aiupdate

import com.simurg.asistani.core.HttpFetcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiReleaseCheckerTest {
    @Test
    fun parsesLatestRelease() {
        val json = """{"tag_name":"v7.1.0","published_at":"2026-12-19T10:00:00Z","name":"v7.1.0"}"""
        val checker = AiReleaseChecker(HttpFetcher { json })
        val result = checker.latest("obra/superpowers")
        assertTrue(result.isSuccess)
        val info = result.getOrNull()!!
        assertEquals("obra/superpowers", info.repo)
        assertEquals("v7.1.0", info.tagName)
        assertEquals("2026-12-19T10:00:00Z", info.publishedAt)
    }

    @Test
    fun brokenJsonReturnsFailure() {
        val checker = AiReleaseChecker(HttpFetcher { "nope" })
        val result = checker.latest("obra/superpowers")
        assertTrue(result.isFailure)
    }
}
