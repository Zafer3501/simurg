package com.simurg.asistani.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ModuleCardsTest {
    private fun source(path: String): String {
        var dir = File(System.getProperty("user.dir"))
        repeat(8) {
            if (File(dir, "app/src/main").isDirectory) return File(dir, path).readText()
            dir = dir.parentFile ?: return error("project root not found")
        }
        error("project root not found")
    }

    @Test
    fun indexHtmlHasModuleCardsAndDailyTasks() {
        val html = source("app/src/main/assets/index.html")
        assertTrue(html.contains("id=\"module-cards\""))
        assertTrue(html.contains("id=\"daily-tasks\""))
    }

    @Test
    fun appJsWiresModuleCardsAndDailyTasks() {
        val js = source("app/src/main/assets/app.js")
        assertTrue(js.contains("renderModules"))
        assertTrue(js.contains("renderDailyTasks"))
        assertTrue(js.contains("addDailyTask"))
    }

    @Test
    fun bridgeExposesListDailyTasks() {
        val bridge = source("app/src/main/java/com/simurg/asistani/ui/WebViewBridge.kt")
        assertTrue(bridge.contains("listDailyTasks"))
    }
}
