package com.simurg.asistani.command

class CommandLauncher(private val launchIntent: (String) -> Result<Unit>) {
    fun launch(command: String): Result<Unit> = runCatching {
        require(CommandAllowlist.isAllowed(command))
        launchIntent(command).getOrThrow()
    }

    companion object {
        const val TIMEOUT_SECONDS = 30
        const val MAX_OUTPUT_BYTES = 65536
    }
}
