package com.ipv.pos.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base Room v2 (SQLCipher vía openHelperFactory en AppGraph).
 * Migraciones versionadas a partir de v2 (spec §4.7); exportSchema genera el JSON
 * de esquema en app/schemas para revisión en code review.
 */
@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        StockMovementEntity::class,
        SupplierEntity::class,
        CustomerEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        PaymentEntity::class,
        CashSessionEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        UserEntity::class,
        AuditLogEntity::class,
        OutboxEntity::class,
        SettingEntity::class,
        SchemaMetaEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class IpvDatabase : RoomDatabase() {
    abstract fun usersDao(): UsersDao
    abstract fun systemDao(): SystemDao
    abstract fun catalogDao(): CatalogDao
    abstract fun salesDao(): SalesDao
    abstract fun cashDao(): CashDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        const val NAME = "ipv_pos.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE products ADD COLUMN max_stock REAL NOT NULL DEFAULT 9999.0")
            }
        }
    }
}
