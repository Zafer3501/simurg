package com.simurg.asistani.modules.notes

import android.database.sqlite.SQLiteDatabase

class SnippetStore(private val db: SQLiteDatabase) {
    fun all(): List<Snippet> {
        ensureTable()
        val c = db.rawQuery("SELECT id, name, code, language FROM snippets ORDER BY id ASC", null)
        c.use {
            val out = mutableListOf<Snippet>()
            while (it.moveToNext()) {
                out += Snippet(it.getLong(0), it.getString(1), it.getString(2), it.getString(3))
            }
            return out
        }
    }

    fun insert(name: String, code: String, language: String): Long {
        ensureTable()
        db.execSQL(
            "INSERT INTO snippets(name, code, language) VALUES(?, ?, ?)",
            arrayOf<Any>(name, code, language)
        )
        val c = db.rawQuery("SELECT last_insert_rowid()", null)
        c.use { it.moveToFirst(); return it.getLong(0) }
    }

    fun delete(id: Long): Boolean {
        ensureTable()
        db.execSQL("DELETE FROM snippets WHERE id=?", arrayOf<Any>(id))
        val c = db.rawQuery("SELECT changes()", null)
        c.use { it.moveToFirst(); return it.getLong(0) > 0 }
    }

    private fun ensureTable() {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS snippets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                code TEXT NOT NULL,
                language TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}
