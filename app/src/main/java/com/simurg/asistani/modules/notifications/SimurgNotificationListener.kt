package com.simurg.asistani.modules.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class SimurgNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        val extras = sbn.notification.extras
        val title = extras.getString("android.title").orEmpty()
        val text = extras.getCharSequence("android.text")?.toString()
            ?: extras.getCharSequence("android.bigText")?.toString()
            ?: ""
        val postedAt = sbn.postTime
        val category = NotificationCategorizer.categorize(packageName, text)
        NotificationStore.add(
            NotificationRecord(packageName, title, text, postedAt, category)
        )
    }
}
