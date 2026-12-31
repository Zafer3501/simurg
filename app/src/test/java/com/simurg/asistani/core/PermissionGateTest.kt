package com.simurg.asistani.core

import com.simurg.asistani.ui.WebViewAllowlist
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionGateTest {
    private fun manifest(id: String, permissions: List<String>) = ModuleManifest(
        id = id, name = id, version = 1, permissions = permissions,
        contentHash = "x", signature = "x"
    )

    @Test
    fun duplicatePermissionAppearsOnce() {
        val gate = PermissionGate { false }
        val modules = listOf(
            manifest("a", listOf("READ_SMS")),
            manifest("b", listOf("READ_SMS"))
        )
        assertEquals(listOf(SimurgPermission.READ_SMS), gate.missingFor(modules))
    }

    @Test
    fun grantedPermissionIsOmitted() {
        val gate = PermissionGate { true }
        val modules = listOf(manifest("a", listOf("READ_SMS")))
        assertEquals(emptyList<SimurgPermission>(), gate.missingFor(modules))
    }

    @Test
    fun unknownPermissionNameIsIgnored() {
        val gate = PermissionGate { false }
        val modules = listOf(manifest("a", listOf("BILINMEYEN")))
        assertEquals(emptyList<SimurgPermission>(), gate.missingFor(modules))
    }

    @Test
    fun webViewAllowlistOnlyExposesSafeMethods() {
        assertEquals(false, WebViewAllowlist.isAllowed("deleteFile"))
        assertEquals(true, WebViewAllowlist.isAllowed("listModules"))
    }
}
