package com.ipv.pos.data.import

import com.ipv.pos.data.import.Xlsx.Cell
import com.ipv.pos.data.import.Xlsx.Sheet
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.Normalizer

/**
 * Carga masiva de productos desde plantilla Excel (carga inicial del negocio).
 * Lógica PURA (sin Android ni Room) → testeable en JVM.
 *
 * Columnas de la plantilla (fila 1 = encabezados, fila 2+ = datos):
 *   sku*, nombre*, categoria, codigo_barras, unidad,
 *   precio_costo, precio_venta, tasa_impuesto (%), stock_inicial, stock_minimo, es_servicio
 *
 * `tasa_impuesto` se expresa como PORCENTAJE (10 = 10%) y se persiste como fracción
 * (0.10) en products.tax_rate, igual que el resto del dominio.
 */
object ProductImport {

    // ---------- Encabezados aceptados (normalizados: minúsculas, sin acentos) ----------

    private fun norm(s: String): String = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

    private val HEADERS = mapOf(
        "sku" to listOf("sku", "codigo", "codigo producto", "cod"),
        "nombre" to listOf("nombre", "name", "descripcion", "producto", "articulo"),
        "categoria" to listOf("categoria", "category", "departamento", "grupo"),
        "codigo_barras" to listOf("codigo_barras", "codigo de barras", "barcode", "ean", "upc"),
        "unidad" to listOf("unidad", "unit", "um"),
        "precio_costo" to listOf("precio_costo", "costo", "cost_price", "precio costo", "costo_unitario"),
        "precio_venta" to listOf("precio_venta", "precio", "venta", "sale_price", "precio de venta", "precio_unitario"),
        "tasa_impuesto" to listOf("tasa_impuesto", "impuesto", "tax", "iva", "tasa de impuesto", "% impuesto"),
        "stock_inicial" to listOf("stock_inicial", "stock", "cantidad_inicial", "existencia", "cantidad"),
        "stock_minimo" to listOf("stock_minimo", "minimo", "min_stock", "stock minimo"),
        "es_servicio" to listOf("es_servicio", "servicio", "service", "es servicio"),
    )

    // ---------- Resultado del parseo ----------

    /** Fila válida lista para persistir. */
    data class ValidRow(
        val rowNum: Int,
        val sku: String,
        val name: String,
        val categoryName: String?,
        val barcode: String?,
        val unit: String,
        val costPrice: Double,
        val salePrice: Double,
        val taxRate: Double,          // fracción 0..1
        val initialStock: Double,
        val minStock: Double,
        val isService: Boolean,
    )

    data class InvalidRow(val rowNum: Int, val reason: String)

    data class ParseResult(
        val valid: List<ValidRow>,
        val invalid: List<InvalidRow>,
    ) {
        val totalRows get() = valid.size + invalid.size
    }

    /**
     * Parsea las filas de texto de la hoja (fila 0 = encabezados).
     * Filas completamente vacías se ignoran. SKU duplicado dentro del archivo → inválida.
     */
    fun parse(rows: List<List<String>>): ParseResult {
        if (rows.isEmpty()) return ParseResult(emptyList(), emptyList())

        val headerRow = rows[0]
        val colOf = HashMap<String, Int>()
        headerRow.forEachIndexed { i, h ->
            val key = HEADERS.entries.firstOrNull { (_, aliases) -> aliases.contains(norm(h)) }?.key
            if (key != null && !colOf.containsKey(key)) colOf[key] = i
        }
        require(colOf.containsKey("sku") && colOf.containsKey("nombre")) {
            "La plantilla no tiene los encabezados requeridos (sku, nombre)"
        }

        fun cell(row: List<String>, key: String): String =
            colOf[key]?.let { row.getOrElse(it) { "" } }?.trim().orEmpty()

        val valid = mutableListOf<ValidRow>()
        val invalid = mutableListOf<InvalidRow>()
        val seenSkus = HashSet<String>()

        for (i in 1 until rows.size) {
            val row = rows[i]
            val rowNum = i + 1                       // número de fila en Excel (1-based)
            if (row.all { it.isBlank() }) continue   // fila vacía

            val sku = cell(row, "sku")
            val name = cell(row, "nombre")
            when {
                sku.isEmpty() -> { invalid += InvalidRow(rowNum, "SKU vacío"); continue }
                name.isEmpty() -> { invalid += InvalidRow(rowNum, "Nombre vacío"); continue }
            }
            val skuKey = sku.lowercase()
            if (!seenSkus.add(skuKey)) {
                invalid += InvalidRow(rowNum, "SKU duplicado en el archivo: $sku"); continue
            }

            val nums = listOf(
                "precio_costo" to cell(row, "precio_costo"),
                "precio_venta" to cell(row, "precio_venta"),
                "tasa_impuesto" to cell(row, "tasa_impuesto"),
                "stock_inicial" to cell(row, "stock_inicial"),
                "stock_minimo" to cell(row, "stock_minimo"),
            ).map { (field, raw) -> field to parseDecimal(raw, rowNum, field) }
            val numErr = nums.firstNotNullOfOrNull { (_, r) -> r.error }
            if (numErr != null) { invalid += numErr; continue }
            val cost = nums[0].second.value!!
            val sale = nums[1].second.value!!
            val taxPctVal = nums[2].second.value!!
            val stock = nums[3].second.value!!
            val minStock = nums[4].second.value!!
            if (taxPctVal < BigDecimal.ZERO || taxPctVal > BigDecimal("100")) {
                invalid += InvalidRow(rowNum, "tasa_impuesto debe estar entre 0 y 100"); continue
            }
            if (stock < BigDecimal.ZERO || minStock < BigDecimal.ZERO) {
                invalid += InvalidRow(rowNum, "Las cantidades no pueden ser negativas"); continue
            }

            val isService = parseBool(cell(row, "es_servicio"))
            if (isService && stock > BigDecimal.ZERO) {
                invalid += InvalidRow(rowNum, "Un servicio no puede tener stock inicial"); continue
            }

            valid += ValidRow(
                rowNum = rowNum,
                sku = sku,
                name = name,
                categoryName = cell(row, "categoria").ifEmpty { null },
                barcode = cell(row, "codigo_barras").ifEmpty { null },
                unit = cell(row, "unidad").ifEmpty { "und" },
                costPrice = cost.toDouble(),
                salePrice = sale.toDouble(),
                taxRate = taxPctVal.movePointLeft(2).toDouble(),   // 10 → 0.10
                initialStock = stock.toDouble(),
                minStock = minStock.toDouble(),
                isService = isService,
            )
        }
        return ParseResult(valid, invalid)
    }

