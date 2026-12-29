package com.ipv.pos.data.sync

import android.content.Context
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.OutboxEntity
import com.ipv.pos.data.db.SchemaMetaEntity
import com.ipv.pos.data.repo.SettingsRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import java.io.IOException

/**
 * Motor de sincronización offline-first (arquitectura §5):
 *
 * 1. PUSH: drena el outbox en lotes de [BATCH_SIZE] → POST /sync/push.
 *    Solo se borran del outbox los items aceptados por el servidor.
 * 2. PULL: GET /sync/pull?since=<cursor> → aplica deltas vía SyncApplier (LWW).
 *    El cursor vive en schema_meta (sobrevive reinicios; HLC del servidor).
 *
 * Reglas:
 * - Nunca lanza excepción al llamador: devuelve SyncReport (la UI muestra estado).
 * - Mutex: un solo sync a la vez (WorkManager + botón manual pueden coincidir).
 * - Reanudable: si el push falla a mitad, los items no aceptados quedan en outbox.
 */
class SyncEngine(
    private val context: Context,
    private val db: IpvDatabase,
    private val settings: SettingsRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    companion object {
        const val BATCH_SIZE = 200          // spec §5.2: máx ~200 por request
        const val MAX_PULL_PAGES = 20       // seguridad anti-bucle si has_more nunca baja
        const val KEY_SERVER_URL = "sync_server_url"
        const val KEY_API_KEY = "sync_api_key"
        const val KEY_CURSOR = "sync_cursor"
        const val KEY_LAST_SYNC = "sync_last_at"
        const val KEY_LAST_ERROR = "sync_last_error"
        const val BACKUP_KEEP = 5               // copias de seguridad locales a conservar
        const val KEY_WARN_DAYS = "sync_warn_days"  // días sin sync antes de alertar (spec §5.4)
        const val DEFAULT_WARN_DAYS = 7
    }

    data class SyncReport(
        val ok: Boolean,
        val pushed: Int = 0,
        val pulled: Int = 0,
        val applied: Int = 0,
        val skippedStale: Int = 0,
        val skippedUnknown: Int = 0,
        val pendingOutbox: Int = 0,
        val error: String? = null,
    )

    /** Configuración: URL base del backend (sin slash final). Vacío = sync desactivado. */
    suspend fun serverUrl(): String =
        settings.get(KEY_SERVER_URL) { raw -> json.decodeFromString<String>(raw) } ?: ""

    suspend fun apiKey(): String =
        settings.get(KEY_API_KEY) { raw -> json.decodeFromString<String>(raw) } ?: ""

    suspend fun setServerUrl(url: String) = settings.put(KEY_SERVER_URL, url.trim())
    suspend fun setApiKey(key: String) = settings.put(KEY_API_KEY, key.trim())

    suspend fun pendingCount(): Int = db.systemDao().outboxCount()

    suspend fun lastSyncAt(): Long? =
        db.systemDao().meta(KEY_LAST_SYNC)?.toLongOrNull()

    suspend fun lastError(): String? =
        db.systemDao().meta(KEY_LAST_ERROR)

    /** Días desde la última sync exitosa; null si nunca sincronizó. */
    suspend fun daysSinceLastSync(): Long? =
        lastSyncAt()?.let { (System.currentTimeMillis() - it) / 86_400_000L }

    /** Umbral configurable de días sin sync antes de alertar (spec §5.4, default 7). */
    suspend fun warnThresholdDays(): Int =
        settings.get(KEY_WARN_DAYS) { raw -> json.decodeFromString<Int>(raw) }
            ?: DEFAULT_WARN_DAYS

    /**
     * Alerta offline (spec §5.4): true cuando hay datos pendientes de subir Y
     * la última sync exitosa supera el umbral — o nunca hubo sync y el outbox
     * tiene antigüedad suficiente. Nunca bloquea la venta: solo informa.
     */
    suspend fun shouldWarnOffline(): Boolean {
        if (pendingCount() == 0) return false
        val days = daysSinceLastSync()
        val threshold = warnThresholdDays()
        return if (days == null) {
            // Nunca sincronizó: alertar si el outbox lleva > umbral en cola.
            // Aproximación: usa el queued_at más antiguo del outbox.
            val oldest = db.systemDao().pendingOutbox(Int.MAX_VALUE)
                .minOfOrNull { it.queued_at } ?: return false
            (System.currentTimeMillis() - oldest) / 86_400_000L > threshold
        } else days > threshold
    }

    /**
     * Ejecuta un ciclo completo push+pull. Llamar desde WorkManager o UI.
     * Devuelve siempre un SyncReport — nunca lanza.
     */
    suspend fun syncNow(): SyncReport = mutex.withLock {
        val baseUrl = serverUrl()
        if (baseUrl.isBlank()) {
            return SyncReport(ok = false, pendingOutbox = pendingCount(),
                error = "Servidor no configurado")
        }
        val deviceId = settings.deviceId()
        val client = RestSyncClient(baseUrl, deviceId, apiKey().ifBlank { null })

        // 0. Health check opcional: si el servidor no responde, no tiene sentido
        //    intentar push/pull (ahorra tiempo y datos móviles).
        val health = client.health()
        if (health.isFailure) {
            val msg = health.exceptionOrNull()?.message ?: "sin conexión"
            saveError(msg)
            return SyncReport(ok = false, pendingOutbox = pendingCount(), error = msg)
        }

        // 1. PUSH — drena outbox en lotes
        var pushed = 0
        var pushError: String? = null
        try {
            while (true) {
                val batch = db.systemDao().pendingOutbox(BATCH_SIZE)
                if (batch.isEmpty()) break
                val items = batch.map { it.toPushItem() }
                val resp = client.push(SyncPushRequest(deviceId, items))
                    .getOrElse { throw it }
                // Solo se eliminan los aceptados; los rechazados quedan para revisión
                val rejectedIds = resp.rejected.map { it.entity_id }.toSet()
                val acceptedIds = batch.filter { it.entity_id !in rejectedIds }
                    .map { it.id }
                db.systemDao().deleteOutbox(acceptedIds)
                pushed += acceptedIds.size
                if (batch.size < BATCH_SIZE) break
            }
        } catch (e: Exception) {
            pushError = e.message ?: e.javaClass.simpleName
            markBatchFailed()
        }

        // 2. PULL — descarga deltas y aplica
        var pulled = 0; var applied = 0; var stale = 0; var unknown = 0
        var pullError: String? = null
        try {
            var cursor = db.systemDao().meta(KEY_CURSOR) ?: ""
            var pages = 0
            do {
                val resp = client.pull(cursor).getOrElse { throw it }
                if (resp.changes.isNotEmpty()) {
                    val report = SyncApplier(db).applyAll(resp.changes)
                    applied += report.applied; stale += report.skippedStale
                    unknown += report.skippedUnknown
                    pulled += resp.changes.size
                }
                if (resp.cursor.isNotEmpty()) cursor = resp.cursor
                pages++
            } while (resp.has_more && pages < MAX_PULL_PAGES)
            db.systemDao().upsertMeta(SchemaMetaEntity(KEY_CURSOR, cursor))
        } catch (e: Exception) {
            pullError = e.message ?: e.javaClass.simpleName
        }

        val error = pushError ?: pullError
        if (error == null) {
            db.systemDao().upsertMeta(SchemaMetaEntity(KEY_LAST_SYNC, System.currentTimeMillis().toString()))
            db.systemDao().upsertMeta(SchemaMetaEntity(KEY_LAST_ERROR, ""))
        } else {
            saveError(error)
        }

        return SyncReport(
            ok = error == null,
            pushed = pushed, pulled = pulled, applied = applied,
            skippedStale = stale, skippedUnknown = unknown,
            pendingOutbox = pendingCount(), error = error,
        )
    }

    /**
     * Salva de seguridad de los datos propios ANTES de aplicar cambios remotos.
     * Copia el archivo .db cifrado (SQLCipher) a filesDir/sync_backups/ — la copia
     * mantiene el mismo cifrado y se restaura con la misma llave de Keystore.
     * Se conservan las últimas [BACKUP_KEEP] copias; las demás se borran.
     * Nunca lanza: si el backup falla, el sync continúa (la salva es best-effort
     * pero el LWW del applier sigue protegiendo contra pérdida lógica).
     */
    private fun backupLocalDb() {
        runCatching {
            val src = context.getDatabasePath(IpvDatabase.NAME)
            if (!src.exists()) return
            // WAL checkpoint para que el archivo principal contenga todo
            runCatching {
                db.openHelper.writableDatabase
                    .query("PRAGMA wal_checkpoint(TRUNCATE)").close()
            }
            val dir = File(context.filesDir, "sync_backups").apply { mkdirs() }
            val dest = File(dir, "ipv_backup_${System.currentTimeMillis()}.db")
            src.copyTo(dest, overwrite = true)
            dir.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.drop(BACKUP_KEEP)
                ?.forEach { it.delete() }
        }
    }

    private suspend fun saveError(msg: String) {
        db.systemDao().upsertMeta(SchemaMetaEntity(KEY_LAST_ERROR, msg.take(500)))
    }

    /** Marca el primer lote pendiente como fallido (backoff lo gestiona WorkManager). */
    private suspend fun markBatchFailed() {
        val batch = db.systemDao().pendingOutbox(BATCH_SIZE)
        batch.firstOrNull()?.let {
            db.systemDao().markOutboxFailed(it.id, "sync_error")
        }
    }

    private fun OutboxEntity.toPushItem(): SyncPushItem {
        // payload_json ya es JSON válido → JsonElement directo
        val element = runCatching { json.parseToJsonElement(payload_json) }
            .getOrElse { JsonPrimitive(payload_json) }
        return SyncPushItem(
            entity = entity, entity_id = entity_id, operation = operation,
            payload = element, queued_at = queued_at,
        )
    }
}
