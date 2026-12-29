package com.ipv.pos.data.repo

import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.data.db.StockMovementEntity
import com.ipv.pos.domain.Uuidv7
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val db: IpvDatabase,
    private val outbox: OutboxWriter,
    private val audit: AuditWriter,
) {
    private val catalog get() = db.catalogDao()

    data class ProductWithStock(
        val product: ProductEntity,
        val stock: Double,
    )

    fun observeProductsWithStock(): Flow<List<ProductWithStock>> {
        return catalog.observeProducts().map { products ->
            products.map { p ->
                ProductWithStock(p, catalog.stockOf(p.id))
            }
        }.flowOn(Dispatchers.IO)
    }

    suspend fun getProduct(id: String): ProductEntity? {
        return catalog.productById(id)
    }

    suspend fun saveProduct(
        userId: String,
        id: String?,
        sku: String,
        barcode: String?,
        name: String,
        categoryId: String?,
        unit: String,
        costPrice: Double,
        salePrice: Double,
        taxRate: Double,
        minStock: Double,
        maxStock: Double,
        isService: Int,
        initialStock: Double? = null,
    ): Result<Unit> = runCatching {
        outbox.withTransaction {
            val now = System.currentTimeMillis()
            val productId = id ?: Uuidv7.new(now)
            val existing = catalog.productById(productId)
            val isNew = existing == null

            val entity = ProductEntity(
                id = productId,
                sku = sku.trim(),
                barcode = barcode?.trim()?.takeIf { it.isNotBlank() },
                name = name.trim(),
                category_id = categoryId,
                unit = unit,
                cost_price = costPrice,
                sale_price = salePrice,
                tax_rate = taxRate,
                min_stock = minStock,
                max_stock = maxStock,
                is_service = isService,
                created_at = existing?.created_at ?: now,
                updated_at = now,
                version = (existing?.version ?: 0) + 1,
                deleted = 0,
                sync_state = "pending"
            )
            catalog.upsertProduct(entity)
            outbox.enqueueMap(
                "products", productId,
                if (isNew) OutboxWriter.Op.INSERT else OutboxWriter.Op.UPDATE,
                "id" to productId, "sku" to entity.sku, "name" to entity.name,
                "sale_price" to (entity.sale_price ?: 0.0), "cost_price" to entity.cost_price
            )

            if (isNew && initialStock != null && initialStock != 0.0) {
                val movId = Uuidv7.new(now)
                val movement = StockMovementEntity(
                    id = movId,
                    product_id = productId,
                    type = "INITIAL_STOCK",
                    quantity = initialStock,
                    unit_cost = costPrice,
                    reference_id = null,
                    reason = "Inventario inicial",
                    user_id = userId,
                    occurred_at = now,
                    created_at = now,
                    updated_at = now,
                    version = 1,
                    deleted = 0,
                    sync_state = "pending"
                )
                catalog.insertStockMovement(movement)
                outbox.enqueueMap(
                    "stock_movements", movId, OutboxWriter.Op.INSERT,
                    "id" to movId, "product_id" to productId, "type" to "INITIAL_STOCK",
                    "quantity" to initialStock, "occurred_at" to now
                )
            }

            audit.log(
                userId,
                AuditWriter.Action.PRICE_CHANGE,
                "products",
                productId,
                before = existing?.let { AuditWriter.obj("name" to it.name, "sku" to (it.sku ?: "")) },
                after = AuditWriter.obj("name" to entity.name, "sku" to (entity.sku ?: ""), "price" to (entity.sale_price ?: 0.0))
            )
        }
    }

    suspend fun deleteProduct(userId: String, productId: String): Result<Unit> = runCatching {
        outbox.withTransaction {
            val existing = catalog.productById(productId) ?: return@withTransaction
            val now = System.currentTimeMillis()
            val updated = existing.copy(
                updated_at = now,
                version = existing.version + 1,
                deleted = 1,
                sync_state = "pending"
            )
            catalog.upsertProduct(updated)
            outbox.enqueueMap("products", productId, OutboxWriter.Op.DELETE, "id" to productId)
            audit.log(userId, AuditWriter.Action.PRICE_CHANGE, "products", productId, before = AuditWriter.obj("sku" to (existing.sku ?: "")))
        }
    }

    suspend fun addStockMovement(
        userId: String,
        productId: String,
        type: String, // PURCHASE | ADJUSTMENT | RETURN | TRANSFER
        quantity: Double,
        unitCost: Double?,
        reason: String?,
    ): Result<Unit> = runCatching {
        outbox.withTransaction {
            val now = System.currentTimeMillis()
            val movId = Uuidv7.new(now)
            val movement = StockMovementEntity(
                id = movId,
                product_id = productId,
                type = type,
                quantity = quantity,
                unit_cost = unitCost ?: 0.0,
                reference_id = null,
                reason = reason,
                user_id = userId,
                occurred_at = now,
                created_at = now,
                updated_at = now,
                version = 1,
                deleted = 0,
                sync_state = "pending"
            )
            catalog.insertStockMovement(movement)
            outbox.enqueueMap(
                "stock_movements", movId, OutboxWriter.Op.INSERT,
                "id" to movId, "product_id" to productId, "type" to type,
                "quantity" to quantity, "reason" to (reason ?: ""), "occurred_at" to now
            )
            audit.log(
                userId,
                AuditWriter.Action.STOCK_ADJUST,
                "stock_movements",
                movId,
                after = AuditWriter.obj("product_id" to productId, "type" to type, "quantity" to quantity, "reason" to (reason ?: ""))
            )
        }
    }
}
