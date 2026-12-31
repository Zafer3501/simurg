package com.simurg.asistani

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CoreWiringTest {
    private fun source(path: String): String {
        var dir = File(System.getProperty("user.dir"))
        repeat(8) {
            if (File(dir, "app/src/main").isDirectory) return File(dir, path).readText()
            dir = dir.parentFile ?: return error("project root not found")
        }
        error("project root not found")
    }

    @Test
    fun mainActivityStartsLocalApiService() {
        val main = source("app/src/main/java/com/simurg/asistani/MainActivity.kt")
        assertTrue(main.contains("LocalApiService.start(this)"))
    }

    @Test
    fun localApiServiceStartsForegroundBeforeBindAndHandlesBindFailure() {
        val service = source("app/src/main/java/com/simurg/asistani/core/LocalApiService.kt")
        val foreground = service.indexOf("startForeground(")
        val bind = service.indexOf("server?.start()")
        assertTrue(foreground >= 0 && bind > foreground)
        assertTrue(service.substring(foreground).contains("try {"))
        assertTrue(service.substring(foreground).contains("catch"))
    }

    @Test
    fun permissionPanelIsInteractiveAndUsesDeepLinks() {
        val html = source("app/src/main/assets/index.html")
        val js = source("app/src/main/assets/app.js")
        val bridge = source("app/src/main/java/com/simurg/asistani/ui/WebViewBridge.kt")
        assertTrue(html.contains("id=\"permissions\""))
        assertTrue(js.contains("openPermissionSettings"))
        assertTrue(js.contains("addEventListener"))
        assertTrue(bridge.contains("ACTION_NOTIFICATION_LISTENER_SETTINGS"))
    }

    @Test
    fun alarmSetterIsWiredToAlarmManagerAndReceiver() {
        val setter = source("app/src/main/java/com/simurg/asistani/alarms/AndroidAlarmSetter.kt")
        val manifest = source("app/src/main/AndroidManifest.xml")
        assertTrue(setter.contains("setExactAndAllowWhileIdle"))
        assertTrue(manifest.contains("AlarmReceiver"))
    }
}
