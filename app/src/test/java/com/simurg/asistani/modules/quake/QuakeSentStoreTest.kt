package com.simurg.asistani.modules.quake

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuakeSentStoreTest {
    private class FakeQuakeSentStore {
        private val map = mutableMapOf<String, Long>()
        fun markSent(key: String, sentAtMillis: Long) { map[key] = sentAtMillis }
        fun wasSentWithin(key: String, nowMillis: Long, windowMillis: Long): Boolean {
            val sentAt = map[key] ?: return false
            return nowMillis - sentAt < windowMillis
        }
    }

    @Test
    fun notSentBeforeMark() {
        val s = FakeQuakeSentStore()
        assertFalse(s.wasSentWithin("k", 1000L, 100L))
    }

    @Test
    fun sentWithinWindowReturnsTrue() {
        val s = FakeQuakeSentStore()
        s.markSent("k", 1000L)
        assertTrue(s.wasSentWithin("k", 1050L, 100L))
    }

    @Test
    fun sentOutsideWindowReturnsFalse() {
        val s = FakeQuakeSentStore()
        s.markSent("k", 1000L)
        assertFalse(s.wasSentWithin("k", 1201L, 200L))
    }

    @Test
    fun keyOfUsesTimeMagnitudePlace() {
        val e = Earthquake(4.5, "Hatay", 1797774670733L)
        assertTrue(QuakeSentStore.keyOf(e).contains("1797774670733"))
        assertTrue(QuakeSentStore.keyOf(e).contains("4.5"))
        assertTrue(QuakeSentStore.keyOf(e).contains("Hatay"))
    }
}
