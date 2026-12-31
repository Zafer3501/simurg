package com.simurg.asistani

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebResourceRequest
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
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString().orEmpty()
                return !url.startsWith(ALLOWED_ASSET_PREFIX)
            }

            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return !url.orEmpty().startsWith(ALLOWED_ASSET_PREFIX)
            }
        }
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.domStorageEnabled = true
        val graph = SimurgApp.graph(applicationContext)
        val bridge = WebViewBridge(
            graph.gate, graph.registry, this,
            graph.dailyTaskStore, graph.dailyTaskActions,
            graph.noteStore, graph.snippetStore,
            graph.tokenStore
        )
        webView.addJavascriptInterface(bridge, "Simurg")
        webView.loadUrl("${ALLOWED_ASSET_PREFIX}index.html")
        setContentView(webView)
        LocalApiService.start(this)
    }

    companion object {
        private const val ALLOWED_ASSET_PREFIX = "file:///android_asset/"
    }
}
