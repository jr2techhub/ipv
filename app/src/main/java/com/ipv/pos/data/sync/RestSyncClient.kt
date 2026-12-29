package com.ipv.pos.data.sync

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Cliente REST del backend de consolidación (arquitectura §5.2).
 * OkHttp + kotlinx.serialization — sin Retrofit para mantener el APK liviano.
 *
 * Endpoints esperados del servidor:
 *   GET  /sync/health                 → SyncHealthResponse
 *   POST /sync/push                   → SyncPushRequest → SyncPushResponse
 *   GET  /sync/pull?since=<cursor>    → SyncPullResponse
 *
 * Autenticación: header X-Device-Id siempre; Authorization Bearer si hay api_key
 * configurada en settings (sync_api_key). Todo el tráfico es HTTPS en producción.
 */
class RestSyncClient(
    private val baseUrl: String,
    private val deviceId: String,
    private val apiKey: String? = null,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    // Timeouts generosos: el enlace móvil cubano puede ser lento; el sync es
    // oportunista y no bloquea la venta (WorkManager en background).
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun url(path: String): String = baseUrl.trimEnd('/') + path

    private fun Request.Builder.auth(): Request.Builder = apply {
        header("X-Device-Id", deviceId)
        header("Accept", "application/json")
        apiKey?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
    }

    /** GET /sync/health — verifica conectividad y protocolo antes de sincronizar. */
    suspend fun health(): Result<SyncHealthResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url("/sync/health")).auth().get().build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                SyncHealthResponse.fromJson(json.parseToJsonElement(resp.body!!.string()))
            }
        }
    }

    /** POST /sync/push — sube un lote del outbox. Lanza en error HTTP/red. */
    suspend fun push(request: SyncPushRequest): Result<SyncPushResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val body = request.toJson().toString()
                .toRequestBody("application/json".toMediaType())
            val req = Request.Builder().url(url("/sync/push")).auth()
                .post(body).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}: ${resp.body?.string()?.take(200)}")
                SyncPushResponse.fromJson(json.parseToJsonElement(resp.body!!.string()))
            }
        }
    }

    /** GET /sync/pull?since=<cursor> — descarga deltas del servidor. */
    suspend fun pull(since: String): Result<SyncPullResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(url("/sync/pull?since=${java.net.URLEncoder.encode(since, "UTF-8")}"))
                .auth().get().build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                SyncPullResponse.fromJson(json.parseToJsonElement(resp.body!!.string()))
            }
        }
    }
}
