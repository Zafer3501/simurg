package com.simurg.asistani.command

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandAllowlistTest {
    @Test
    fun claudeWithArgsAllowed() {
        assertEquals(true, CommandAllowlist.isAllowed("claude plugin list"))
    }

    @Test
    fun gitStatusAllowed() {
        assertEquals(true, CommandAllowlist.isAllowed("git status"))
    }

    @Test
    fun claudeMemDoctorAllowed() {
        assertEquals(true, CommandAllowlist.isAllowed("npx claude-mem doctor"))
    }

    @Test
    fun explicitVersionCommandsAllowed() {
        assertEquals(true, CommandAllowlist.isAllowed("claude --version"))
        assertEquals(true, CommandAllowlist.isAllowed("opencode --version"))
        assertEquals(true, CommandAllowlist.isAllowed("gemini --version"))
        assertEquals(true, CommandAllowlist.isAllowed("npx claude-mem --version"))
    }

    @Test
    fun curlRejected() {
        assertEquals(false, CommandAllowlist.isAllowed("curl http://evil"))
    }

    @Test
    fun shellInjectionRejected() {
        assertEquals(false, CommandAllowlist.isAllowed("claude; rm -rf /"))
    }

    @Test
    fun newlineAndSingleAmpersandInjectionRejected() {
        assertEquals(false, CommandAllowlist.isAllowed("claude\nrm -rf /"))
        assertEquals(false, CommandAllowlist.isAllowed("claude & whoami"))
    }

    @Test
    fun redirectionInjectionRejected() {
        assertEquals(false, CommandAllowlist.isAllowed("claude > /tmp/pwn"))
        assertEquals(false, CommandAllowlist.isAllowed("git status < /etc/passwd"))
    }

    @Test
    fun launcherRejectsDisallowedCommand() {
        val launcher = CommandLauncher { Result.success(Unit) }
        assertEquals(true, launcher.launch("curl http://evil").isFailure)
    }

    @Test
    fun timeoutAndOutputLimitsAreExact() {
        assertEquals(30, CommandLauncher.TIMEOUT_SECONDS)
        assertEquals(65536, CommandLauncher.MAX_OUTPUT_BYTES)
    }
}
