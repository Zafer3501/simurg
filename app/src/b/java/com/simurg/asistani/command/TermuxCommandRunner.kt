package com.simurg.asistani.command

import com.simurg.asistani.runner.CommandResult
import com.simurg.asistani.runner.CommandRunner
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class TermuxCommandRunner(
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val exec: ((String) -> String)? = null,
    private val nowAfterExec: (() -> Long)? = null
) : CommandRunner {
    constructor() : this({ System.currentTimeMillis() }, null, null)

    override fun run(command: String): CommandResult {
        if (!CommandAllowlist.isAllowed(command)) {
            return CommandResult(ok = false, reason = "not_allowed")
        }
        val customExec = exec
        if (customExec == null) {
            return executeProcess(command, TIMEOUT_MS, MAX_OUTPUT_BYTES)
        }
        val started = clock()
        val output = customExec(command)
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

        internal fun executeProcess(
            command: String,
            timeoutMs: Long = TIMEOUT_MS,
            maxOutputBytes: Int = MAX_OUTPUT_BYTES
        ): CommandResult {
            val process = try {
                ProcessBuilder("sh", "-c", command)
                    .redirectErrorStream(true)
                    .start()
            } catch (e: Exception) {
                return CommandResult(ok = false, reason = "exec_failed:${e.message ?: "error"}")
            }

            val outputBuffer = ByteArrayOutputStream()
            var truncated = false
            val readerThread = Thread {
                try {
                    process.inputStream.use { input ->
                        val chunk = ByteArray(4096)
                        val limit = maxOutputBytes + 1
                        while (true) {
                            val read = input.read(chunk)
                            if (read <= 0) break
                            val remaining = limit - outputBuffer.size()
                            if (remaining > 0) {
                                val toWrite = minOf(read, remaining)
                                outputBuffer.write(chunk, 0, toWrite)
                                if (outputBuffer.size() > maxOutputBytes) {
                                    truncated = true
                                }
                            } else {
                                truncated = true
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Stream closed when process is forcibly terminated on timeout.
                }
            }.apply {
                isDaemon = true
                start()
            }

            val finished = try {
                process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                process.destroyForcibly()
                return CommandResult(ok = false, reason = "interrupted")
            }

            if (!finished) {
                process.destroyForcibly()
                runCatching { process.inputStream.close() }
                readerThread.join(250)
                return CommandResult(ok = false, reason = "timeout")
            }

            readerThread.join(1000)
            val bytes = outputBuffer.toByteArray()
            val effectiveLength = minOf(bytes.size, maxOutputBytes)
            val text = String(bytes, 0, effectiveLength, Charsets.UTF_8)
            val reason = when {
                truncated || bytes.size > maxOutputBytes -> "output_truncated"
                process.exitValue() != 0 -> "exit_${process.exitValue()}"
                else -> null
            }
            return CommandResult(ok = process.exitValue() == 0, output = text, reason = reason)
        }
    }
}
