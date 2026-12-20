package com.simurg.asistani.modules.messages

import android.provider.CallLog
import android.provider.Telephony
import com.simurg.asistani.core.PermissionGate
import com.simurg.asistani.core.SimurgPermission

class SmsCallReader(
    private val query: ContentQuery,
    private val gate: PermissionGate
) {
    fun sms(): Result<List<SmsRecord>> {
        if (!gate.isGranted(SimurgPermission.READ_SMS)) {
            return Result.failure(IllegalStateException("permission_required"))
        }
        val rows = query.query(SMS_URI, arrayOf("address", "body", "date", "type"))
        return Result.success(rows.map { row ->
            SmsRecord(
                address = row["address"]?.toString() ?: "",
                body = row["body"]?.toString() ?: "",
                date = (row["date"] as? Number)?.toLong() ?: row["date"]?.toString()?.toLongOrNull() ?: 0L,
                type = (row["type"] as? Number)?.toInt() ?: row["type"]?.toString()?.toIntOrNull() ?: 0
            )
        })
    }

    fun calls(): Result<List<CallRecord>> {
        if (!gate.isGranted(SimurgPermission.READ_CALL_LOG)) {
            return Result.failure(IllegalStateException("permission_required"))
        }
        val rows = query.query(CALLS_URI, arrayOf("number", "date", "duration", "type"))
        return Result.success(rows.map { row ->
            CallRecord(
                number = row["number"]?.toString() ?: "",
                date = (row["date"] as? Number)?.toLong() ?: row["date"]?.toString()?.toLongOrNull() ?: 0L,
                duration = (row["duration"] as? Number)?.toInt() ?: row["duration"]?.toString()?.toIntOrNull() ?: 0,
                type = (row["type"] as? Number)?.toInt() ?: row["type"]?.toString()?.toIntOrNull() ?: 0
            )
        })
    }

    companion object {
        const val SMS_URI = "sms"
        const val CALLS_URI = "calls"
    }
}

class ContentResolverContentQuery(private val context: android.content.Context) : ContentQuery {
    override fun query(uri: String, projection: Array<String>): List<Map<String, Any?>> {
        val realUri = when (uri) {
            SmsCallReader.SMS_URI -> Telephony.Sms.CONTENT_URI
            SmsCallReader.CALLS_URI -> CallLog.Calls.CONTENT_URI
            else -> android.net.Uri.parse(uri)
        }
        return runCatching {
            context.contentResolver.query(realUri, projection, null, null, null)?.use { cursor ->
                val rows = mutableListOf<Map<String, Any?>>()
                val index = cursor.columnNames.mapIndexed { i, n -> n to i }.toMap()
                while (cursor.moveToNext()) {
                    val row = mutableMapOf<String, Any?>()
                    for ((name, i) in index) {
                        row[name] = cursor.getString(i)
                    }
                    rows.add(row)
                }
                rows
            } ?: emptyList()
        }.getOrElse { emptyList() }
    }
}
