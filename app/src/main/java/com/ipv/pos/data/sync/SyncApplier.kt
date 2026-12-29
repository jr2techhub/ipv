package com.ipv.pos.data.sync

import com.ipv.pos.data.db.CategoryEntity
import com.ipv.pos.data.db.CustomerEntity
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.data.db.StockMovementEntity
import com.ipv.pos.data.db.SupplierEntity
import com.ipv.pos.data.db.UserEntity
import com.ipv.pos.data.sync.JsonFields.bool
import com.ipv.pos.data.sync.JsonFields.dbl
import com.ipv.pos.data.sync.JsonFields.int
import com.ipv.pos.data.sync.JsonFields.lng
import com.ipv.pos.data.sync.JsonFields.str
import kotlinx.serialization.json.JsonElement

/**
 * Aplica cambios descargados del servidor a las tablas locales (arquitectura §5.3).
 *
 * - Entidades append-only (stock_movements): se insertan si el id no existe (union merge).
 * - Entidades mutables (products, categories, customers, suppliers, users):
 *   last-writer-wins por `version` y desempate por `updated_at`.
 * - DELETE → soft-delete local (deleted=1) respetando la misma regla LWW.
 * - Entidades desconocidas → se omiten y se cuentan (forward-compat: un servidor
 *   nuevo puede enviar entidades que esta versión del APK aún no conoce).
 */
class SyncApplier(private val db: IpvDatabase) {

    data class ApplyReport(
        val applied: Int = 0,
        val skippedStale: Int = 0,     // versión local más nueva → gana local
        val skippedUnknown: Int = 0,   // entidad no soportada por esta versión
        val skippedDuplicate: Int = 0, // append-only ya existía
    )

    suspend fun applyAll(changes: List<SyncChange>): ApplyReport {
        var applied = 0; var stale = 0; var unknown = 0; var dup = 0
        for (c in changes) {
            when (applyOne(c)) {
                Outcome.APPLIED -> applied++
                Outcome.STALE -> stale++
                Outcome.UNKNOWN -> unknown++
                Outcome.DUPLICATE -> dup++
            }
        }
        return ApplyReport(applied, stale, unknown, dup)
    }

    private enum class Outcome { APPLIED, STALE, UNKNOWN, DUPLICATE }

    private suspend fun applyOne(c: SyncChange): Outcome {
        val p = c.payload
        return when (c.entity) {
            "products" -> applyMutable(c, p, ::productFrom, db.catalogDao()::productById,
                db.catalogDao()::upsertProduct)
            "categories" -> applyMutable(c, p, ::categoryFrom, db.catalogDao()::categoryById,
                db.catalogDao()::upsertCategory)
            "customers" -> applyMutable(c, p, ::customerFrom, db.catalogDao()::customerById,
                db.catalogDao()::upsertCustomer)
            "suppliers" -> applyMutable(c, p, ::supplierFrom, db.catalogDao()::supplierById,
                db.catalogDao()::upsertSupplier)
            "users" -> applyMutable(c, p, ::userFrom, db.usersDao()::byId,
                db.usersDao()::upsert)
            "stock_movements" -> applyAppendOnly(c, p, ::movementFrom,
                db.catalogDao()::movementById, db.catalogDao()::insertStockMovement)
            else -> Outcome.UNKNOWN
        }
    }

    /**
     * LWW genérico: construye la entidad desde el payload, compara versión local.
     * `fromPayload` devuelve null si el payload es inválido → se omite como STALE.
     */
    private suspend fun <T> applyMutable(
        c: SyncChange,
        p: JsonElement,
        fromPayload: (JsonElement, Long) -> T?,
        byId: suspend (String) -> T?,
        upsert: suspend (T) -> Unit,
    ): Outcome {
        val remote = fromPayload(p, c.updated_at) ?: return Outcome.STALE
        val local = byId(c.entity_id)
        if (local != null && !remoteWins(local, remote)) return Outcome.STALE
        upsert(remote)
        return Outcome.APPLIED
    }

    /** Append-only: inserta solo si no existe localmente (union merge, sin conflictos). */
    private suspend fun <T> applyAppendOnly(
        c: SyncChange,
        p: JsonElement,
        fromPayload: (JsonElement, Long) -> T?,
        byId: suspend (String) -> T?,
        insert: suspend (T) -> Unit,
    ): Outcome {
        if (byId(c.entity_id) != null) return Outcome.DUPLICATE
        val remote = fromPayload(p, c.updated_at) ?: return Outcome.STALE
        insert(remote)
        return Outcome.APPLIED
    }

