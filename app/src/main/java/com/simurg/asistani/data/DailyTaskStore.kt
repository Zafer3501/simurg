package com.simurg.asistani.data

import android.database.sqlite.SQLiteDatabase

open class DailyTaskStore(private val db: SQLiteDatabase? = null) {
    open fun all(): List<DailyTask> {
        val db = requireNotNull(db) { "daily task store requires a database" }
        val tasks = mutableListOf<DailyTask>()
        db.query("daily_tasks", null, null, null, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                tasks.add(DailyTask(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    dueAtMillis = cursor.getLong(cursor.getColumnIndexOrThrow("due_at")),
                    done = cursor.getInt(cursor.getColumnIndexOrThrow("done")) == 1
                ))
            }
        }
        return tasks
    }

    open fun insert(title: String, dueAtMillis: Long): Long {
        val db = requireNotNull(db) { "daily task store requires a database" }
        val values = android.content.ContentValues().apply {
            put("title", title)
            put("due_at", dueAtMillis)
            put("done", 0)
        }
        return db.insert("daily_tasks", null, values)
    }

    open fun setDone(id: Long, done: Boolean): Boolean {
        val db = requireNotNull(db) { "daily task store requires a database" }
        val values = android.content.ContentValues().apply {
            put("done", if (done) 1 else 0)
        }
        val changed = db.update("daily_tasks", values, "_id = ?", arrayOf(id.toString()))
        return changed > 0
    }
}
