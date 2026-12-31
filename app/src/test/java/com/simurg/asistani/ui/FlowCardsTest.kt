package com.simurg.asistani.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FlowCardsTest {
    private val root = File("src/main/assets")

    @Test
    fun indexHtmlHasFlowCards() {
        val html = File(root, "index.html").readText()
        assertTrue(html.contains("id=\"cargo-card\""))
        assertTrue(html.contains("id=\"notes-card\""))
        assertTrue(html.contains("id=\"snippets-card\""))
        assertTrue(html.contains("id=\"command-card\""))
    }

    @Test
    fun appJsHasRenderFunctionsAndFlavorName() {
        val js = File(root, "app.js").readText()
        assertTrue(js.contains("renderCargo"))
        assertTrue(js.contains("renderNotes"))
        assertTrue(js.contains("renderSnippets"))
        assertTrue(js.contains("runCommand"))
        assertTrue(js.contains("SIMURG_APP_NAME"))
    }

    @Test
    fun allowlistHasFlowBridgeMethods() {
        assertTrue(WebViewAllowlist.isAllowed("copyCommandForTermux"))
        assertTrue(WebViewAllowlist.isAllowed("openTermuxWithCommand"))
        assertTrue(WebViewAllowlist.isAllowed("addNote"))
        assertTrue(WebViewAllowlist.isAllowed("addSnippet"))
    }
}
