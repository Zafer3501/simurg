package com.simurg.asistani.core

import java.security.MessageDigest

object LocalModuleCatalog {
    fun manifests(signer: ModuleSigner): List<ModuleManifest> {
        val specs = listOf(
            ModuleSpec("notifications", "Bildirim merkezi", 1, listOf("NOTIFICATION_LISTENER")),
            ModuleSpec("sms", "SMS ve arama kayıtları", 1, listOf("READ_SMS", "READ_CALL_LOG")),
            ModuleSpec("device", "Teknik durum", 1, emptyList()),
            ModuleSpec("calendar", "Takvim", 1, listOf("READ_CALENDAR")),
            ModuleSpec("daily", "Günlük işler", 1, listOf("SCHEDULE_EXACT_ALARM")),
            ModuleSpec("weather", "Hava durumu", 1, listOf("LOCATION")),
            ModuleSpec("quakes", "Deprem ağı", 1, emptyList()),
            ModuleSpec("translation", "Çeviri", 1, emptyList()),
            ModuleSpec("ai_updates", "AI güncellemeleri", 1, emptyList()),
            ModuleSpec("cargo", "Kargo takibi", 1, listOf("NOTIFICATION_LISTENER")),
            ModuleSpec("notes", "Notlar ve snippetlar", 1, emptyList())
        )
        return specs.map { spec ->
            val draft = ModuleManifest(
                id = spec.id,
                name = spec.name,
                version = spec.version,
                permissions = spec.permissions,
                contentHash = sha256("${spec.id}|${spec.name}|${spec.version}|${spec.permissions.joinToString(",")}"),
                signature = ""
            )
            draft.copy(signature = signer.sign(draft.canonicalPayload()))
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private data class ModuleSpec(
        val id: String,
        val name: String,
        val version: Int,
        val permissions: List<String>
    )
}
