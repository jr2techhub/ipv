package com.ipv.pos

import android.app.Application
import com.ipv.pos.data.sync.SyncWorker
import com.ipv.pos.di.AppGraph

class IpvApplication : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(this)
        // Sync periódico cada 15 min con red (arquitectura §5.1). Solo actúa si
        // hay server_url configurado; si no, syncNow() devuelve error controlado.
        SyncWorker.schedule(this)
    }
}
