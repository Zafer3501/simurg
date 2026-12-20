package com.simurg.asistani.core

sealed class NetworkResult {
    data object Ok : NetworkResult()
    data class Fail(val reason: String) : NetworkResult()
}
