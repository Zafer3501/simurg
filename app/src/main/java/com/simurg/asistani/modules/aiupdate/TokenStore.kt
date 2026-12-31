package com.simurg.asistani.modules.aiupdate

interface TokenStore {
    fun get(key: String): String?
    fun set(key: String, value: String)
    fun has(key: String): Boolean
}

/** In-memory implementation for tests; real device impl uses Android Keystore. */
class InMemoryTokenStore : TokenStore {
    private val map = mutableMapOf<String, String>()
    override fun get(key: String): String? = map[key]
    override fun set(key: String, value: String) { map[key] = value }
    override fun has(key: String): Boolean = map.containsKey(key)
}
