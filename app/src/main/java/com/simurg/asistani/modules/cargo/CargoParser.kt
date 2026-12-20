package com.simurg.asistani.modules.cargo

import com.simurg.asistani.modules.notifications.NotificationRecord

import java.util.Locale

object CargoParser {
    fun parse(records: List<NotificationRecord>, rules: List<CargoRule>): Map<String, CargoStage> {
        val out = mutableMapOf<String, CargoStage>()
        for (record in records) {
            val text = norm(record.title + " " + record.text)
            val stage = rules.firstOrNull { rule -> rule.keywords.any { kw -> text.contains(norm(kw)) } }?.stage
                ?: CargoStage.BILINMIYOR
            out[record.packageName] = stage
        }
        return out
    }

    private fun norm(s: String): String = s.lowercase(Locale.forLanguageTag("tr"))
}
