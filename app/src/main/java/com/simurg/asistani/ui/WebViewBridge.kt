package com.simurg.asistani.ui

import android.webkit.JavascriptInterface
import com.simurg.asistani.core.ModuleRegistry
import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.core.SimurgPermission

object WebViewAllowlist {
    private val ALLOWED = setOf("getStatus", "listModules", "openPermissionSettings")

    fun isAllowed(method: String): Boolean = method in ALLOWED
}

class WebViewBridge(
    private val gate: PermissionGate,
    private val registry: ModuleRegistry
) {
    @JavascriptInterface
    fun getStatus(): String = "{\"permissions\":[]}"

    @JavascriptInterface
    fun listModules(): String = "{\"modules\":${registry.all().size}}"

    @JavascriptInterface
    fun openPermissionSettings(name: String): String {
        val permission = runCatching { SimurgPermission.valueOf(name) }.getOrNull()
        return permission?.name ?: "unknown"
    }
}
