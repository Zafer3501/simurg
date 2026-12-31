package com.simurg.asistani.modules.aiupdate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CliVersionCheckerTest {
    @Test
    fun unsupportedFlavorReturnsFailure() {
        val checker = UnsupportedCliVersionChecker()
        val result = checker.version("claude")
        assertTrue(result.isFailure)
        assertEquals("unsupported", result.exceptionOrNull()?.message)
    }
}
