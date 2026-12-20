package com.simurg.asistani.core

data class ApiResponse(val status: Int, val body: String)

class LocalApiRouter(private val registry: ModuleRegistry) {
    fun handle(method: String, path: String): ApiResponse = when {
        method == "GET" && path == "/" -> ApiResponse(200, "{\"status\":\"ok\",\"modules\":${registry.all().size}}")
        method == "GET" && path == "/api/modules" -> ApiResponse(200, "{\"modules\":[]}")
        method == "GET" && path.startsWith("/api/data/") -> ApiResponse(200, "{\"module\":\"${path.removePrefix("/api/data/")}\",\"data\":[]}")
        method == "POST" && path.startsWith("/api/action/") -> ApiResponse(403, "{\"error\":\"approval_required\"}")
        else -> ApiResponse(404, "{\"error\":\"not_found\"}")
    }

    companion object {
        const val BIND_ADDRESS = "127.0.0.1"
        const val PORT = 8765
    }
}
