package com.ipv.pos.data.sync

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * DTOs del protocolo de sincronización (arquitectura §5.2).
 *
 * IMPORTANTE: NO usamos @Serializable — el proyecto no aplica el plugin de
 * kotlinx-serialization (decisión de APK liviano). Los DTOs son data classes
 * planas con encode/decode manual vía JsonObject (kotlinx-serialization-json
 * sí está en deps y funciona sin plugin).
 *
 * Push: el dispositivo sube lotes del outbox → el servidor hace upsert idempotente
 * por (entity, entity_id) + version. Sin TTL: un dispositivo offline 6 meses
 * sincroniza completo al reconectar.
 *
 * Pull: el servidor devuelve cambios desde el cursor del dispositivo (HLC del
 * servidor, no wall-clock — inmune a cambios de hora del dispositivo).
 */

// ---------- Push ----------

data class SyncPushRequest(
    val device_id: String,
    val batch: List<SyncPushItem>,
) {
    fun toJson(): JsonObject = buildJsonObject {
        put("device_id", device_id)
        put("batch", JsonArray(batch.map { it.toJson() }))
    }

    companion object {
        fun fromJson(el: JsonElement): SyncPushRequest {
            val o = el.jsonObject
            return SyncPushRequest(
                device_id = o["device_id"]?.jsonPrimitive?.contentOrNull ?: "",
                batch = (o["batch"] as? JsonArray)?.map { SyncPushItem.fromJson(it) }
                    ?: emptyList(),
            )
        }
    }
}

data class SyncPushItem(
    val entity: String,
    val entity_id: String,
    val operation: String,          // INSERT|UPDATE|DELETE
    val payload: JsonElement,       // JSON completo de la entidad
    val queued_at: Long,
) {
    fun toJson(): JsonObject = buildJsonObject {
        put("entity", entity)
        put("entity_id", entity_id)
        put("operation", operation)
        put("payload", payload)
        put("queued_at", queued_at)
    }

    companion object {
        fun fromJson(el: JsonElement): SyncPushItem {
            val o = el.jsonObject
            return SyncPushItem(
                entity = o["entity"]?.jsonPrimitive?.contentOrNull ?: "",
                entity_id = o["entity_id"]?.jsonPrimitive?.contentOrNull ?: "",
                operation = o["operation"]?.jsonPrimitive?.contentOrNull ?: "",
                payload = o["payload"] ?: JsonNull,
                queued_at = o["queued_at"]?.jsonPrimitive?.longOrNull ?: 0L,
            )
        }
    }
}

data class SyncPushResponse(
    val accepted: Int = 0,
    val rejected: List<SyncRejectedItem> = emptyList(),
) {
    companion object {
        fun fromJson(el: JsonElement): SyncPushResponse {
            val o = el.jsonObject
            return SyncPushResponse(
                accepted = o["accepted"]?.jsonPrimitive?.intOrNull ?: 0,
                rejected = (o["rejected"] as? JsonArray)?.map {
                    val r = it.jsonObject
                    SyncRejectedItem(
                        entity = r["entity"]?.jsonPrimitive?.contentOrNull ?: "",
                        entity_id = r["entity_id"]?.jsonPrimitive?.contentOrNull ?: "",
                        reason = r["reason"]?.jsonPrimitive?.contentOrNull ?: "",
                    )
                } ?: emptyList(),
            )
        }
    }
}

data class SyncRejectedItem(
    val entity: String = "",
    val entity_id: String = "",
    val reason: String = "",
)

// ---------- Pull ----------

data class SyncPullResponse(
    val changes: List<SyncChange> = emptyList(),
    val cursor: String = "",
    val has_more: Boolean = false,
) {
    companion object {
        fun fromJson(el: JsonElement): SyncPullResponse {
            val o = el.jsonObject
            return SyncPullResponse(
                changes = (o["changes"] as? JsonArray)?.map { SyncChange.fromJson(it) }
                    ?: emptyList(),
                cursor = o["cursor"]?.jsonPrimitive?.contentOrNull ?: "",
                has_more = o["has_more"]?.jsonPrimitive?.booleanOrNull ?: false,
            )
        }
    }
}

data class SyncChange(
    val entity: String,
    val entity_id: String,
    val operation: String,          // INSERT|UPDATE|DELETE
    val payload: JsonElement,
    val version: Int = 0,
    val updated_at: Long = 0,
) {
    companion object {
        fun fromJson(el: JsonElement): SyncChange {
            val o = el.jsonObject
            return SyncChange(
                entity = o["entity"]?.jsonPrimitive?.contentOrNull ?: "",
                entity_id = o["entity_id"]?.jsonPrimitive?.contentOrNull ?: "",
                operation = o["operation"]?.jsonPrimitive?.contentOrNull ?: "",
                payload = o["payload"] ?: JsonNull,
                version = o["version"]?.jsonPrimitive?.intOrNull ?: 0,
                updated_at = o["updated_at"]?.jsonPrimitive?.longOrNull ?: 0L,
            )
        }
    }
}

// ---------- Health / handshake ----------

data class SyncHealthResponse(
    val ok: Boolean = false,
    val server_time: Long = 0,
    val protocol: Int = 1,
) {
    companion object {
        fun fromJson(el: JsonElement): SyncHealthResponse {
            val o = el.jsonObject
            return SyncHealthResponse(
                ok = o["ok"]?.jsonPrimitive?.booleanOrNull ?: false,
                server_time = o["server_time"]?.jsonPrimitive?.longOrNull ?: 0L,
                protocol = o["protocol"]?.jsonPrimitive?.intOrNull ?: 1,
            )
        }
    }
}

// ---------- Helpers de extracción (payload → entidad Room) ----------

/** Acceso tolerante a campos del payload JSON (los payloads del outbox son mapas planos). */
object JsonFields {
    fun JsonElement.str(key: String): String? =
        (this as? JsonObject)?.get(key)?.let { (it as? JsonPrimitive)?.contentOrNull }

    fun JsonElement.dbl(key: String): Double? = str(key)?.toDoubleOrNull()

    fun JsonElement.lng(key: String): Long? = str(key)?.toLongOrNull()

    fun JsonElement.int(key: String): Int? = str(key)?.toIntOrNull()

    fun JsonElement.bool(key: String): Boolean? = when (str(key)?.lowercase()) {
        "true", "1" -> true
        "false", "0" -> false
        else -> null
    }
}
