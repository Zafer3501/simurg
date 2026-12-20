package com.simurg.asistani.ui

import com.simurg.asistani.core.ModuleRegistry
import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.core.SimurgPermission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WebViewBridgeTest {
    private val registry = ModuleRegistry()

    @Test
    fun getStatusReportsRealPermissionState() {
        val bridge = WebViewBridge(
            PermissionGate { it == SimurgPermission.READ_SMS },
            registry
        )
        val status = bridge.getStatus()
        assertTrue(status.contains("\"name\":\"READ_SMS\",\"granted\":true"))
        assertTrue(status.contains("\"name\":\"READ_CALENDAR\",\"granted\":false"))
    }

    @Test
    fun openPermissionSettingsResolvesKnownPermission() {
        val bridge = WebViewBridge(PermissionGate { false }, registry)
        assertEquals("READ_SMS", bridge.openPermissionSettings("READ_SMS"))
        assertEquals("unknown", bridge.openPermissionSettings("BILINMEYEN"))
    }

    @Test
    fun allowlistDoesNotExposeFileActions() {
        assertEquals(false, WebViewAllowlist.isAllowed("deleteFile"))
        assertEquals(true, WebViewAllowlist.isAllowed("getStatus"))
    }
}
