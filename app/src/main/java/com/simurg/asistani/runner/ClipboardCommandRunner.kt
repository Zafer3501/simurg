package com.simurg.asistani.runner

class ClipboardCommandRunner(private val copy: (String) -> Unit) : CommandRunner {
    override fun run(command: String): CommandResult {
        if (command.isBlank()) return CommandResult(ok = false, reason = "empty")
        copy(command)
        return CommandResult(ok = true, output = "")
    }
}
