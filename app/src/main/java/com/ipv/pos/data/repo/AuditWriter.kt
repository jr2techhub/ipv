package com.ipv.pos.data.repo

import com.ipv.pos.data.db.AuditLogEntity
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.domain.Uuidv7

/**
 * Audit log append-only (spec §8): anulaciones, reembolsos, cambios de precio y
 * ajustes manuales de stock DEBEN pasar por aquí con usuario + antes/después.
 */
class AuditWriter(private val db: IpvDatabase) {

    object Action {
        const val USER_MANAGE = "USER_MANAGE"
        const val LOGIN_FAIL = "LOGIN_FAIL"
        const val LOGIN_OK = "LOGIN_OK"
        const val SALE_VOID = "SALE_VOID"
        const val REFUND = "REFUND"
        const val PRICE_CHANGE = "PRICE_CHANGE"
        const val STOCK_ADJUST = "STOCK_ADJUST"
        const val SALE = "SALE"
        const val CASH_CLOSE = "CASH_CLOSE"
        const val LICENSE_CHANGE = "LICENSE_CHANGE"
        const val BACKUP = "BACKUP"
    }

    suspend fun log(
        userId: String?,
        action: String,
        entity: String? = null,
        entityId: String? = null,
        before: Any? = null,
        after: Any? = null,
        at: Long = System.currentTimeMillis(),
    ) {
        db.systemDao().insertAudit(
            AuditLogEntity(
                id = Uuidv7.new(at),
                user_id = userId,
                action = action,
                entity = entity,
                entity_id = entityId,
                before_json = before?.let { JsonCodec.encode(it) },
                after_json = after?.let { JsonCodec.encode(it) },
                at = at,
            )
        )
    }

    companion object {
        /** Construye un mapa serializable a JSON para before/after. */
        fun obj(vararg fields: Pair<String, Any?>): Any = fields.toMap()
    }
}
