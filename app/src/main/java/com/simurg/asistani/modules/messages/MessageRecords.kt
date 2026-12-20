package com.simurg.asistani.modules.messages

data class SmsRecord(val address: String, val body: String, val date: Long, val type: Int)
data class CallRecord(val number: String, val date: Long, val duration: Int, val type: Int)
