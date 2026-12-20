package com.simurg.asistani.modules.messages

import com.simurg.asistani.core.PermissionGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsCallReaderTest {
    private val fakeQuery = ContentQuery { uri, _ ->
        if (uri.contains("sms")) {
            listOf(mapOf("address" to "+905551234567", "body" to "merhaba", "date" to 1234L, "type" to 1))
        } else {
            listOf(mapOf("number" to "+902226778899", "date" to 5678L, "duration" to 120, "type" to 2))
        }
    }

    @Test
    fun smsIsSuccessfulWithCorrectAddressAndBody() {
        val reader = SmsCallReader(fakeQuery, PermissionGate { true })
        val result = reader.sms()
        assertTrue(result.isSuccess)
        assertEquals("+905551234567", result.getOrNull()!![0].address)
        assertEquals("merhaba", result.getOrNull()!![0].body)
    }

    @Test
    fun callsIsSuccessfulWithCorrectDuration() {
        val reader = SmsCallReader(fakeQuery, PermissionGate { true })
        val result = reader.calls()
        assertTrue(result.isSuccess)
        assertEquals(120, result.getOrNull()!![0].duration)
        assertEquals("+902226778899", result.getOrNull()!![0].number)
    }

    @Test
    fun permissionRequiredReturnsFailureForBoth() {
        val reader = SmsCallReader(fakeQuery, PermissionGate { false })
        assertTrue(reader.sms().isFailure)
        assertTrue(reader.calls().isFailure)
    }

    @Test
    fun emptyRowsReturnsEmptyList() {
        val reader = SmsCallReader(ContentQuery { _, _ -> emptyList() }, PermissionGate { true })
        assertTrue(reader.sms().isSuccess)
        assertEquals(emptyList<SmsRecord>(), reader.sms().getOrNull())
        assertEquals(emptyList<CallRecord>(), reader.calls().getOrNull())
    }
}
