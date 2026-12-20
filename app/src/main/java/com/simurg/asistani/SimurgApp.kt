package com.simurg.asistani

import android.app.Application
import android.content.Context
import com.simurg.asistani.core.AppGraph
import com.simurg.asistani.core.DebugModuleSigner

class SimurgApp : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        val signer = DebugModuleSigner()
        graph = AppGraph(this, signer, signer.publicKeyEncoded)
    }

    companion object {
        fun graph(context: Context): AppGraph =
            (context.applicationContext as SimurgApp).graph
    }
}
