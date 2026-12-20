package com.simurg.asistani.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.simurg.asistani.MainActivity
import fi.iki.elonen.NanoHTTPD
import fi.iki.elonen.NanoHTTPD.Response.Status

class LocalApiService : Service() {
    private var server: NanoHTTPD? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val registry = ModuleRegistry()
        val gate = PermissionGate { permission -> PermissionChecker.isGranted(this, permission) }
        val router = LocalApiRouter(registry, gate)
        server = object : NanoHTTPD(LocalApiRouter.BIND_ADDRESS, LocalApiRouter.PORT) {
            override fun serve(session: IHTTPSession): Response {
                val response = router.handle(session.method.name, session.uri)
                val status = when (response.status) {
                    200 -> Status.OK
                    403 -> Status.FORBIDDEN
                    404 -> Status.NOT_FOUND
                    else -> Status.INTERNAL_ERROR
                }
                return newFixedLengthResponse(status, "application/json", response.body)
            }
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        try {
            server?.start()
        } catch (e: Exception) {
            Log.e(TAG, "8765 bağlanamadı (başka uygulama portu kullanıyor olabilir)", e)
            stopSelf()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Simurg servis", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Simurg")
                .setContentText("Yerel servis çalışıyor")
                .setContentIntent(pendingIntent)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Simurg")
                .setContentText("Yerel servis çalışıyor")
                .setContentIntent(pendingIntent)
                .build()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        server?.stop()
        server = null
        super.onDestroy()
    }

    companion object {
        private const val TAG = "LocalApiService"
        private const val CHANNEL_ID = "simurg-service"
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, LocalApiService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
