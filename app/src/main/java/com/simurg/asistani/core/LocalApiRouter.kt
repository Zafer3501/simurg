package com.simurg.asistani.core

data class ApiResponse(val status: Int, val body: String)

class LocalApiRouter(
    private val registry: ModuleRegistry,
    private val gate: PermissionGate = PermissionGate { true }
) {
    fun handle(method: String, path: String): ApiResponse = when {
        method == "GET" && path == "/" ->
            ApiResponse(200, "{\"status\":\"ok\",\"modules\":${registry.all().size}}")
        method == "GET" && path == "/api/modules" ->
            ApiResponse(200, "{\"modules\":[]}")
        method == "GET" && path.startsWith("/api/data/") -> {
            val module = path.removePrefix("/api/data/")
            if (!MODULE_ID.matches(module)) {
                ApiResponse(404, "{\"error\":\"not_found\"}")
            } else {
                val permission = MODULE_PERMISSIONS[module]
                if (permission != null && !gate.isGranted(permission)) {
                    ApiResponse(403, "{\"error\":\"permission_required\",\"permissions\":[\"${permission.name}\"]}")
                } else {
                    ApiResponse(200, "{\"module\":\"$module\",\"data\":[]}")
                }
            }
        }
        method == "POST" && path.startsWith("/api/action/") ->
            ApiResponse(403, "{\"error\":\"approval_required\"}")
        else -> ApiResponse(404, "{\"error\":\"not_found\"}")
    }

    companion object {
        const val BIND_ADDRESS = "127.0.0.1"
        const val PORT = 8765
        private val MODULE_ID = Regex("^[A-Za-z0-9_-]+$")
        private val MODULE_PERMISSIONS = mapOf(
            "sms" to SimurgPermission.READ_SMS,
            "daily" to SimurgPermission.SCHEDULE_EXACT_ALARM,
            "weather" to SimurgPermission.LOCATION
        )
        // quakes: no permission required
    }
}
