package com.simurg.asistani

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.simurg.asistani.core.LocalApiService
import com.simurg.asistani.core.ModuleRegistry
import com.simurg.asistani.core.PermissionChecker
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
        val gate = PermissionGate { permission ->
            PermissionChecker.isGranted(this, permission)
        }
        val bridge = WebViewBridge(gate, ModuleRegistry(), this)
        webView.addJavascriptInterface(bridge, "Simurg")
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
        LocalApiService.start(this)
    }
}