    private data class NumResult(val value: BigDecimal?, val error: InvalidRow?)

    /** Parsea decimal tolerante: coma o punto decimal, espacios, "$". Vacío → 0. */
    private fun parseDecimal(raw: String, rowNum: Int, field: String): NumResult {
        if (raw.isEmpty()) return NumResult(BigDecimal.ZERO, null)
        val cleaned = raw.replace("$", "").replace(" ", "").replace(",", ".")
        val bd = runCatching { BigDecimal(cleaned) }.getOrNull()
        return if (bd == null) NumResult(null, InvalidRow(rowNum, "$field no es un número válido: '$raw'"))
        else NumResult(bd, null)
    }

    private fun parseBool(raw: String): Boolean = when (norm(raw)) {
        "si", "sí", "yes", "true", "1", "verdadero" -> true
        else -> false
    }

    // ---------- Plantilla ----------

    /** Genera el .xlsx de la plantilla con encabezados + 2 filas de ejemplo. */
    fun templateBytes(): ByteArray {
        val headers = listOf(
            "sku", "nombre", "categoria", "codigo_barras", "unidad",
            "precio_costo", "precio_venta", "tasa_impuesto",
            "stock_inicial", "stock_minimo", "es_servicio",
        )
        val examples = listOf(
            listOf("P-001", "Arroz 1kg", "Abarrotes", "", "und", "2.50", "3.50", "10", "50", "5", "no"),
            listOf("S-001", "Servicio de entrega", "Servicios", "", "serv", "0", "5.00", "10", "0", "0", "si"),
        )
        val dataRows = examples.map { row ->
            row.mapIndexed { i, v ->
                // precios/stock como números reales para que Excel los trate como tal
                if (i in setOf(5, 6, 7, 8, 9) && v.isNotEmpty()) Cell.Number(v.toDouble()) else Cell.Text(v)
            }
        }
        val products = Sheet(
            "Productos",
            listOf(headers.map { Cell.Text(it) }) + dataRows,
        )
        val customers = Sheet(
            "Clientes",
            listOf(
                listOf("nombre", "documento_fiscal", "contacto", "limite_credito").map { Cell.Text(it) },
                listOf(Cell.Text("Cliente ejemplo"), Cell.Text("99010123456"), Cell.Text("555-1234"), Cell.Number(5000.0)),
            ),
        )
        val suppliers = Sheet(
            "Proveedores",
            listOf(
                listOf("nombre", "documento_fiscal", "contacto").map { Cell.Text(it) },
                listOf(Cell.Text("Proveedor ejemplo"), Cell.Text("88020234567"), Cell.Text("555-9876")),
            ),
        )
        val help = Sheet(
            "Instrucciones",
            listOf(
                listOf(Cell.Text("CARGA INICIAL — IPV (Productos + Clientes + Proveedores)")),
                listOf(Cell.Blank),
                listOf(Cell.Text("Complete cada hoja por separado; las filas vacías se ignoran.")),
                listOf(Cell.Text("PRODUCTOS: sku* y nombre* obligatorios. tasa_impuesto es PORCENTAJE (10 = 10%).")),
                listOf(Cell.Text("  es_servicio: 'si' para servicios (no manejan stock). categoria se crea si no existe.")),
                listOf(Cell.Text("  stock_inicial genera un movimiento de inventario tipo ADJUSTMENT.")),
                listOf(Cell.Text("CLIENTES: nombre* obligatorio. limite_credito en CUP; vacío = sin límite.")),
                listOf(Cell.Text("PROVEEDORES: nombre* obligatorio.")),
                listOf(Cell.Text("No modifique los encabezados (fila 1) de cada hoja.")),
                listOf(Cell.Text("Los nombres/SKU duplicados (en el archivo o ya existentes) se rechazan.")),
            ),
        )
        return Xlsx.writeWorkbook(listOf(products, customers, suppliers, help))
    }
}
