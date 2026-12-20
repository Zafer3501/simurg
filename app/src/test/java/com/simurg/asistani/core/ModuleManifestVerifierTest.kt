package com.simurg.asistani.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

class ModuleManifestVerifierTest {
    private lateinit var keyPair: KeyPair
    private lateinit var publicKeyEncoded: String
    private lateinit var verifier: ModuleManifestVerifier

    @Before
    fun setUp() {
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        keyPair = generator.generateKeyPair()
        publicKeyEncoded = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        verifier = ModuleManifestVerifier()
    }

    private fun sign(payload: String): String {
        val signer = Signature.getInstance("SHA256withRSA")
        signer.initSign(keyPair.private)
        signer.update(payload.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(signer.sign())
    }

    private fun validManifest(): ModuleManifest {
        val draft = ModuleManifest(
            id = "notification-center",
            name = "Bildirim merkezi",
            version = 1,
            permissions = listOf("NOTIFICATION_LISTENER"),
            contentHash = "abc123",
            signature = ""
        )
        return draft.copy(signature = sign(draft.canonicalPayload()))
    }

    @Test
    fun validSignatureAndHashPass() {
        assertTrue(verifier.isValid(validManifest(), publicKeyEncoded))
    }

    @Test
    fun tamperedHashFails() {
        val manifest = validManifest().copy(contentHash = "tampered")
        assertEquals(false, verifier.isValid(manifest, publicKeyEncoded))
    }

    @Test
    fun tamperedPermissionsInvalidateSignature() {
        val manifest = validManifest().copy(
            permissions = listOf("READ_SMS", "READ_CALL_LOG")
        )
        assertEquals(false, verifier.isValid(manifest, publicKeyEncoded))
    }

    @Test
    fun unknownPermissionRegistrationFails() {
        val registry = ModuleRegistry(verifier, publicKeyEncoded)
        val manifest = validManifest().copy(permissions = listOf("BILINMEYEN_IZIN"))
        assertTrue(registry.register(manifest).isFailure)
    }

    @Test
    fun duplicateIdRegistrationFails() {
        val registry = ModuleRegistry(verifier, publicKeyEncoded)
        val manifest = validManifest()
        assertTrue(registry.register(manifest).isSuccess)
        assertTrue(registry.register(manifest.copy(name = "Baska ad")).isFailure)
    }
}
