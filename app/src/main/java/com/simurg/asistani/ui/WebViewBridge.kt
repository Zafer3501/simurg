package com.simurg.asistani.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
    private val registry: ModuleRegistry,
    private val context: Context? = null
) {
    @JavascriptInterface
    fun getStatus(): String {
        val permissions = SimurgPermission.entries.joinToString(",") { permission ->
            "{\"name\":\"${permission.name}\",\"granted\":${gate.isGranted(permission)}}"
        }
        return "{\"permissions\":[$permissions],\"modules\":${registry.all().size}}"
    }

    @JavascriptInterface
    fun listModules(): String = "{\"modules\":${registry.all().size}}"

    @JavascriptInterface
    fun openPermissionSettings(name: String): String {
        val permission = runCatching { SimurgPermission.valueOf(name) }.getOrNull()
            ?: return "unknown"
        val context = context ?: return permission.name

        val intent = when (permission) {
            SimurgPermission.NOTIFICATION_LISTENER ->
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            SimurgPermission.SCHEDULE_EXACT_ALARM ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                } else {
                    appDetailsIntent(context)
                }
            else -> appDetailsIntent(context)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
        return permission.name
    }

    private fun appDetailsIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
}
