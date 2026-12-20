package com.simurg.asistani.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.simurg.asistani.data.DailyTask

class AndroidAlarmSetter(private val context: Context) : ExactAlarmSetter {
    override fun set(task: DailyTask) {
        val intent = Intent(context, AlarmReceiver::class.java)
            .putExtra(AlarmReceiver.EXTRA_TITLE, task.title)
            .putExtra(AlarmReceiver.EXTRA_TASK_ID, task.id)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, task.id.toInt(), intent, flags
        )
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, task.dueAtMillis, pendingIntent
        )
    }
}
