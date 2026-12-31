package com.simurg.asistani.modules.aiupdate

import android.database.sqlite.SQLiteDatabase

class AiUpdateStore(private val db: SQLiteDatabase) {
    fun save(id: String, version: String) {
        db.execSQL(
            "INSERT OR REPLACE INTO ai_updates(id, version) VALUES(?, ?)",
            arrayOf<Any>(id, version)
        )
    }

    fun latest(id: String): String? {
        val c = db.rawQuery("SELECT version FROM ai_updates WHERE id = ?", arrayOf(id))
        c.use {
            if (!it.moveToFirst()) return null
            return it.getString(0)
        }
    }

    fun remove(id: String) {
        db.execSQL("DELETE FROM ai_updates WHERE id = ?", arrayOf<Any>(id))
    }
}
