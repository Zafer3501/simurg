package com.simurg.asistani.data

import android.database.sqlite.SQLiteDatabase
import com.simurg.asistani.alarms.AlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyTaskActionTest {
    private class FakeStore : DailyTaskStore(null) {
        private val map = mutableMapOf<Long, DailyTask>()
        private var nextId = 1L

        override fun all(): List<DailyTask> = map.values.toList()
        override fun insert(title: String, dueAtMillis: Long): Long {
            val id = nextId++
            map[id] = DailyTask(id, title, dueAtMillis, false)
            return id
        }
        override fun setDone(id: Long, done: Boolean): Boolean {
            val t = map[id] ?: return false
            map[id] = t.copy(done = done)
            return true
        }
    }

    private class RecordingSetter : com.simurg.asistani.alarms.ExactAlarmSetter {
        var scheduled: DailyTask? = null
        override fun set(task: DailyTask) {
            scheduled = task
        }
    }

    @Test
    fun addSucceedsAndSchedulesAlarmWhenPermissionGranted() {
        val store = FakeStore()
        val setter = RecordingSetter()
        val actions = DailyTaskActions(store, AlarmScheduler({ true }, setter))
        val result = actions.add("diş doktoru", 12_345L)
        assertTrue(result.isSuccess)
        assertEquals("diş doktoru", result.getOrNull()?.title)
        assertEquals(12_345L, result.getOrNull()?.dueAtMillis)
        assertEquals("diş doktoru", setter.scheduled?.title)
    }

    @Test
    fun addFailsAndSkipsAlarmWhenPermissionMissing() {
        val store = FakeStore()
        val setter = RecordingSetter()
        val actions = DailyTaskActions(store, AlarmScheduler({ false }, setter))
        val result = actions.add("x", 1L)
        assertTrue(result.isFailure)
        assertEquals(null, setter.scheduled)
    }

    @Test
    fun completeSucceedsForExistingId() {
        val store = FakeStore()
        val actions = DailyTaskActions(store, AlarmScheduler({ true }, RecordingSetter()))
        val id = actions.add("x", 1L).getOrNull()!!.id
        val result = actions.complete(id)
        assertTrue(result.isSuccess)
        assertTrue(store.all().find { it.id == id }?.done == true)
    }

    @Test
    fun completeFailsForUnknownId() {
        val store = FakeStore()
        val actions = DailyTaskActions(store, AlarmScheduler({ true }, RecordingSetter()))
        assertTrue(actions.complete(999L).isFailure)
    }

    @Test
    fun allowlistIncludesAddDailyTaskAndRejectsDeleteAll() {
        assertTrue(com.simurg.asistani.ui.WebViewAllowlist.isAllowed("addDailyTask"))
        assertTrue(com.simurg.asistani.ui.WebViewAllowlist.isAllowed("getTranslationStatus"))
        assertTrue(com.simurg.asistani.ui.WebViewAllowlist.isAllowed("copyCommandForTermux"))
        assertTrue(com.simurg.asistani.ui.WebViewAllowlist.isAllowed("openTermuxWithCommand"))
        assertFalse(com.simurg.asistani.ui.WebViewAllowlist.isAllowed("deleteAll"))
    }
}
