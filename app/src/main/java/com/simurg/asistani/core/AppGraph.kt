package com.simurg.asistani.core

import android.content.Context

class AppGraph(
    context: Context,
    signer: ModuleSigner,
    publicKeyEncoded: String
) {
    val modules: List<ModuleManifest> = LocalModuleCatalog.manifests(signer)

    val registry: ModuleRegistry = ModuleRegistry(ModuleManifestVerifier(), publicKeyEncoded)
        .also { reg -> modules.forEach { reg.register(it).getOrThrow() } }

    val gate: PermissionGate = PermissionGate { permission ->
        PermissionChecker.isGranted(context, permission)
    }
}
