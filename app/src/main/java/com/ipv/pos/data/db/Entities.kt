package com.ipv.pos.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

// ---------- Catálogo e inventario ----------

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parent_id: String? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val barcode: String? = null,
    val name: String,
    val category_id: String? = null,
    val unit: String = "und",
    val cost_price: Double = 0.0,
    val sale_price: Double = 0.0,
    val tax_rate: Double = 0.10,
    val min_stock: Double = 0.0,
    val max_stock: Double = 9999.0,
    val is_service: Int = 0,
    val parent_id: String? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

data class ProductWithStockEntity(
    @androidx.room.Embedded val product: ProductEntity,
    val stock: Double,
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey val id: String,
    val product_id: String,
    val type: String,
    val quantity: Double,
    val unit_cost: Double? = null,
    val reference_id: String? = null,
    val reason: String? = null,
    val user_id: String? = null,
    val occurred_at: Long,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tax_id: String? = null,
    val contact: String? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

// ---------- POS y ventas ----------

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tax_id: String? = null,
    val contact: String? = null,
    val credit_limit: Double? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val invoice_id: String? = null,
    val customer_id: String? = null,
    val user_id: String,
    val subtotal: Double,
    val discount: Double,
    val tax_total: Double,
    val total: Double,
    val payment_method: String? = null,
    val status: String,
    val sold_at: Long,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey val id: String,
    val sale_id: String,
    val product_id: String,
    val quantity: Double,
    val unit_price: Double,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val sale_id: String? = null,
    val method: String,
    val amount: Double,
    val currency: String,
    val exchange_rate: Double? = null,
    val reference: String? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "cash_register_sessions")
data class CashSessionEntity(
    @PrimaryKey val id: String,
    val user_id: String,
    val opened_at: Long,
    val closed_at: Long? = null,
    val opening_balance: Double,
    val expected_balance: Double? = null,
    val counted_balance: Double? = null,
    val difference: Double? = null,
    val status: String = "OPEN",
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

// ---------- Facturación ----------

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String,
    val folio: String,
    val customer_id: String? = null,
    val sale_id: String? = null,
    val issue_date: Long,
    val status: String,
    val pdf_path: String? = null,
    val qr_payload: String? = null,
    val authority_ack: String? = null,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "invoice_items")
data class InvoiceItemEntity(
    @PrimaryKey val id: String,
    val invoice_id: String,
    val product_id: String? = null,
    val description: String,
    val quantity: Double,
    val unit_price: Double,
    val tax_rate: Double,
    val tax_amount: Double,
    val total: Double,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

// ---------- Sistema ----------

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String,
    val pin_hash: String,
    val pin_salt: String,
    val failed_attempts: Int = 0,
    val locked_until: Long? = null,
    val active: Int = 1,
    val created_at: Long,
    val updated_at: Long,
    val version: Int = 1,
    val deleted: Int = 0,
    val sync_state: String = "pending",
)

@Entity(tableName = "audit_log")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val user_id: String?,
    val action: String,
    val entity: String? = null,
    val entity_id: String? = null,
    val before_json: String? = null,
    val after_json: String? = null,
    val at: Long,
)

@Entity(tableName = "outbox")
data class OutboxEntity(
    @PrimaryKey val id: String,
    val entity: String,
    val entity_id: String,
    val operation: String,
    val payload_json: String,
    val attempts: Int = 0,
    val last_error: String? = null,
    val queued_at: Long,
)

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value_json: String,
    val updated_at: Long,
)

@Entity(tableName = "schema_meta")
data class SchemaMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)
