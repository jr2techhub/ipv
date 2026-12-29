package com.ipv.pos.data.import

import java.math.BigDecimal
import java.text.Normalizer

/**
 * Parseo de las hojas Clientes y Proveedores de la plantilla de carga inicial.
 * Lógica pura (sin Android ni Room) → testeable en JVM.
 *
 * Clientes:    nombre*, documento_fiscal, contacto, limite_credito (CUP, vacío = sin límite)
 * Proveedores: nombre*, documento_fiscal, contacto
 */
object PartiesImport {

    private fun norm(s: String): String = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

    private val CUSTOMER_HEADERS = mapOf(
        "nombre" to listOf("nombre", "name", "cliente", "razon social", "empresa"),
        "tax_id" to listOf("documento_fiscal", "tax_id", "ruc", "nit", "ci", "documento"),
        "contacto" to listOf("contacto", "contact", "telefono", "teléfono", "email", "correo"),
        "limite_credito" to listOf("limite_credito", "límite_credito", "credito", "crédito", "credit_limit", "limite"),
    )

    private val SUPPLIER_HEADERS = mapOf(
        "nombre" to listOf("nombre", "name", "proveedor", "razon social", "empresa", "supplier"),
        "tax_id" to listOf("documento_fiscal", "tax_id", "ruc", "nit", "ci", "documento"),
        "contacto" to listOf("contacto", "contact", "telefono", "teléfono", "email", "correo"),
    )

    data class ValidCustomer(
        val rowNum: Int,
        val name: String,
        val taxId: String?,
        val contact: String?,
        val creditLimit: Double?,     // null = sin límite (spec §4.6)
    )

    data class ValidSupplier(
        val rowNum: Int,
        val name: String,
        val taxId: String?,
        val contact: String?,
    )

    data class InvalidRow(val rowNum: Int, val reason: String)

    data class CustomerResult(val valid: List<ValidCustomer>, val invalid: List<InvalidRow>)
    data class SupplierResult(val valid: List<ValidSupplier>, val invalid: List<InvalidRow>)

    fun parseCustomers(rows: List<List<String>>): CustomerResult {
        val cols = resolveColumns(rows, CUSTOMER_HEADERS, "nombre") ?: return CustomerResult(emptyList(), emptyList())
        val valid = mutableListOf<ValidCustomer>()
        val invalid = mutableListOf<InvalidRow>()
        val seen = HashSet<String>()
        for (i in 1 until rows.size) {
            val row = rows[i]
            val rowNum = i + 1
            if (row.all { it.isBlank() }) continue
            val name = cell(row, cols, "nombre")
            if (name.isEmpty()) { invalid += InvalidRow(rowNum, "Nombre vacío"); continue }
            if (!seen.add(name.lowercase())) { invalid += InvalidRow(rowNum, "Cliente duplicado en el archivo: $name"); continue }
            val limitRaw = cell(row, cols, "limite_credito")
            val limit = if (limitRaw.isEmpty()) null else parseDecimal(limitRaw)
            if (limitRaw.isNotEmpty() && limit == null) {
                invalid += InvalidRow(rowNum, "limite_credito no es un número válido: '$limitRaw'"); continue
            }
            if (limit != null && limit < BigDecimal.ZERO) {
                invalid += InvalidRow(rowNum, "limite_credito no puede ser negativo"); continue
            }
            valid += ValidCustomer(
                rowNum = rowNum, name = name,
                taxId = cell(row, cols, "tax_id").ifEmpty { null },
                contact = cell(row, cols, "contacto").ifEmpty { null },
                creditLimit = limit?.toDouble(),
            )
        }
        return CustomerResult(valid, invalid)
    }

    fun parseSuppliers(rows: List<List<String>>): SupplierResult {
        val cols = resolveColumns(rows, SUPPLIER_HEADERS, "nombre") ?: return SupplierResult(emptyList(), emptyList())
        val valid = mutableListOf<ValidSupplier>()
        val invalid = mutableListOf<InvalidRow>()
        val seen = HashSet<String>()
        for (i in 1 until rows.size) {
            val row = rows[i]
            val rowNum = i + 1
            if (row.all { it.isBlank() }) continue
            val name = cell(row, cols, "nombre")
            if (name.isEmpty()) { invalid += InvalidRow(rowNum, "Nombre vacío"); continue }
            if (!seen.add(name.lowercase())) { invalid += InvalidRow(rowNum, "Proveedor duplicado en el archivo: $name"); continue }
            valid += ValidSupplier(
                rowNum = rowNum, name = name,
                taxId = cell(row, cols, "tax_id").ifEmpty { null },
                contact = cell(row, cols, "contacto").ifEmpty { null },
            )
        }
        return SupplierResult(valid, invalid)
    }

    /** Resuelve encabezados → índice de columna; null si falta el requerido. */
    private fun resolveColumns(
        rows: List<List<String>>,
        headers: Map<String, List<String>>,
        requiredKey: String,
    ): Map<String, Int>? {
        if (rows.isEmpty()) return null
        val colOf = HashMap<String, Int>()
        rows[0].forEachIndexed { i, h ->
            val key = headers.entries.firstOrNull { (_, aliases) -> aliases.contains(norm(h)) }?.key
            if (key != null && !colOf.containsKey(key)) colOf[key] = i
        }
        return if (colOf.containsKey(requiredKey)) colOf else null
    }

    private fun cell(row: List<String>, cols: Map<String, Int>, key: String): String =
        cols[key]?.let { row.getOrElse(it) { "" } }?.trim().orEmpty()

    private fun parseDecimal(raw: String): BigDecimal? {
        val cleaned = raw.replace("$", "").replace(" ", "").replace(",", ".")
        return runCatching { BigDecimal(cleaned) }.getOrNull()
    }
}
