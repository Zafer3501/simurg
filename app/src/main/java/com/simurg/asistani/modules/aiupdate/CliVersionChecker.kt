package com.simurg.asistani.modules.aiupdate

interface CliVersionChecker {
    fun version(cli: String): Result<String>
}

class UnsupportedCliVersionChecker : CliVersionChecker {
    override fun version(cli: String): Result<String> = Result.failure(IllegalStateException("unsupported"))
}
