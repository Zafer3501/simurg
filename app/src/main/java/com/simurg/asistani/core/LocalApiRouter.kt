package com.simurg.asistani.core

data class ApiResponse(val status: Int, val body: String)

class LocalApiRouter(
    private val registry: ModuleRegistry,
    private val gate: PermissionGate = PermissionGate { true },
    private val dataProvider: ((String) -> String?)? = null
) {
    fun handle(method: String, path: String): ApiResponse = when {
        method == "GET" && path == "/" ->
            ApiResponse(200, "{\"status\":\"ok\",\"modules\":${registry.all().size}}")
        method == "GET" && path == "/api/modules" -> {
            val modulesJson = registry.all().joinToString(",") { manifest ->
                "{\"id\":\"${jsonEscape(manifest.id)}\",\"name\":\"${jsonEscape(manifest.name)}\",\"version\":${manifest.version}}"
            }
            ApiResponse(200, "{\"modules\":[$modulesJson]}")
        }
        method == "GET" && path.startsWith("/api/data/") -> {
            val module = path.removePrefix("/api/data/")
            if (!MODULE_ID.matches(module)) {
                ApiResponse(404, "{\"error\":\"not_found\"}")
            } else {
                val permission = MODULE_PERMISSIONS[module]
                if (permission != null && !gate.isGranted(permission)) {
                    ApiResponse(403, "{\"error\":\"permission_required\",\"permissions\":[\"${permission.name}\"]}")
                } else {
                    val dataJson = dataProvider?.invoke(module) ?: "[]"
                    ApiResponse(200, "{\"module\":\"$module\",\"data\":$dataJson}")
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

        internal fun jsonEscape(value: String): String {
            val sb = StringBuilder(value.length + 8)
            for (ch in value) {
                when (ch) {
                    '\\' -> sb.append("\\\\")
                    '"' -> sb.append("\\\"")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> if (ch.code < 0x20) {
                        sb.append("\\u%04x".format(ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
            return sb.toString()
        }
    }
}
