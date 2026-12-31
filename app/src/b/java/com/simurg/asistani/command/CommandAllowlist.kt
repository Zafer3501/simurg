package com.simurg.asistani.command

object CommandAllowlist {
    val BASE_COMMANDS: Set<String> = setOf(
        "claude", "opencode", "gemini", "git status",
        "npx claude-mem doctor", "npx claude-mem --version",
        "claude --version", "opencode --version", "gemini --version"
    )
    private val SAFE_CHARS = Regex("^[A-Za-z0-9 _./:-]+$")

    fun isAllowed(command: String): Boolean {
        if (command.isBlank()) return false
        if (!SAFE_CHARS.matches(command)) return false
        return BASE_COMMANDS.any { base ->
            command == base || command.startsWith("$base ")
        }
    }
}
