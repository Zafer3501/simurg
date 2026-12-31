package com.simurg.asistani.modules.aiupdate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import javax.crypto.KeyGenerator

class KeystoreTokenStoreTest {
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cipher = AesGcmTokenCipher { key }

    @Test
    fun encryptAndDecryptRoundTrip() {
        val secret = "ghp_example_secret_12345"
        val encoded = cipher.encrypt(secret)
        assertNotEquals(secret, encoded)
        assertEquals(secret, cipher.decrypt(encoded))
    }

    @Test
    fun encryptUsesFreshRandomIvEachTime() {
        val first = cipher.encrypt("same-value")
        val second = cipher.encrypt("same-value")
        assertNotEquals(first, second)
        assertEquals("same-value", cipher.decrypt(first))
        assertEquals("same-value", cipher.decrypt(second))
    }

    @Test
    fun decryptRejectsTamperedOrInvalidData() {
        assertNull(cipher.decrypt("not-valid-base64!!!"))
        assertNull(cipher.decrypt("AAAA"))
        val encoded = cipher.encrypt("secret")
        val chars = encoded.toCharArray()
        chars[chars.lastIndex] = if (chars.last() == 'A') 'B' else 'A'
        assertNull(cipher.decrypt(String(chars)))
    }
}
