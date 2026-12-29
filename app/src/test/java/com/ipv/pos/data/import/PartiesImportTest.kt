package com.ipv.pos.data.import

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests JVM puros del parseo de clientes/proveedores y lectura multi-hoja. */
class PartiesImportTest {

    private fun row(vararg cells: String) = cells.toList()

    private val custHeader = row("nombre", "documento_fiscal", "contacto", "limite_credito")
    private val suppHeader = row("nombre", "documento_fiscal", "contacto")

    // ---------- Clientes ----------

    @Test fun `cliente valido completo`() {
        val r = PartiesImport.parseCustomers(listOf(
            custHeader,
            row("Café Central", "99010123456", "555-1234", "5000"),
        ))
        assertEquals(1, r.valid.size)
        assertTrue(r.invalid.isEmpty())
        val c = r.valid[0]
        assertEquals("Café Central", c.name)
        assertEquals("99010123456", c.taxId)
        assertEquals("555-1234", c.contact)
        assertEquals(5000.0, c.creditLimit!!, 0.001)
    }

    @Test fun `cliente sin limite de credito es valido y null`() {
        val r = PartiesImport.parseCustomers(listOf(
            custHeader,
            row("Cliente Mostrador", "", "", ""),
        ))
        assertEquals(1, r.valid.size)
        assertNull(r.valid[0].creditLimit)
        assertNull(r.valid[0].taxId)
    }

    @Test fun `cliente con limite invalido o negativo falla`() {
        val r = PartiesImport.parseCustomers(listOf(
            custHeader,
            row("A", "", "", "abc"),
            row("B", "", "", "-100"),
        ))
        assertEquals(0, r.valid.size)
        assertEquals(2, r.invalid.size)
    }

    @Test fun `cliente duplicado en archivo se rechaza`() {
        val r = PartiesImport.parseCustomers(listOf(
            custHeader,
            row("Mismo Nombre", "", "", ""),
            row("mismo nombre", "", "", ""),
        ))
        assertEquals(1, r.valid.size)
        assertEquals(1, r.invalid.size)
    }

    @Test fun `encabezados con acentos y alias`() {
        val r = PartiesImport.parseCustomers(listOf(
            row("Cliente", "RUC", "Teléfono", "Crédito"),
            row("Empresa X", "123", "999", "1000"),
        ))
        assertEquals(1, r.valid.size)
        assertEquals(1000.0, r.valid[0].creditLimit!!, 0.001)
    }

    // ---------- Proveedores ----------

    @Test fun `proveedor valido`() {
        val r = PartiesImport.parseSuppliers(listOf(
            suppHeader,
            row("Arrocería del Sur", "88020234567", "555-9876"),
        ))
        assertEquals(1, r.valid.size)
        assertEquals("Arrocería del Sur", r.valid[0].name)
        assertEquals("88020234567", r.valid[0].taxId)
    }

    @Test fun `proveedor sin nombre es invalido`() {
        val r = PartiesImport.parseSuppliers(listOf(
            suppHeader,
            row("", "123", ""),
        ))
        assertEquals(0, r.valid.size)
        assertEquals(1, r.invalid.size)
    }

    // ---------- Multi-hoja ----------

    @Test fun `plantilla tiene las 3 hojas de datos y se leen por nombre`() {
        val bytes = ProductImport.templateBytes()
        val names = Xlsx.sheetNames(bytes)
        assertTrue(names.contains("Productos"))
        assertTrue(names.contains("Clientes"))
        assertTrue(names.contains("Proveedores"))

        val products = Xlsx.readSheet(bytes, "Productos")
        assertEquals("sku", products[0][0])
        assertEquals("P-001", products[1][0])

        val customers = Xlsx.readSheet(bytes, "Clientes")
        assertEquals("nombre", customers[0][0])
        assertEquals("Cliente ejemplo", customers[1][0])

        val suppliers = Xlsx.readSheet(bytes, "Proveedores")
        assertEquals("Proveedor ejemplo", suppliers[1][0])

        // los parsers consumen las hojas directamente
        assertEquals(2, ProductImport.parse(products).valid.size)
        assertEquals(1, PartiesImport.parseCustomers(customers).valid.size)
        assertEquals(1, PartiesImport.parseSuppliers(suppliers).valid.size)
    }

    @Test fun `leer hoja inexistente lanza error claro`() {
        val bytes = ProductImport.templateBytes()
        try {
            Xlsx.readSheet(bytes, "NoExiste")
            org.junit.Assert.fail("debió lanzar excepción")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("NoExiste"))
        }
    }
}
