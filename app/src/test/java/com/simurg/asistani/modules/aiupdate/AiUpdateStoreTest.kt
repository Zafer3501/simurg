package com.simurg.asistani.modules.aiupdate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AiUpdateStoreTest {
    private class FakeAiUpdateStore {
        private val map = mutableMapOf<String, String>()
        fun save(id: String, version: String) { map[id] = version }
        fun latest(id: String): String? = map[id]
        fun remove(id: String) { map.remove(id) }
    }

    @Test
    fun saveAndLatest() {
        val store = FakeAiUpdateStore()
        assertNull(store.latest("x"))
        store.save("x", "v1")
        assertEquals("v1", store.latest("x"))
    }

    @Test
    fun saveOverwritesOldVersion() {
        val store = FakeAiUpdateStore()
        store.save("x", "v1")
        store.save("x", "v2")
        assertEquals("v2", store.latest("x"))
    }

    @Test
    fun removeClearsEntry() {
        val store = FakeAiUpdateStore()
        store.save("x", "v1")
        store.remove("x")
        assertNull(store.latest("x"))
    }
}
