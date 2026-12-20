package com.simurg.asistani.core

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

class ModuleManifestVerifier {
    fun isValid(manifest: ModuleManifest, publicKeyEncoded: String): Boolean = try {
        val keyBytes = Base64.getDecoder().decode(publicKeyEncoded)
        val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("SHA256withRSA")
        verifier.initVerify(key)
        verifier.update(manifest.canonicalPayload().toByteArray(Charsets.UTF_8))
        verifier.verify(Base64.getDecoder().decode(manifest.signature))
    } catch (_: Exception) {
        false
    }
}
