package com.simurg.asistani.core

enum class SimurgPermission {
    NOTIFICATION_LISTENER, READ_SMS, READ_CALL_LOG, READ_CALENDAR,
    POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM, LOCATION
}

class PermissionGate(private val isGranted: (SimurgPermission) -> Boolean) {
    fun missingFor(modules: List<ModuleManifest>): List<SimurgPermission> {
        val requested = modules.flatMap { it.permissions }
            .mapNotNull { name -> runCatching { SimurgPermission.valueOf(name) }.getOrNull() }
            .toSet()
        return requested.filterNot(isGranted).toList()
    }
}
