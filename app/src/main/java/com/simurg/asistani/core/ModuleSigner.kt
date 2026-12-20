package com.simurg.asistani.core

fun interface ModuleSigner {
    fun sign(payload: String): String
}
