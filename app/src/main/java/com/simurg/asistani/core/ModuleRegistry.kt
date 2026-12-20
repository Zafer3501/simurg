package com.simurg.asistani.core

class ModuleRegistry(
    private val verifier: ModuleManifestVerifier = ModuleManifestVerifier(),
    private val publicKeyEncoded: String = ""
) {
    private val modules = LinkedHashMap<String, ModuleManifest>()

    fun register(manifest: ModuleManifest): Result<Unit> = runCatching {
        require(manifest.id.isNotBlank())
        require(manifest.permissions.all { it in ModuleManifest.KNOWN_PERMISSIONS })
        require(verifier.isValid(manifest, publicKeyEncoded))
        require(!modules.containsKey(manifest.id))
        modules[manifest.id] = manifest
    }

    fun all(): List<ModuleManifest> = modules.values.toList()
}
