package com.simurg.asistani.modules.notifications

object NotificationStore {
    private const val MAX = 100
    private val records = ArrayDeque<NotificationRecord>()

    @Synchronized
    fun add(record: NotificationRecord) {
        records.addLast(record)
        while (records.size > MAX) records.removeFirst()
    }

    @Synchronized
    fun recent(): List<NotificationRecord> = records.toList().reversed()

    @Synchronized
    fun clear() {
        records.clear()
    }
}
