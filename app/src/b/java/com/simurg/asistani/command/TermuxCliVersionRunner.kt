package com.simurg.asistani.command

import com.simurg.asistani.modules.aiupdate.CliVersionChecker

class TermuxCliVersionRunner(private val runner: TermuxCommandRunner) : CliVersionChecker {
    override fun version(cli: String): Result<String> = runCatching {
        val command = when (cli) {
            "claude" -> "claude --version"
            "opencode" -> "opencode --version"
            "gemini" -> "gemini --version"
            "claude-mem" -> "npx claude-mem --version"
            else -> throw IllegalArgumentException("unsupported_cli")
        }
        val result = runner.run(command)
        if (!result.ok) throw IllegalStateException(result.reason ?: "run_failed")
        result.output.trim()
    }
}
