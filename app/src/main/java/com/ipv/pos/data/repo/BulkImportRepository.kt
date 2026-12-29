package com.ipv.pos.data.repo

import com.ipv.pos.data.db.CategoryEntity
import com.ipv.pos.data.db.CustomerEntity
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.data.db.StockMovementEntity
import com.ipv.pos.data.db.SupplierEntity
import com.ipv.pos.data.import.PartiesImport
import com.ipv.pos.data.import.ProductImport
import com.ipv.pos.domain.Uuidv7

/**
 * Carga masiva de productos (carga inicial): inserta categorías nuevas, productos
 * y movimientos de stock inicial — TODO en una sola transacción Room con outbox
 * y auditoría, igual que cualquier otro cambio de negocio (arquitectura §5.1).
 *
 * SKU ya existente en BD → fila omitida (se reporta como skipped, no aborta el lote).
 */
class BulkImportRepository(
    private val db: IpvDatabase,
    private val outbox: OutboxWriter,
    private val audit: AuditWriter,
) {
    private val catalog get() = db.catalogDao()

    data class ImportResult(
        val inserted: Int,
        val skippedDuplicates: Int,
        val invalidRows: Int,
    )

    /** Resultado consolidado de la carga inicial completa (3 entidades). */
    data class FullImportResult(
        val products: ImportResult,
        val customers: ImportResult,
        val suppliers: ImportResult,
    ) {
        val totalInserted get() = products.inserted + customers.inserted + suppliers.inserted
        val totalSkipped get() = products.skippedDuplicates + customers.skippedDuplicates + suppliers.skippedDuplicates
        val totalInvalid get() = products.invalidRows + customers.invalidRows + suppliers.invalidRows
    }

    /**
     * Carga inicial completa: productos + clientes + proveedores en UNA transacción.
     * Si algo falla a nivel de BD, no se inserta nada (atómico).
     */
    suspend fun importAll(
        userId: String,
        products: List<ProductImport.ValidRow>,
        customers: List<PartiesImport.ValidCustomer>,
        suppliers: List<PartiesImport.ValidSupplier>,
        invalidCount: Int,
    ): FullImportResult = outbox.withTransaction {
        val p = importProductsInternal(userId, products)
        val c = importCustomersInternal(userId, customers)
        val s = importSuppliersInternal(userId, suppliers)
        audit.log(userId, AuditWriter.Action.STOCK_ADJUST, "bulk_import", null,
            after = AuditWriter.obj(
                "bulk_import_full" to true,
                "products" to p.inserted, "customers" to c.inserted, "suppliers" to s.inserted,
                "skipped" to (p.skippedDuplicates + c.skippedDuplicates + s.skippedDuplicates),
                "invalid_rows" to invalidCount,
            ))
        FullImportResult(p, c, s)
    }

    /** Importa solo productos (transacción propia). Usado por la pantalla si se importa por secciones. */
    suspend fun importProducts(
        userId: String,
        rows: List<ProductImport.ValidRow>,
    ): ImportResult {
        if (rows.isEmpty()) return ImportResult(0, 0, 0)
        val res = outbox.withTransaction { importProductsInternal(userId, rows) }
        audit.log(userId, AuditWriter.Action.STOCK_ADJUST, "products", null,
            after = AuditWriter.obj(
                "bulk_import" to true,
                "inserted" to res.inserted,
                "skipped_duplicates" to res.skippedDuplicates,
                "rows" to rows.size,
            ))
        return res
    }

    /** Lógica de productos SIN transacción propia — la abre quien llama (importAll). */
    private suspend fun importProductsInternal(
        userId: String,
        rows: List<ProductImport.ValidRow>,
    ): ImportResult {
        val now = System.currentTimeMillis()
        var inserted = 0
        var skipped = 0
        // caché de categorías creadas en este lote (nombre lowercase → id)
        val categoryCache = HashMap<String, String>()

        for (row in rows) {
                // SKU duplicado contra BD (doble check: la validación previa es por archivo)
                if (catalog.productBySku(row.sku) != null) { skipped++; continue }

                val categoryId = row.categoryName?.let { name ->
                    val key = name.trim().lowercase()
                    categoryCache[key] ?: run {
                        catalog.categoryByName(name.trim())?.id ?: run {
                            val id = Uuidv7.new(now)
                            val cat = CategoryEntity(
                                id = id, name = name.trim(),
                                created_at = now, updated_at = now,
                            )
                            catalog.insertCategory(cat)
                            outbox.enqueueMap("categories", id, OutboxWriter.Op.INSERT,
                                "id" to id, "name" to cat.name, "created_at" to now)
                            id
                        }.also { categoryCache[key] = it }
                    }
                }

                val productId = Uuidv7.new(now)
                val product = ProductEntity(
                    id = productId,
                    sku = row.sku,
                    barcode = row.barcode,
                    name = row.name,
                    category_id = categoryId,
                    unit = row.unit,
                    cost_price = row.costPrice,
                    sale_price = row.salePrice,
                    tax_rate = row.taxRate,
                    min_stock = row.minStock,
                    is_service = if (row.isService) 1 else 0,
                    created_at = now, updated_at = now,
                )
                catalog.insertProduct(product)
                outbox.enqueueMap("products", productId, OutboxWriter.Op.INSERT,
                    "id" to productId, "sku" to row.sku, "name" to row.name,
                    "sale_price" to row.salePrice, "category_id" to categoryId,
                    "is_service" to row.isService, "created_at" to now)

                // Stock inicial como movimiento ADJUSTMENT (append-only, spec §4.1)
                if (row.initialStock > 0.0 && !row.isService) {
                    val mvId = Uuidv7.new(now)
                    catalog.insertStockMovement(StockMovementEntity(
                        id = mvId, product_id = productId,
                        type = "ADJUSTMENT", quantity = row.initialStock,
                        unit_cost = row.costPrice,
                        reason = "carga_inicial", user_id = userId,
                        occurred_at = now, created_at = now, updated_at = now,
                    ))
                    outbox.enqueueMap("stock_movements", mvId, OutboxWriter.Op.INSERT,
                        "id" to mvId, "product_id" to productId,
                        "type" to "ADJUSTMENT", "quantity" to row.initialStock,
                        "reason" to "carga_inicial", "occurred_at" to now)
                }
                inserted++
        }
        return ImportResult(inserted, skipped, 0)
    }

    private suspend fun importCustomersInternal(
        userId: String,
        rows: List<PartiesImport.ValidCustomer>,
    ): ImportResult {
        val now = System.currentTimeMillis()
        var inserted = 0
        var skipped = 0
        for (row in rows) {
            if (catalog.customerByName(row.name) != null) { skipped++; continue }
            val id = Uuidv7.new(now)
            catalog.insertCustomer(CustomerEntity(
                id = id, name = row.name, tax_id = row.taxId, contact = row.contact,
                credit_limit = row.creditLimit,
                created_at = now, updated_at = now,
            ))
            outbox.enqueueMap("customers", id, OutboxWriter.Op.INSERT,
                "id" to id, "name" to row.name, "tax_id" to row.taxId,
                "contact" to row.contact, "credit_limit" to row.creditLimit,
                "created_at" to now)
            inserted++
        }
        return ImportResult(inserted, skipped, 0)
    }

    private suspend fun importSuppliersInternal(
        userId: String,
        rows: List<PartiesImport.ValidSupplier>,
    ): ImportResult {
        val now = System.currentTimeMillis()
        var inserted = 0
        var skipped = 0
        for (row in rows) {
            if (catalog.supplierByName(row.name) != null) { skipped++; continue }
            val id = Uuidv7.new(now)
            catalog.insertSupplier(SupplierEntity(
                id = id, name = row.name, tax_id = row.taxId, contact = row.contact,
                created_at = now, updated_at = now,
            ))
            outbox.enqueueMap("suppliers", id, OutboxWriter.Op.INSERT,
                "id" to id, "name" to row.name, "tax_id" to row.taxId,
                "contact" to row.contact, "created_at" to now)
            inserted++
        }
        return ImportResult(inserted, skipped, 0)
    }
}
