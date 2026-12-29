package com.ipv.pos.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.db.DatabaseBackupManager
import com.ipv.pos.data.db.DatabaseSeeder
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.sync.SyncEngine
import com.ipv.pos.data.sync.SyncWorker
import com.ipv.pos.ui.components.GestureHints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Ajustes del negocio + configuración del servidor de sincronización y gestión de base de datos. */
class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val graph = (app as IpvApplication).graph
    private val engine: SyncEngine get() = graph.syncEngine

    var serverUrl by mutableStateOf("")
        private set
    var apiKey by mutableStateOf("")
        private set
    var pendingCount by mutableStateOf(0)
        private set
    var lastSyncAt by mutableStateOf<Long?>(null)
        private set
    var lastError by mutableStateOf<String?>(null)
        private set
    var syncMessage by mutableStateOf<String?>(null)
        private set
    var syncing by mutableStateOf(false)
        private set
    var gesturesHints by mutableStateOf(true)
        private set
    var hasBackup by mutableStateOf(false)
        private set

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            serverUrl = engine.serverUrl()
            apiKey = engine.apiKey()
            pendingCount = engine.pendingCount()
            lastSyncAt = engine.lastSyncAt()
            lastError = engine.lastError()?.ifEmpty { null }
            gesturesHints = GestureHints.isEnabled(graph.settings)
            hasBackup = DatabaseBackupManager.hasHiddenBackup(getApplication())
        }
    }

    fun onGesturesHintsChanged(enabled: Boolean) {
        gesturesHints = enabled
        viewModelScope.launch { GestureHints.setEnabled(graph.settings, enabled) }
    }

    fun saveServer(url: String, key: String) {
        viewModelScope.launch {
            engine.setServerUrl(url)
            engine.setApiKey(key)
            serverUrl = url.trim(); apiKey = key.trim()
            syncMessage = "Configuración guardada"
        }
    }

    fun syncNow() {
        if (syncing) return
        syncing = true; syncMessage = null
        viewModelScope.launch {
            val report = withContext(Dispatchers.Default) { engine.syncNow() }
            syncing = false
            pendingCount = report.pendingOutbox
            lastSyncAt = engine.lastSyncAt()
            lastError = engine.lastError()?.ifEmpty { null }
            syncMessage = if (report.ok)
                "Sync OK: ${report.pushed} subidos, ${report.applied} aplicados"
            else "Error: ${report.error ?: "desconocido"}"
        }
    }

    fun scheduleBackgroundSync() {
        SyncWorker.schedule(getApplication())
        syncMessage = "Sync programado cada 15 min con red"
    }

    fun wipeDatabase(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            DatabaseBackupManager.createHiddenBackup(getApplication())
            try {
                graph.db.close()
                getApplication<Application>().deleteDatabase(IpvDatabase.NAME)
                graph.sessionUser.value = null
                withContext(Dispatchers.Main) {
                    syncMessage = "Base de datos borrada (respaldo oculto creado)"
                    refresh()
                    onDone()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    syncMessage = "Error al borrar BD: ${e.message}"
                }
            }
        }
    }

    fun loadTestDatabase(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            DatabaseBackupManager.createHiddenBackup(getApplication())
            try {
                graph.db.close()
                getApplication<Application>().deleteDatabase(IpvDatabase.NAME)
                // Re-open DB and seed demo
                val adminUser = graph.auth.bootstrapAdmin("Administrador", "1234").getOrNull()
                val adminId = adminUser?.id ?: "admin-sys"
                DatabaseSeeder.seedIfNeeded(graph, adminId)
                withContext(Dispatchers.Main) {
                    syncMessage = "Base de datos de prueba cargada (200 productos)"
                    refresh()
                    onDone()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    syncMessage = "Error al cargar BD de prueba: ${e.message}"
                }
            }
        }
    }

    fun restoreDatabase(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                graph.db.close()
                val success = DatabaseBackupManager.restoreHiddenBackup(getApplication())
                withContext(Dispatchers.Main) {
                    syncMessage = if (success) "Base de datos anterior restaurada con éxito" else "No se encontró respaldo previo"
                    refresh()
                    onDone()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    syncMessage = "Error al restaurar BD: ${e.message}"
                }
            }
        }
    }
}
