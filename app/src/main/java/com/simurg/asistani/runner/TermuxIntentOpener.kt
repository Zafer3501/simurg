package com.simurg.asistani.runner

import android.content.Context
import android.content.Intent

/**
 * A-flavor helper: opens Termux with a prepared command text.
 * Command is NOT executed by Simurg; user confirms/enters in Termux.
 * Actual Termux RUN_COMMAND extras require Termux:Tasker permission on device.
 */
class TermuxIntentOpener(private val context: Context) {
    fun openTermux(command: String): Boolean {
        if (command.isBlank()) return false
        val intent = Intent().apply {
            setClassName("com.termux", "com.termux.app.TermuxActivity")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("com.termux.execute.command", command)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }
}
