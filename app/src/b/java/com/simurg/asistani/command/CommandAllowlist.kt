package com.simurg.asistani.command

object CommandAllowlist {
    val BASE_COMMANDS: Set<String> = setOf(
        "claude", "opencode", "git status", "npx claude-mem doctor"
    )
    private val FORBIDDEN = listOf(";", "&&", "|", "`", "$")

    fun isAllowed(command: String): Boolean {
        if (command.isBlank()) return false
        if (FORBIDDEN.any { it in command }) return false
        return BASE_COMMANDS.any { base ->
            command == base || command.startsWith("$base ")
        }
    }
}
