package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModuleCatalogTest {
    @Test
    fun manifestsContainsTenModulesInExpectedOrder() {
        val modules = LocalModuleCatalog.manifests { "imza" }
        assertEquals(10, modules.size)
        assertEquals(listOf("notifications", "sms", "device", "calendar", "daily", "weather", "quakes", "translation", "ai_updates", "cargo"),
            modules.map { it.id })
    }

    @Test
    fun permissionsMatchExpectedSetsInOrder() {
        val modules = LocalModuleCatalog.manifests { "imza" }
        assertEquals(listOf("NOTIFICATION_LISTENER"), modules[0].permissions)
        assertEquals(listOf("READ_SMS", "READ_CALL_LOG"), modules[1].permissions)
        assertEquals(emptyList<String>(), modules[2].permissions)
        assertEquals(listOf("READ_CALENDAR"), modules[3].permissions)
        assertEquals(listOf("SCHEDULE_EXACT_ALARM"), modules[4].permissions)
        assertEquals(listOf("LOCATION"), modules[5].permissions)
        assertEquals(emptyList<String>(), modules[6].permissions)
        assertEquals(emptyList<String>(), modules[7].permissions)
        assertEquals(emptyList<String>(), modules[8].permissions)
        assertEquals(listOf("NOTIFICATION_LISTENER"), modules[9].permissions)
    }

    @Test
    fun everyManifestCarriesTheSignerSignatureAndNonEmptyPayload() {
        val modules = LocalModuleCatalog.manifests { "imza" }
        for (module in modules) {
            assertEquals("imza", module.signature)
            assertTrue(module.canonicalPayload().isNotBlank())
        }
    }
}
