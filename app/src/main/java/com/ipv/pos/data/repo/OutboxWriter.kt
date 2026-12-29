package com.ipv.pos.data.repo

import androidx.room.withTransaction
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.OutboxEntity
import com.ipv.pos.domain.Uuidv7

/**
 * Outbox pattern (arquitectura §5.1): cada cambio de negocio encola aquí EN LA MISMA
 * transacción SQLite. El drenaje real hacia el servidor llega en Fase 2; desde ya la
 * cola es real y auditable (la UI podrá mostrar "pendientes de sincronizar: N").
 */
class OutboxWriter(private val db: IpvDatabase) {

    enum class Op { INSERT, UPDATE, DELETE }

    /** payloadJson debe ser JSON válido; usar [jsonOf] para construirlo desde pares. */
    suspend fun enqueue(entity: String, entityId: String, operation: Op, payloadJson: String) {
        db.systemDao().insertOutbox(
            OutboxEntity(
                id = Uuidv7.new(),
                entity = entity,
                entity_id = entityId,
                operation = operation.name,
                payload_json = payloadJson,
                queued_at = System.currentTimeMillis(),
            )
        )
    }

    /** Atajo: encola un payload construido desde pares clave→valor. */
    suspend fun enqueueMap(entity: String, entityId: String, operation: Op, vararg fields: Pair<String, Any?>) =
        enqueue(entity, entityId, operation, jsonOf(*fields))

    /** Transacción Room real: todo lo que ocurra dentro es atómico. */
    suspend fun <R> withTransaction(block: suspend () -> R): R = db.withTransaction(block)

    companion object {
        fun jsonOf(vararg fields: Pair<String, Any?>): String = JsonCodec.encode(fields.toMap())
    }
}
