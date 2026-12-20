package com.simurg.asistani.core

import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.POST_NOTIFICATIONS
import android.Manifest.permission.READ_CALENDAR
import android.Manifest.permission.READ_CALL_LOG
import android.Manifest.permission.READ_SMS
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings

object PermissionChecker {
    fun isGranted(context: Context, permission: SimurgPermission): Boolean = when (permission) {
        SimurgPermission.NOTIFICATION_LISTENER -> {
            val listeners = Settings.Secure.getString(
                context.contentResolver, "enabled_notification_listeners"
            ).orEmpty()
            listeners.split(":").any { it.contains(context.packageName) }
        }
        SimurgPermission.READ_SMS -> granted(context, READ_SMS)
        SimurgPermission.READ_CALL_LOG -> granted(context, READ_CALL_LOG)
        SimurgPermission.READ_CALENDAR -> granted(context, READ_CALENDAR)
        SimurgPermission.POST_NOTIFICATIONS ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || granted(context, POST_NOTIFICATIONS)
        SimurgPermission.SCHEDULE_EXACT_ALARM ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
        SimurgPermission.LOCATION -> granted(context, ACCESS_FINE_LOCATION)
    }

    private fun granted(context: Context, permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
}
