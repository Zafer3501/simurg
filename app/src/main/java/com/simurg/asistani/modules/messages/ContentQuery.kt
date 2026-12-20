package com.simurg.asistani.modules.messages

fun interface ContentQuery {
    fun query(uri: String, projection: Array<String>): List<Map<String, Any?>>
}
