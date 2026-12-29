package com.ipv.pos.data.db

import com.ipv.pos.di.AppGraph
import com.ipv.pos.domain.Uuidv7
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    suspend fun seedIfNeeded(graph: AppGraph, userId: String) {
        withContext(Dispatchers.IO) {
            val count = graph.db.catalogDao().countProducts()
            if (count > 0) return@withContext

            graph.outbox.withTransaction {
                val now = System.currentTimeMillis()
                val catalog = graph.db.catalogDao()

                // Categorías
                listOf(
                    "Bebidas y Refrescos", "Alimentos Básicos", "Aseo y Limpieza",
                    "Snacks y Dulces", "Ferretería y Hogar", "Tecnología y Móviles",
                    "Cuidado Personal", "Lácteos y Embutidos"
                ).forEachIndexed { index, catName ->
                    val catId = "cat-$index"
                    if (catalog.categoryById(catId) == null) {
                        catalog.upsertCategory(
                            CategoryEntity(
                                id = catId,
                                name = catName,
                                created_at = now,
                                updated_at = now
                            )
                        )
                    }
                }

                // Clientes de prueba
                for (i in 1..15) {
                    val custId = "cust-$i"
                    if (catalog.customerById(custId) == null) {
                        catalog.upsertCustomer(
                            CustomerEntity(
                                id = custId,
                                name = "Cliente Demo $i",
                                tax_id = "800101$i" + "123",
                                contact = "+53520000$i",
                                credit_limit = 10000.0,
                                created_at = now,
                                updated_at = now
                            )
                        )
                    }
                }

                // Proveedores de prueba
                for (i in 1..8) {
                    val supId = "sup-$i"
                    if (catalog.supplierById(supId) == null) {
                        catalog.upsertSupplier(
                            SupplierEntity(
                                id = supId,
                                name = "Distribuidora Mayorista $i",
                                tax_id = "TUP-900$i",
                                contact = "contacto$i@mayorista.cu",
                                created_at = now,
                                updated_at = now
                            )
                        )
                    }
                }

                // 200 Productos de prueba
                val categories = listOf("cat-0", "cat-1", "cat-2", "cat-3", "cat-4", "cat-5", "cat-6", "cat-7")

                val productTypes = listOf(
                    Pair("Refrescos Lata 350ml", 250.0),
                    Pair("Cerveza Cristal 330ml", 300.0),
                    Pair("Agua Mineral 1.5L", 150.0),
                    Pair("Malta Bucanero", 220.0),
                    Pair("Jugo en Caja 1L", 400.0),
                    Pair("Arroz White 1kg", 180.0),
                    Pair("Frijoles Negros 1kg", 350.0),
                    Pair("Aceite Comestible 1L", 900.0),
                    Pair("Azúcar Blanca 1kg", 200.0),
                    Pair("Sal Fina 1kg", 100.0),
                    Pair("Detergente Líquido 500ml", 600.0),
                    Pair("Jabón de Baño", 120.0),
                    Pair("Cloro Desinfectante 1L", 250.0),
                    Pair("Papel Higiénico (pack 4)", 400.0),
                    Pair("Lavandina 500ml", 200.0),
                    Pair("Galletas Saladas", 180.0),
                    Pair("Chocolate en Barra", 300.0),
                    Pair("Caramelos Surtidos 100g", 150.0),
                    Pair("Papa Frita de Bolsita", 250.0),
                    Pair("Bombillo LED 12W", 800.0),
                    Pair("Cinta Adhesiva", 150.0),
                    Pair("Pilas AA (par)", 350.0),
                    Pair("Cable USB Tipo C", 500.0),
                    Pair("Cargador USB 2A", 1200.0),
                    Pair("Audífonos Manos Libres", 1500.0),
                    Pair("Pasta Dental 100g", 450.0),
                    Pair("Desodorante Roll-On", 550.0),
                    Pair("Shampoo 400ml", 950.0),
                    Pair("Queso Gouda 200g", 750.0),
                    Pair("Jamón Extra 200g", 650.0)
                )

                for (i in 1..200) {
                    val base = productTypes[(i - 1) % productTypes.size]
                    val prodId = Uuidv7.new(now + i)
                    val sku = "SKU-%03d".format(i)
                    val barcode = "85012345%04d".format(i)
                    val name = "${base.first} #${i}"
                    val catId = categories[i % categories.size]
                    val cost = base.second * 0.7
                    val price = base.second + (i % 50).toDouble()
                    val initialStock = (10 + (i * 7) % 90).toDouble()

                    val product = ProductEntity(
                        id = prodId,
                        sku = sku,
                        barcode = barcode,
                        name = name,
                        category_id = catId,
                        unit = if (i % 3 == 0) "kg" else if (i % 5 == 0) "lt" else "und",
                        cost_price = cost,
                        sale_price = price,
                        tax_rate = 0.10,
                        min_stock = 5.0,
                        is_service = 0,
                        created_at = now,
                        updated_at = now,
                        version = 1,
                        deleted = 0,
                        sync_state = "pending"
                    )
                    catalog.upsertProduct(product)

                    // Movimiento de stock inicial
                    val movId = Uuidv7.new(now + i + 1000)
                    catalog.insertStockMovement(
                        StockMovementEntity(
                            id = movId,
                            product_id = prodId,
                            type = "INITIAL_STOCK",
                            quantity = initialStock,
                            unit_cost = cost,
                            reference_id = null,
                            reason = "Seed demo 200 productos",
                            user_id = userId,
                            occurred_at = now,
                            created_at = now,
                            updated_at = now
                        )
                    )
                }
            }
        }
    }
}
