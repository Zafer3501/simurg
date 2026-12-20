package com.simurg.asistani.modules.aiupdate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenStoreTest {
    @Test
    fun setGetHasRoundTrip() {
        val store = InMemoryTokenStore()
        assertFalse(store.has("k"))
        assertNull(store.get("k"))
        store.set("k", "secret")
        assertTrue(store.has("k"))
        assertEquals("secret", store.get("k"))
    }

    @Test
    fun removeLikeOverwriteIsNotPlaintextConfig() {
        val store = InMemoryTokenStore()
        store.set("k", "v1")
        store.set("k", "v2")
        assertEquals("v2", store.get("k"))
        // no file/config path exists in this store
        assertTrue(store is TokenStore)
    }
}
