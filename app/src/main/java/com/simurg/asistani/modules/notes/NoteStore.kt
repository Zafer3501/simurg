package com.simurg.asistani.modules.notes

import android.database.sqlite.SQLiteDatabase

class NoteStore(private val db: SQLiteDatabase) {
    fun all(): List<Note> {
        ensureTable()
        val c = db.rawQuery("SELECT id, title, body, updated_at FROM notes ORDER BY updated_at ASC", null)
        c.use {
            val out = mutableListOf<Note>()
            while (it.moveToNext()) {
                out += Note(it.getLong(0), it.getString(1), it.getString(2), it.getLong(3))
            }
            return out
        }
    }

    fun insert(title: String, body: String, updatedAt: Long = System.currentTimeMillis()): Long {
        ensureTable()
        db.execSQL(
            "INSERT INTO notes(title, body, updated_at) VALUES(?, ?, ?)",
            arrayOf<Any>(title, body, updatedAt)
        )
        val c = db.rawQuery("SELECT last_insert_rowid()", null)
        c.use { it.moveToFirst(); return it.getLong(0) }
    }

    fun update(id: Long, title: String, body: String, updatedAt: Long = System.currentTimeMillis()): Boolean {
        ensureTable()
        db.execSQL(
            "UPDATE notes SET title=?, body=?, updated_at=? WHERE id=?",
            arrayOf<Any>(title, body, updatedAt, id)
        )
        val c = db.rawQuery("SELECT changes()", null)
        c.use { it.moveToFirst(); return it.getLong(0) > 0 }
    }

    fun delete(id: Long): Boolean {
        ensureTable()
        db.execSQL("DELETE FROM notes WHERE id=?", arrayOf<Any>(id))
        val c = db.rawQuery("SELECT changes()", null)
        c.use { it.moveToFirst(); return it.getLong(0) > 0 }
    }

    private fun ensureTable() {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}
