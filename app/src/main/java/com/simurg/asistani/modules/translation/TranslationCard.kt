package com.simurg.asistani.modules.translation

object TranslationCard {
    fun status(endpoint: String, apiKey: String): String =
        if (TranslationSetupCheck.isConfigured(endpoint, apiKey)) "configured" else "setup_required"
}
