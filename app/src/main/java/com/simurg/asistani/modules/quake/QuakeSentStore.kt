package com.simurg.asistani.modules.quake

import android.database.sqlite.SQLiteDatabase

class QuakeSentStore(private val db: SQLiteDatabase) {
    fun markSent(key: String, sentAtMillis: Long) {
        db.execSQL(
            "INSERT OR REPLACE INTO quake_sent(key, sent_at_millis) VALUES(?, ?)",
            arrayOf<Any>(key, sentAtMillis)
        )
    }

    fun wasSentWithin(key: String, nowMillis: Long, windowMillis: Long): Boolean {
        val c = db.rawQuery("SELECT sent_at_millis FROM quake_sent WHERE key = ?", arrayOf(key))
        c.use {
            if (!it.moveToFirst()) return false
            val sentAt = it.getLong(0)
            return nowMillis - sentAt < windowMillis
        }
    }

    companion object {
        const val WINDOW_MS = 15 * 60 * 1000L
        fun keyOf(event: Earthquake): String = "${event.timeMillis}:${event.magnitude}:${event.place}"
    }
}
