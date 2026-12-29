package com.ipv.pos.data.import

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests JVM puros del parseo de plantilla y del codec XLSX (sin Android). */
class ProductImportTest {

    private fun row(vararg cells: String) = cells.toList()

    private val header = row(
        "sku", "nombre", "categoria", "codigo_barras", "unidad",
        "precio_costo", "precio_venta", "tasa_impuesto",
        "stock_inicial", "stock_minimo", "es_servicio",
    )

    @Test fun `parsea fila valida completa`() {
        val r = ProductImport.parse(listOf(
            header,
            row("P-1", "Arroz 1kg", "Abarrotes", "123", "und", "2.50", "3.50", "10", "50", "5", "no"),
        ))
        assertEquals(1, r.valid.size)
        assertTrue(r.invalid.isEmpty())
        val v = r.valid[0]
        assertEquals("P-1", v.sku)
        assertEquals("Arroz 1kg", v.name)
        assertEquals("Abarrotes", v.categoryName)
        assertEquals(2.50, v.costPrice, 0.001)
        assertEquals(3.50, v.salePrice, 0.001)
        assertEquals(0.10, v.taxRate, 0.0001)   // 10% → fracción
        assertEquals(50.0, v.initialStock, 0.001)
        assertEquals(5.0, v.minStock, 0.001)
        assertEquals(false, v.isService)
    }

    @Test fun `encabezados con acentos y alias funcionan`() {
        val r = ProductImport.parse(listOf(
            row("SKU", "Nombre", "Categoría", "Precio", "Stock"),
            row("X-1", "Pan", "Panadería", "0.80", "20"),
        ))
        assertEquals(1, r.valid.size)
        assertEquals(0.80, r.valid[0].salePrice, 0.001)
        assertEquals(20.0, r.valid[0].initialStock, 0.001)
    }

    @Test fun `sku vacio y nombre vacio son invalidos`() {
        val r = ProductImport.parse(listOf(
            header,
            row("", "Sin sku", "", "", "", "", "", "", "", "", ""),
            row("P-2", "", "", "", "", "", "", "", "", "", ""),
        ))
        assertEquals(0, r.valid.size)
        assertEquals(2, r.invalid.size)
    }

    @Test fun `sku duplicado en archivo se rechaza`() {
        val r = ProductImport.parse(listOf(
            header,
            row("P-1", "Uno", "", "", "", "1", "2", "10", "0", "0", "no"),
            row("p-1", "Dos", "", "", "", "1", "2", "10", "0", "0", "no"),   // case-insensitive
        ))
        assertEquals(1, r.valid.size)
        assertEquals(1, r.invalid.size)
        assertTrue(r.invalid[0].reason.contains("duplicado"))
    }

    @Test fun `numeros con coma decimal y signo peso`() {
        val r = ProductImport.parse(listOf(
            header,
            row("P-1", "Queso", "", "", "", "$1,25", "2,00", "10", "3,5", "0", "no"),
        ))
        assertEquals(1, r.valid.size)
        assertEquals(1.25, r.valid[0].costPrice, 0.001)
        assertEquals(3.5, r.valid[0].initialStock, 0.001)
    }

    @Test fun `tasa de impuesto fuera de rango y stock negativo fallan`() {
        val r = ProductImport.parse(listOf(
            header,
            row("P-1", "A", "", "", "", "1", "2", "150", "0", "0", "no"),
            row("P-2", "B", "", "", "", "1", "2", "10", "-5", "0", "no"),
        ))
        assertEquals(0, r.valid.size)
        assertEquals(2, r.invalid.size)
    }

    @Test fun `servicio con stock inicial es invalido`() {
        val r = ProductImport.parse(listOf(
            header,
            row("S-1", "Delivery", "", "", "serv", "0", "5", "10", "10", "0", "si"),
        ))
        assertEquals(0, r.valid.size)
        assertTrue(r.invalid[0].reason.contains("servicio"))
    }

    @Test fun `filas vacias se ignoran`() {
        val r = ProductImport.parse(listOf(
            header,
            row("", "", "", "", "", "", "", "", "", "", ""),
            row("P-1", "Uno", "", "", "", "1", "2", "10", "0", "0", "no"),
        ))
        assertEquals(1, r.valid.size)
        assertEquals(0, r.invalid.size)
    }

    @Test fun `plantilla generada se puede releer con el propio parser`() {
        val bytes = ProductImport.templateBytes()
        val rows = Xlsx.readFirstSheet(bytes).map { it.map(String::trim) }
        // hoja 1 = Productos: encabezados + 2 ejemplos
        assertEquals("sku", rows[0][0])
        assertEquals("P-001", rows[1][0])
        val parsed = ProductImport.parse(rows)
        assertEquals(2, parsed.valid.size)
        assertEquals(0.10, parsed.valid[0].taxRate, 0.0001)
        assertEquals(true, parsed.valid[1].isService)
    }

    @Test fun `xlsx con sharedStrings se lee correctamente`() {
        // Simula un archivo editado en Excel: strings en sharedStrings.xml
        val shared = """<?xml version="1.0"?><sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><si><t>sku</t></si><si><t>nombre</t></si><si><t>X-9</t></si><si><t>Producto compartido</t></si></sst>"""
        val sheet = """<?xml version="1.0"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>
<row r="1"><c r="A1" t="s"><v>0</v></c><c r="B1" t="s"><v>1</v></c></row>
<row r="2"><c r="A2" t="s"><v>2</v></c><c r="B2" t="s"><v>3</v></c></row>
</sheetData></worksheet>"""
        val bytes = buildXlsx(shared, sheet)
        val rows = Xlsx.readFirstSheet(bytes)
        assertEquals("sku", rows[0][0])
        assertEquals("X-9", rows[1][0])
        assertEquals("Producto compartido", rows[1][1])
    }

    /** Construye un xlsx mínimo con sharedStrings para probar la lectura. */
    private fun buildXlsx(sharedXml: String, sheetXml: String): ByteArray {
        val bos = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(bos).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(java.util.zip.ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("[Content_Types].xml", """<?xml version="1.0"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/><Override PartName="/xl/sharedStrings.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"/></Types>""")
            put("_rels/.rels", """<?xml version="1.0"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            put("xl/workbook.xml", """<?xml version="1.0"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Hoja1" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            put("xl/_rels/workbook.xml.rels", """<?xml version="1.0"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/></Relationships>""")
            put("xl/sharedStrings.xml", sharedXml)
            put("xl/worksheets/sheet1.xml", sheetXml)
        }
        return bos.toByteArray()
    }

    @Test fun `archivo que no es xlsx lanza error claro`() {
        try {
            Xlsx.readFirstSheet("esto no es un zip".toByteArray())
            org.junit.Assert.fail("debió lanzar excepción")
        } catch (e: Exception) {
            assertTrue(e is IllegalArgumentException || e is java.util.zip.ZipException)
        }
    }
}
