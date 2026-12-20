package com.simurg.asistani.command

import com.simurg.asistani.runner.CommandRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TermuxCommandRunnerTest {
    @Test
    fun disallowedCommandReturnsNotAllowed() {
        val runner = object : CommandRunner {
            override fun run(command: String): com.simurg.asistani.runner.CommandResult =
                TermuxCommandRunner(exec = { error("must not exec") }).run(command)
        }
        val result = runner.run("rm -rf /")
        assertFalse(result.ok)
        assertEquals("not_allowed", result.reason)
    }

    @Test
    fun allowedCommandExecsAndReturnsOutput() {
        val runner = TermuxCommandRunner(exec = { "ok output" })
        val result = runner.run("claude --version")
        assertTrue(result.ok)
        assertEquals("ok output", result.output)
    }

    @Test
    fun timeoutReturnsFailure() {
        val runner = TermuxCommandRunner(clock = { 0L }, exec = { "late" }, nowAfterExec = { 31_000L })
        val result = runner.run("git status")
        assertFalse(result.ok)
        assertEquals("timeout", result.reason)
    }

    @Test
    fun outputLongerThanLimitIsCut() {
        val big = "x".repeat(TermuxCommandRunner.MAX_OUTPUT_BYTES + 100)
        val runner = TermuxCommandRunner(exec = { big })
        val result = runner.run("claude")
        assertTrue(result.ok)
        assertEquals(TermuxCommandRunner.MAX_OUTPUT_BYTES, result.output.length)
    }
}
