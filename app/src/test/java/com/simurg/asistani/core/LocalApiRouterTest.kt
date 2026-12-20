package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalApiRouterTest {
    private val registry = ModuleRegistry(ModuleManifestVerifier(), "dummy-public-key")
    private val router = LocalApiRouter(registry)

    @Test
    fun healthEndpointReturnsOk() {
        val response = router.handle("GET", "/")
        assertEquals(200, response.status)
        assertEquals(true, response.body.contains("\"status\":\"ok\""))
    }

    @Test
    fun modulesEndpointReturnsOk() {
        assertEquals(200, router.handle("GET", "/api/modules").status)
    }

    @Test
    fun smsDataEndpointReturnsOk() {
        assertEquals(200, router.handle("GET", "/api/data/sms").status)
    }

    @Test
    fun postActionWithoutApprovalIsForbidden() {
        assertEquals(403, router.handle("POST", "/api/action/x").status)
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
}
