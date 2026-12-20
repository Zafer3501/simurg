package com.simurg.asistani.modules.cargo

import android.database.sqlite.SQLiteDatabase

object CargoRuleDefaults {
    fun defaults(): List<CargoRule> = listOf(
        CargoRule("yurtici", listOf("kargonuz yola", "yola çıktı", "yola cikti", "yurtici"), CargoStage.YOLDA),
        CargoRule("teslim", listOf("teslim edildi", "teslimat tamamlandı"), CargoStage.TESLIM_EDILDI),
        CargoRule("kurye", listOf("kuryede", "kuryeye teslim"), CargoStage.KURYEDE),
        CargoRule("toplama", listOf("toplandı", "alındı"), CargoStage.MAL_TOPLANDI)
    )
}

class CargoRuleStore(private val db: SQLiteDatabase) {
    fun rules(): List<CargoRule> {
        ensureTable()
        val c = db.rawQuery("SELECT id, keywords, stage FROM cargo_rules ORDER BY rowid ASC", null)
        c.use {
            val out = mutableListOf<CargoRule>()
            while (it.moveToNext()) {
                val id = it.getString(0)
                val keywords = it.getString(1).split("|").filter { s -> s.isNotBlank() }
                val stage = runCatching { CargoStage.valueOf(it.getString(2)) }.getOrDefault(CargoStage.BILINMIYOR)
                out += CargoRule(id, keywords, stage)
            }
            if (out.isEmpty()) {
                resetDefaults()
                return rules()
            }
            return out
        }
    }

    fun save(rules: List<CargoRule>) {
        ensureTable()
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM cargo_rules")
            for (rule in rules) {
                db.execSQL(
                    "INSERT INTO cargo_rules(id, keywords, stage) VALUES(?, ?, ?)",
                    arrayOf<Any>(rule.id, rule.keywords.joinToString("|"), rule.stage.name)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun resetDefaults() {
        save(CargoRuleDefaults.defaults())
    }

    private fun ensureTable() {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cargo_rules (
                id TEXT PRIMARY KEY,
                keywords TEXT NOT NULL,
                stage TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}
