package com.simurg.asistani.core

data class ModuleManifest(
    val id: String,
    val name: String,
    val version: Int,
    val permissions: List<String>,
    val contentHash: String,
    val signature: String
) {
    fun canonicalPayload(): String = listOf(
        id, name, version.toString(), permissions.joinToString(","), contentHash
    ).joinToString("|")

    companion object {
        val KNOWN_PERMISSIONS: Set<String> = setOf(
            "NOTIFICATION_LISTENER",
            "READ_SMS",
            "READ_CALL_LOG",
            "READ_CALENDAR",
            "POST_NOTIFICATIONS",
            "SCHEDULE_EXACT_ALARM",
            "LOCATION",
            "INTERNET"
        )
    }
}
