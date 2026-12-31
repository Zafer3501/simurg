package com.simurg.asistani.workers

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.simurg.asistani.SimurgApp
import com.simurg.asistani.core.SimurgPermission
import com.simurg.asistani.modules.aiupdate.TokenKeys
import com.simurg.asistani.modules.quake.Earthquake

class SimurgSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val graph = SimurgApp.graph(applicationContext)
        val runner = SimurgSyncRunner.fromChecker(
            fetchQuakes = { graph.earthquakeFeed.read() },
            wasQuakeSent = graph.quakeSentStore::wasSentWithin,
            markQuakeSent = graph.quakeSentStore::markSent,
            checker = graph.aiReleaseChecker,
            getSavedVersion = graph.aiUpdateStore::latest,
            saveVersion = graph.aiUpdateStore::save,
            getGithubToken = { graph.tokenStore.get(TokenKeys.GITHUB_TOKEN) }
        )
        return try {
            val summary = runner.runOnce()
            if (summary.newQuakes.isNotEmpty() && graph.gate.isGranted(SimurgPermission.POST_NOTIFICATIONS)) {
                notifyQuakes(summary.newQuakes)
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Arka plan senkronizasyonu başarısız", e)
            Result.retry()
        }
    }

    private fun notifyQuakes(quakes: List<Earthquake>) {
        val manager = applicationContext.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Deprem uyarıları", NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
        quakes.forEachIndexed { index, q ->
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(applicationContext, CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(applicationContext)
            }
            val notification = builder
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Deprem: M${q.magnitude}")
                .setContentText(q.place)
                .setAutoCancel(true)
                .build()
            manager.notify(BASE_NOTIFICATION_ID + index, notification)
        }
    }

    companion object {
        private const val TAG = "SimurgSyncWorker"
        private const val CHANNEL_ID = "simurg-quakes"
        private const val BASE_NOTIFICATION_ID = 2000
    }
}
