package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModuleCatalogTest {
    @Test
    fun manifestsContainsSevenModulesInExpectedOrder() {
        val modules = LocalModuleCatalog.manifests { "imza" }
        assertEquals(7, modules.size)
        assertEquals(listOf("notifications", "sms", "device", "calendar", "daily", "weather", "quakes"),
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
