package com.simurg.asistani.modules.device

data class DeviceStatus(
    val batteryPct: Int,
    val storageFreeMb: Long,
    val network: String,
    val thermalC: Float?
)

object DeviceStatusFormatter {
    fun summary(status: DeviceStatus): String {
        val pct = status.batteryPct.coerceIn(0, 100)
        val thermal = status.thermalC?.let { "%.1fC".format(it) } ?: "yok"
        return "%$pct · ${status.storageFreeMb} MB · ${status.network} · $thermal"
    }
}
