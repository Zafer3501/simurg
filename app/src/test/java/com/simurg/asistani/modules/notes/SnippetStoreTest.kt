package com.simurg.asistani.modules.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnippetStoreTest {
    private class FakeSnippetStore {
        private val map = linkedMapOf<Long, Snippet>()
        private var nextId = 1L
        fun all(): List<Snippet> = map.values.toList()
        fun insert(name: String, code: String, language: String): Long {
            val id = nextId++
            map[id] = Snippet(id, name, code, language)
            return id
        }
        fun delete(id: Long): Boolean = map.remove(id) != null
    }

    @Test
    fun insertAndAll() {
        val store = FakeSnippetStore()
        val id = store.insert("hello", "println(\"hi\")", "kotlin")
        assertTrue(id > 0)
        assertEquals("kotlin", store.all().first().language)
    }

    @Test
    fun deleteExistingReturnsTrueMissingFalse() {
        val store = FakeSnippetStore()
        val id = store.insert("n", "c", "sh")
        assertTrue(store.delete(id))
        assertFalse(store.delete(id))
    }
}