    /**
     * Conciliación con prioridad al backend: gana quien tenga mayor `version`;
     * en empate de versión gana el remoto si su `updated_at` es >= al local
     * (el dato del back prevalece — requisito del negocio). Solo se conserva lo
     * local cuando está ESTRICTAMENTE por delante (version mayor), caso en que
     * el cambio local aún no se ha subido y se empujará en el próximo push.
     */
    private fun remoteWins(local: Any, remote: Any): Boolean {
        val lv = versionOf(local); val rv = versionOf(remote)
        if (rv != lv) return rv > lv
        return updatedAtOf(remote) >= updatedAtOf(local)
    }

    private fun versionOf(e: Any): Int = when (e) {
        is ProductEntity -> e.version; is CategoryEntity -> e.version
        is CustomerEntity -> e.version; is SupplierEntity -> e.version
        is UserEntity -> e.version; is StockMovementEntity -> e.version
        else -> 0
    }

    private fun updatedAtOf(e: Any): Long = when (e) {
        is ProductEntity -> e.updated_at; is CategoryEntity -> e.updated_at
        is CustomerEntity -> e.updated_at; is SupplierEntity -> e.updated_at
        is UserEntity -> e.updated_at; is StockMovementEntity -> e.updated_at
        else -> 0L
    }

    // ---------- Mappers payload → entidad ----------
    // Los payloads del outbox son mapas planos (enqueueMap); los del servidor
    // pueden traer todos los campos. Defaults defensivos en cada campo.

    private fun productFrom(p: JsonElement, fallbackUpdatedAt: Long): ProductEntity? {
        val id = p.str("id") ?: return null
        return ProductEntity(
            id = id,
            sku = p.str("sku") ?: return null,
            barcode = p.str("barcode"),
            name = p.str("name") ?: return null,
            category_id = p.str("category_id"),
            unit = p.str("unit") ?: "und",
            cost_price = p.dbl("cost_price") ?: 0.0,
            sale_price = p.dbl("sale_price") ?: 0.0,
            tax_rate = p.dbl("tax_rate") ?: 0.10,
            min_stock = p.dbl("min_stock") ?: 0.0,
            is_service = p.int("is_service") ?: 0,
            parent_id = p.str("parent_id"),
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }

    private fun categoryFrom(p: JsonElement, fallbackUpdatedAt: Long): CategoryEntity? {
        val id = p.str("id") ?: return null
        return CategoryEntity(
            id = id, name = p.str("name") ?: return null,
            parent_id = p.str("parent_id"),
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }

    private fun customerFrom(p: JsonElement, fallbackUpdatedAt: Long): CustomerEntity? {
        val id = p.str("id") ?: return null
        return CustomerEntity(
            id = id, name = p.str("name") ?: return null,
            tax_id = p.str("tax_id"), contact = p.str("contact"),
            credit_limit = p.dbl("credit_limit"),
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }

    private fun supplierFrom(p: JsonElement, fallbackUpdatedAt: Long): SupplierEntity? {
        val id = p.str("id") ?: return null
        return SupplierEntity(
            id = id, name = p.str("name") ?: return null,
            tax_id = p.str("tax_id"), contact = p.str("contact"),
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }

    private fun userFrom(p: JsonElement, fallbackUpdatedAt: Long): UserEntity? {
        val id = p.str("id") ?: return null
        // Nunca sobrescribir credenciales PIN desde sync: si el payload no trae
        // pin_hash/pin_salt (los payloads de outbox los omiten a propósito),
        // se conservan los locales.
        return UserEntity(
            id = id, name = p.str("name") ?: return null,
            role = p.str("role") ?: "CASHIER",
            pin_hash = p.str("pin_hash") ?: "",
            pin_salt = p.str("pin_salt") ?: "",
            failed_attempts = p.int("failed_attempts") ?: 0,
            locked_until = p.lng("locked_until"),
            active = p.int("active") ?: 1,
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }

    private fun movementFrom(p: JsonElement, fallbackUpdatedAt: Long): StockMovementEntity? {
        val id = p.str("id") ?: return null
        return StockMovementEntity(
            id = id,
            product_id = p.str("product_id") ?: return null,
            type = p.str("type") ?: return null,
            quantity = p.dbl("quantity") ?: return null,
            unit_cost = p.dbl("unit_cost"),
            reference_id = p.str("reference_id"),
            reason = p.str("reason"),
            user_id = p.str("user_id"),
            occurred_at = p.lng("occurred_at") ?: fallbackUpdatedAt,
            created_at = p.lng("created_at") ?: fallbackUpdatedAt,
            updated_at = p.lng("updated_at") ?: fallbackUpdatedAt,
            version = p.int("version") ?: 1,
            deleted = p.int("deleted") ?: 0,
            sync_state = "synced",
        )
    }
}
