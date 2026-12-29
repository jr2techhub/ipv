package com.ipv.pos.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsersDao {
    @Insert
    suspend fun insert(e: UserEntity)

    @Update
    suspend fun update(e: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun byId(id: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE deleted = 0 AND active = 1")
    suspend fun countActive(): Int

    /** Usuarios activos para el selector de login; reactivo (Flow). */
    @Query("SELECT * FROM users WHERE deleted = 0 AND active = 1 ORDER BY name")
    fun observeActiveUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(e: UserEntity)
}

@Dao
interface SystemDao {
    // schema_meta
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(e: SchemaMetaEntity)

    @Query("SELECT value FROM schema_meta WHERE `key` = :key")
    suspend fun meta(key: String): String?

    // settings (clave→JSON)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(e: SettingEntity)

    @Query("SELECT value_json FROM settings WHERE `key` = :key")
    suspend fun setting(key: String): String?

    // audit_log (append-only)
    @Insert
    suspend fun insertAudit(e: AuditLogEntity)

    // outbox (cola de sync)
    @Insert
    suspend fun insertOutbox(e: OutboxEntity)

    /** Pendientes de sincronizar, en orden de llegada (FIFO). */
    @Query("SELECT * FROM outbox ORDER BY queued_at LIMIT :limit")
    suspend fun pendingOutbox(limit: Int): List<OutboxEntity>

    @Query("SELECT COUNT(*) FROM outbox")
    suspend fun outboxCount(): Int

    @Query("DELETE FROM outbox WHERE id IN (:ids)")
    suspend fun deleteOutbox(ids: List<String>)

    @Query("UPDATE outbox SET attempts = attempts + 1, last_error = :error WHERE id = :id")
    suspend fun markOutboxFailed(id: String, error: String?)
}

/** Catálogo: productos, categorías y movimientos de stock (append-only). */
@Dao
interface CatalogDao {
    // categories
    @Insert
    suspend fun insertCategory(e: CategoryEntity)

    /** LIKE en SQLite es case-insensitive para ASCII → match por nombre sin mayúsculas. */
    @Query("SELECT * FROM categories WHERE name LIKE :name AND deleted = 0 LIMIT 1")
    suspend fun categoryByName(name: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE deleted = 0 ORDER BY name")
    fun observeCategories(): Flow<List<CategoryEntity>>

    // products
    @Insert
    suspend fun insertProduct(e: ProductEntity)

    @Query("SELECT * FROM products WHERE sku = :sku AND deleted = 0 LIMIT 1")
    suspend fun productBySku(sku: String): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode AND deleted = 0 LIMIT 1")
    suspend fun productByBarcode(barcode: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products WHERE deleted = 0")
    suspend fun countProducts(): Int

    @Query("SELECT * FROM products WHERE deleted = 0 ORDER BY name")
    fun observeProducts(): Flow<List<ProductEntity>>

    /** Stock actual derivado de movimientos append-only (spec §4.1). */
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM stock_movements WHERE product_id = :productId AND deleted = 0")
    suspend fun stockOf(productId: String): Double

    // stock_movements (append-only: el stock actual se deriva por SUM)
    @Insert
    suspend fun insertStockMovement(e: StockMovementEntity)

    @Query("SELECT * FROM stock_movements WHERE product_id = :productId AND deleted = 0 ORDER BY occurred_at DESC")
    fun observeStockMovements(productId: String): Flow<List<StockMovementEntity>>

    // customers
    @Insert
    suspend fun insertCustomer(e: CustomerEntity)

    @Query("SELECT * FROM customers WHERE name LIKE :name AND deleted = 0 LIMIT 1")
    suspend fun customerByName(name: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE deleted = 0 ORDER BY name")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    // suppliers
    @Insert
    suspend fun insertSupplier(e: SupplierEntity)

    @Query("SELECT * FROM suppliers WHERE name LIKE :name AND deleted = 0 LIMIT 1")
    suspend fun supplierByName(name: String): SupplierEntity?

    @Query("SELECT * FROM suppliers WHERE deleted = 0 ORDER BY name")
    fun observeSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun supplierById(id: String): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupplier(e: SupplierEntity)

    // ---- sync pull: lookup por id + upsert (LWW) ----
    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun productById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(e: ProductEntity)

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun categoryById(id: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(e: CategoryEntity)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun customerById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(e: CustomerEntity)

    @Query("SELECT * FROM stock_movements WHERE id = :id")
    suspend fun movementById(id: String): StockMovementEntity?
}

/** Ventas, líneas y pagos del POS (Sprint 2). */
@Dao
interface SalesDao {
    @Insert
    suspend fun insertSale(e: SaleEntity)

    @Insert
    suspend fun insertSaleItem(e: SaleItemEntity)

    @Insert
    suspend fun insertPayment(e: PaymentEntity)

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun saleById(id: String): SaleEntity?

    @Query("SELECT * FROM sale_items WHERE sale_id = :saleId AND deleted = 0")
    suspend fun itemsOf(saleId: String): List<SaleItemEntity>

    @Query("SELECT * FROM payments WHERE sale_id = :saleId AND deleted = 0")
    suspend fun paymentsOf(saleId: String): List<PaymentEntity>

    @Query("SELECT * FROM sales WHERE deleted = 0 ORDER BY sold_at DESC")
    fun observeSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE deleted = 0 ORDER BY sold_at DESC")
    suspend fun getAllSales(): List<SaleEntity>
}

@Dao
interface CashDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(e: CashSessionEntity)

    @Query("SELECT * FROM cash_register_sessions WHERE status = 'OPEN' ORDER BY opened_at DESC LIMIT 1")
    suspend fun getActiveSession(): CashSessionEntity?

    @Query("SELECT * FROM cash_register_sessions WHERE status = 'OPEN' ORDER BY opened_at DESC LIMIT 1")
    fun observeActiveSession(): Flow<CashSessionEntity?>

    @Query("SELECT * FROM cash_register_sessions WHERE id = :id")
    suspend fun sessionById(id: String): CashSessionEntity?
}

@Dao
interface InvoiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(e: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItem(e: InvoiceItemEntity)

    @Query("SELECT * FROM invoices WHERE deleted = 0 ORDER BY issue_date DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun invoiceById(id: String): InvoiceEntity?
}
