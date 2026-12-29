package com.ipv.pos.di

import android.content.Context
import androidx.room.Room
import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.DatabaseKeyProvider
import com.ipv.pos.data.db.UserEntity
import com.ipv.pos.data.repo.AuditWriter
import com.ipv.pos.data.repo.AuthRepository
import com.ipv.pos.data.repo.BulkImportRepository
import com.ipv.pos.data.repo.OutboxWriter
import com.ipv.pos.data.repo.ProductRepository
import com.ipv.pos.data.repo.SaleRepository
import com.ipv.pos.data.repo.SettingsRepository
import com.ipv.pos.data.sync.SyncEngine
import com.ipv.pos.domain.TrialSecurity
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * DI manual por grafos de constructores (ADR-001 §2): sin Hilt, menos APK, explícito.
 * Singleton de DB con SQLCipher; lazy para no tocar Keystore en el hilo principal del test.
 */
class AppGraph(val context: Context) {

    val db: IpvDatabase by lazy {
        Room.databaseBuilder(context, IpvDatabase::class.java, IpvDatabase.NAME)
            .openHelperFactory(DatabaseKeyProvider.sqlCipherFactory(context))
            .addMigrations(IpvDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    val outbox: OutboxWriter by lazy { OutboxWriter(db) }
    val audit: AuditWriter by lazy { AuditWriter(db) }
    val auth: AuthRepository by lazy { AuthRepository(db, outbox, audit) }
    val settings: SettingsRepository by lazy { SettingsRepository(db, context, outbox) }
    val bulkImport: BulkImportRepository by lazy { BulkImportRepository(db, outbox, audit) }
    val saleRepository: SaleRepository by lazy { SaleRepository(db, outbox, audit, settings) }
    val productRepository: ProductRepository by lazy { ProductRepository(db, outbox, audit) }
    val syncEngine: SyncEngine by lazy { SyncEngine(context, db, settings) }
    val trialSecurity: TrialSecurity by lazy { TrialSecurity(db) }

    /**
     * Sesión activa compartida por toda la app. Vive en el grafo (singleton) y NO en un
     * ViewModel por destino: los VMs de Navigation se recrean por back-stack entry y
     * perderían el usuario logueado (bug de Home en blanco). Se limpia en logout.
     */
    val sessionUser = MutableStateFlow<UserEntity?>(null)
}
