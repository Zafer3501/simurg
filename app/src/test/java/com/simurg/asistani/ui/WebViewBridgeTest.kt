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
        assertEquals(true, WebViewAllowlist.isAllowed("saveTranslationConfig"))
        assertEquals(true, WebViewAllowlist.isAllowed("saveGithubToken"))
        assertEquals(true, WebViewAllowlist.isAllowed("hasGithubToken"))
    }

    @Test
    fun tokenStoreSettingsNeverExposeRawSecrets() {
        val store = com.simurg.asistani.modules.aiupdate.InMemoryTokenStore()
        val bridge = WebViewBridge(PermissionGate { true }, registry, tokenStore = store)
        assertEquals("{\"status\":\"setup_required\"}", bridge.getTranslationStatus())
        assertEquals("{\"configured\":false}", bridge.hasGithubToken())
        assertTrue(bridge.saveTranslationConfig("http://evil.example", "k").contains("invalid_endpoint"))
        assertEquals("{\"ok\":true}", bridge.saveTranslationConfig("https://tr.example.org", "tr-secret"))
        assertEquals("{\"status\":\"configured\"}", bridge.getTranslationStatus())
        assertEquals("{\"ok\":true,\"configured\":true}", bridge.saveGithubToken("ghp-secret"))
        assertEquals("{\"configured\":true}", bridge.hasGithubToken())
    }
}
