package com.simurg.asistani.modules.notifications

object NotificationCategorizer {
    fun categorize(packageName: String, text: String): String {
        val lower = packageName.lowercase()
        val textLower = text.lowercase()
        return when {
            textLower.contains("kargo") || textLower.contains("kurye") -> "kargo"
            lower.contains("whatsapp") || lower.contains("telegram") || lower.contains("instagram") -> "sosyal"
            lower.contains("messaging") || lower.contains("sms") -> "sms"
            else -> "diger"
        }
    }
}
