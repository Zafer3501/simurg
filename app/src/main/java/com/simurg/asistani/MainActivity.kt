package com.simurg.asistani

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.app.Activity
import com.simurg.asistani.core.ModuleRegistry
import com.simurg.asistani.core.PermissionGate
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
        val bridge = WebViewBridge(
            PermissionGate { false },
            ModuleRegistry()
        )
        webView.addJavascriptInterface(bridge, "Simurg")
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
    }
}
