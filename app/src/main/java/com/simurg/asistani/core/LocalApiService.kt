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
import com.simurg.asistani.SimurgApp
import com.simurg.asistani.modules.notifications.NotificationStore
import com.simurg.asistani.workers.SimurgSyncRunner
import fi.iki.elonen.NanoHTTPD
import fi.iki.elonen.NanoHTTPD.Response.Status

class LocalApiService : Service() {
    private var server: NanoHTTPD? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val graph = SimurgApp.graph(applicationContext)
        val router = LocalApiRouter(graph.registry, graph.gate) { module ->
            readModuleDataJson(graph, module)
        }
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

    private fun readModuleDataJson(graph: AppGraph, module: String): String = runCatching {
        fun esc(value: String): String = LocalApiRouter.jsonEscape(value)
        when (module) {
            "notifications" -> NotificationStore.recent().joinToString(",", "[", "]") { r ->
                "{\"packageName\":\"${esc(r.packageName)}\",\"title\":\"${esc(r.title)}\",\"text\":\"${esc(r.text)}\",\"postedAt\":${r.postedAt},\"category\":\"${esc(r.category)}\"}"
            }
            "daily" -> graph.dailyTaskStore.all().joinToString(",", "[", "]") { t ->
                "{\"id\":${t.id},\"title\":\"${esc(t.title)}\",\"dueAtMillis\":${t.dueAtMillis},\"done\":${t.done}}"
            }
            "notes" -> graph.noteStore.all().joinToString(",", "[", "]") { n ->
                "{\"id\":${n.id},\"title\":\"${esc(n.title)}\",\"body\":\"${esc(n.body)}\",\"updatedAt\":${n.updatedAt}}"
            }
            "snippets" -> graph.snippetStore.all().joinToString(",", "[", "]") { s ->
                "{\"id\":${s.id},\"name\":\"${esc(s.name)}\",\"code\":\"${esc(s.code)}\",\"language\":\"${esc(s.language)}\"}"
            }
            "cargo" -> graph.cargoRuleStore.rules().joinToString(",", "[", "]") { r ->
                val kw = r.keywords.joinToString(",", "[", "]") { "\"${esc(it)}\"" }
                "{\"id\":\"${esc(r.id)}\",\"keywords\":$kw,\"stage\":\"${r.stage.name}\"}"
            }
            "device" -> {
                val d = graph.deviceStatusReader.read()
                val thermal = d.thermalC?.toString() ?: "null"
                "[{\"batteryPct\":${d.batteryPct},\"storageFreeMb\":${d.storageFreeMb},\"network\":\"${esc(d.network)}\",\"thermalC\":$thermal}]"
            }
            "ai_updates" -> SimurgSyncRunner.DEFAULT_REPOS.mapNotNull { repo ->
                graph.aiUpdateStore.latest(repo)?.let { version ->
                    "{\"repo\":\"${esc(repo)}\",\"version\":\"${esc(version)}\"}"
                }
            }.joinToString(",", "[", "]")
            else -> "[]"
        }
    }.getOrElse { "[]" }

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
