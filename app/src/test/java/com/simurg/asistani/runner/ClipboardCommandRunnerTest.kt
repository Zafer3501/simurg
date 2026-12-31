package com.simurg.asistani.runner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardCommandRunnerTest {
    @Test
    fun runCopiesCommandAndReturnsOk() {
        var copied: String? = null
        val runner = ClipboardCommandRunner { text -> copied = text }
        val result = runner.run("claude --version")
        assertTrue(result.ok)
        assertEquals("", result.output)
        assertEquals("claude --version", copied)
    }

    @Test
    fun emptyCommandReturnsFalseAndDoesNotCopy() {
        var copied: String? = null
        val runner = ClipboardCommandRunner { text -> copied = text }
        val result = runner.run("")
        assertFalse(result.ok)
        assertNull(copied)
    }

    @Test
    fun blankCommandReturnsFalseAndDoesNotCopy() {
        var copied: String? = null
        val runner = ClipboardCommandRunner { text -> copied = text }
        val result = runner.run("   ")
        assertFalse(result.ok)
        assertNull(copied)
    }
}
