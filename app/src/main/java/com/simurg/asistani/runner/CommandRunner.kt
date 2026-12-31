package com.simurg.asistani.runner

data class CommandResult(
    val ok: Boolean,
    val output: String = "",
    val reason: String? = null
)

fun interface CommandRunner {
    fun run(command: String): CommandResult
}
