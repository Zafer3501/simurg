package com.simurg.asistani

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.simurg.asistani.core.LocalApiService
import com.simurg.asistani.ui.WebViewBridge

class MainActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        webView.webViewClient = WebViewClient()
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.domStorageEnabled = true
        val graph = SimurgApp.graph(applicationContext)
        val bridge = WebViewBridge(
            graph.gate, graph.registry, this,
            graph.dailyTaskStore, graph.dailyTaskActions,
            graph.noteStore, graph.snippetStore
        )
        webView.addJavascriptInterface(bridge, "Simurg")
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
        LocalApiService.start(this)
    }
}
