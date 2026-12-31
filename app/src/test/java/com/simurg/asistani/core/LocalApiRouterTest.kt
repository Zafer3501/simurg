package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalApiRouterTest {
    private val registry = ModuleRegistry()
    private val router = LocalApiRouter(registry, PermissionGate { true })

    @Test
    fun healthEndpointReturnsOk() {
        val response = router.handle("GET", "/")
        assertEquals(200, response.status)
        assertTrue(response.body.contains("\"status\":\"ok\""))
    }

    @Test
    fun modulesEndpointReturnsOk() {
        assertEquals(200, router.handle("GET", "/api/modules").status)
    }

    @Test
    fun smsDataEndpointReturnsOkWhenPermissionGranted() {
        assertEquals(200, router.handle("GET", "/api/data/sms").status)
    }

    @Test
    fun smsDataWithoutPermissionReturns403() {
        val gated = LocalApiRouter(registry, PermissionGate { false })
        val response = gated.handle("GET", "/api/data/sms")
        assertEquals(403, response.status)
        assertTrue(response.body.contains("permission_required"))
        assertTrue(response.body.contains("READ_SMS"))
    }

    @Test
    fun postActionWithoutApprovalIsForbidden() {
        assertEquals(403, router.handle("POST", "/api/action/x").status)
    }

    @Test
    fun weatherDataWithoutLocationPermissionReturns403() {
        val gated = LocalApiRouter(registry, PermissionGate { false })
        val response = gated.handle("GET", "/api/data/weather")
        assertEquals(403, response.status)
        assertTrue(response.body.contains("permission_required"))
        assertTrue(response.body.contains("LOCATION"))
    }

    @Test
    fun weatherDataWithLocationPermissionReturnsOk() {
        val response = router.handle("GET", "/api/data/weather")
        assertEquals(200, response.status)
    }

    @Test
    fun unknownRouteReturns404() {
        assertEquals(404, router.handle("GET", "/bilinmeyen").status)
    }

    @Test
    fun bindAddressIsLocalhostOnly() {
        assertEquals("127.0.0.1", LocalApiRouter.BIND_ADDRESS)
        assertEquals(8765, LocalApiRouter.PORT)
    }

    @Test
    fun modulesEndpointListsRegisteredModules() {
        val signer = DebugModuleSigner()
        val reg = ModuleRegistry(ModuleManifestVerifier(), signer.publicKeyEncoded)
        LocalModuleCatalog.manifests(signer).forEach { reg.register(it).getOrThrow() }
        val r = LocalApiRouter(reg, PermissionGate { true })
        val response = r.handle("GET", "/api/modules")
        assertEquals(200, response.status)
        assertTrue(response.body.contains("\"id\":\"notifications\""))
        assertTrue(response.body.contains("\"id\":\"notes\""))
    }

    @Test
    fun dataEndpointUsesDataProviderWhenGranted() {
        val r = LocalApiRouter(registry, PermissionGate { true }) { module ->
            if (module == "notes") "[{\"id\":1}]" else null
        }
        val notes = r.handle("GET", "/api/data/notes")
        assertEquals(200, notes.status)
        assertEquals("{\"module\":\"notes\",\"data\":[{\"id\":1}]}", notes.body)
        val fallback = r.handle("GET", "/api/data/device")
        assertEquals("{\"module\":\"device\",\"data\":[]}", fallback.body)
    }

    @Test
    fun jsonEscapeHandlesControlCharacters() {
        assertEquals("a\\nb\\rc\\td\\\"e\\\\f\\u0001", LocalApiRouter.jsonEscape("a\nb\rc\td\"e\\f\u0001"))
    }
}
