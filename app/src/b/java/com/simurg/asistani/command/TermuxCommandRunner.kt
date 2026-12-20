package com.simurg.asistani.command

import com.simurg.asistani.runner.CommandResult
import com.simurg.asistani.runner.CommandRunner

class TermuxCommandRunner(
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val exec: (String) -> String = { command ->
        Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            .inputStream.bufferedReader().use { it.readText() }
    },
    private val nowAfterExec: (() -> Long)? = null
) : CommandRunner {
    constructor() : this(
        { System.currentTimeMillis() },
        { command ->
            Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
                .inputStream.bufferedReader().use { it.readText() }
        },
        null
    )

    override fun run(command: String): CommandResult {
        if (!CommandAllowlist.isAllowed(command)) {
            return CommandResult(ok = false, reason = "not_allowed")
        }
        val started = clock()
        val output = exec(command)
        val elapsed = (nowAfterExec?.invoke() ?: clock()) - started
        if (elapsed > TIMEOUT_MS) {
            return CommandResult(ok = false, reason = "timeout")
        }
        val clipped = output.take(MAX_OUTPUT_BYTES)
        val reason = if (clipped.length < output.length) "output_truncated" else null
        return CommandResult(ok = true, output = clipped, reason = reason)
    }

    companion object {
        const val TIMEOUT_MS = CommandLauncher.TIMEOUT_SECONDS * 1000L
        const val MAX_OUTPUT_BYTES = CommandLauncher.MAX_OUTPUT_BYTES
    }
}
