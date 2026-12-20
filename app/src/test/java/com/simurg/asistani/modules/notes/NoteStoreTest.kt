package com.simurg.asistani.modules.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteStoreTest {
    private class FakeNoteStore {
        private val map = linkedMapOf<Long, Note>()
        private var nextId = 1L
        fun all(): List<Note> = map.values.sortedBy { it.updatedAt }
        fun insert(title: String, body: String, updatedAt: Long): Long {
            val id = nextId++
            map[id] = Note(id, title, body, updatedAt)
            return id
        }
        fun update(id: Long, title: String, body: String, updatedAt: Long): Boolean {
            val existing = map[id] ?: return false
            map[id] = existing.copy(title = title, body = body, updatedAt = updatedAt)
            return true
        }
        fun delete(id: Long): Boolean = map.remove(id) != null
    }

    @Test
    fun insertReturnsIdAndAllSortedByUpdatedAt() {
        val store = FakeNoteStore()
        val id1 = store.insert("a", "b", 200)
        val id2 = store.insert("c", "d", 100)
        assertTrue(id1 > 0)
        assertTrue(id2 > id1)
        assertEquals(listOf(id2, id1), store.all().map { it.id })
    }

    @Test
    fun updateExistingReturnsTrueMissingReturnsFalse() {
        val store = FakeNoteStore()
        val id = store.insert("a", "b", 1)
        assertTrue(store.update(id, "a2", "b2", 2))
        assertEquals("a2", store.all().first().title)
        assertFalse(store.update(999, "x", "y", 3))
    }

    @Test
    fun deleteExistingReturnsTrueMissingReturnsFalse() {
        val store = FakeNoteStore()
        val id = store.insert("a", "b", 1)
        assertTrue(store.delete(id))
        assertFalse(store.delete(id))
    }
}
