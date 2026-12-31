package com.simurg.asistani.modules.device

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.BatteryManager
import android.os.StatFs

class DeviceStatusReader(private val context: Context) {
    fun read(): DeviceStatus {
        val batteryPct = readBattery()
        val storageFreeMb = readStorageFree()
        val network = readNetwork()
        val thermalC = readThermal()
        return DeviceStatus(batteryPct, storageFreeMb, network, thermalC)
    }

    private fun readBattery(): Int = runCatching {
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    }.getOrElse { -1 }

    private fun readStorageFree(): Long = runCatching {
        val stat = StatFs(android.os.Environment.getDataDirectory().absolutePath)
        (stat.availableBlocksLong * stat.blockSizeLong) / (1024 * 1024)
    }.getOrElse { -1L }

    private fun readNetwork(): String = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network: Network? = cm?.activeNetwork
        val caps: NetworkCapabilities? = network?.let { cm?.getNetworkCapabilities(it) }
        when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "wifi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "cellular"
            else -> "bilinmiyor"
        }
    }.getOrElse { "bilinmiyor" }

    // Thermal headroom requires a privileged system API; v1 leaves it unknown.
    private fun readThermal(): Float? = runCatching { null }.getOrNull()
}
