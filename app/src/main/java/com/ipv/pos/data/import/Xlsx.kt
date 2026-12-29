package com.ipv.pos.data.import

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import java.io.ByteArrayInputStream

/**
 * Codec XLSX mínimo sin dependencias externas (Apache POI añadiría ~10 MB al APK).
 *
 * Un .xlsx es un ZIP con XML. Soportamos lo que la plantilla necesita:
 * - ESCRITURA: celdas de texto (inlineStr) y numéricas, varias hojas.
 * - LECTURA: inlineStr, sharedStrings (lo que genera Excel/LibreOffice al editar),
 *   números, booleanos y referencias de celda dispersas.
 *
 * Puro Kotlin + java.util.zip + javax.xml → testeable en JVM y funciona en Android.
 */
object Xlsx {

    // ---------- Modelo ----------

    sealed interface Cell {
        data class Text(val value: String) : Cell
        data class Number(val value: Double) : Cell
        data object Blank : Cell
    }

    data class Sheet(val name: String, val rows: List<List<Cell>>) {
        /** Atajo: todas las celdas como texto (números formateados sin separadores). */
        fun asStrings(): List<List<String>> = rows.map { row ->
            row.map { c ->
                when (c) {
                    is Cell.Text -> c.value
                    is Cell.Number -> if (c.value == c.value.toLong().toDouble())
                        c.value.toLong().toString() else c.value.toString()
                    Cell.Blank -> ""
                }
            }
        }
    }

    // ---------- Escritura ----------

    fun writeWorkbook(sheets: List<Sheet>): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val sheetFiles = sheets.mapIndexed { i, s -> "xl/worksheets/sheet${i + 1}.xml" to s }

            put("[Content_Types].xml", contentTypes(sheetFiles.map { it.first }))
            put("_rels/.rels", rootRels())
            put("xl/workbook.xml", workbookXml(sheets.map { it.name }))
            put("xl/_rels/workbook.xml.rels", workbookRels(sheetFiles.map { it.first }))
            sheetFiles.forEach { (file, sheet) -> put(file, worksheetXml(sheet)) }
        }
        return bos.toByteArray()
    }

    private fun esc(s: String) = s
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private fun colName(index0: Int): String {
        var n = index0 + 1
        val sb = StringBuilder()
        while (n > 0) { n--; sb.insert(0, 'A' + (n % 26)); n /= 26 }
        return sb.toString()
    }

    private fun contentTypes(sheetFiles: List<String>): String {
        val overrides = sheetFiles.joinToString("") {
            """<Override PartName="/$it" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
$overrides
</Types>"""
    }

    private fun rootRels() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbookXml(names: List<String>): String {
        val sheets = names.mapIndexed { i, n ->
            """<sheet name="${esc(n.take(31))}" sheetId="${i + 1}" r:id="rId${i + 1}"/>"""
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets>$sheets</sheets>
</workbook>"""
    }

    private fun workbookRels(sheetFiles: List<String>): String {
        val rels = sheetFiles.mapIndexed { i, f ->
            """<Relationship Id="rId${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="${f.removePrefix("xl/")}"/>"""
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">$rels
</Relationships>"""
    }

    private fun worksheetXml(sheet: Sheet): String {
        val rows = sheet.rows.mapIndexed { r, row ->
            val cells = row.mapIndexedNotNull { c, cell ->
                when (cell) {
                    Cell.Blank -> null
                    is Cell.Text -> """<c r="${colName(c)}${r + 1}" t="inlineStr"><is><t xml:space="preserve">${esc(cell.value)}</t></is></c>"""
                    is Cell.Number -> """<c r="${colName(c)}${r + 1}"><v>${cell.value}</v></c>"""
                }
            }.joinToString("")
            """<row r="${r + 1}">$cells</row>"""
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>$rows</sheetData></worksheet>"""
    }

    // ---------- Lectura ----------

    /**
     * Lee la PRIMERA hoja del libro como filas de texto.
     * Lanza IllegalArgumentException si el archivo no es un xlsx válido.
     */
    fun readFirstSheet(bytes: ByteArray): List<List<String>> = readSheet(bytes, null)

    /** Nombres de las hojas del libro (para plantillas multi-sección). */
    fun sheetNames(bytes: ByteArray): List<String> {
        val entries = unzip(bytes)
        val workbook = entries["xl/workbook.xml"] ?: return emptyList()
        val doc = parseXml(String(workbook, Charsets.UTF_8))
        val sheets = doc.getElementsByTagName("sheet")
        return (0 until sheets.length).map {
            (sheets.item(it) as Element).getAttribute("name")
        }
    }

    /**
     * Lee una hoja por nombre (null = primera). Devuelve filas de texto.
     * Lanza IllegalArgumentException si el archivo no es xlsx o la hoja no existe.
     */
    fun readSheet(bytes: ByteArray, sheetName: String?): List<List<String>> {
        val entries = unzip(bytes)
        require(entries.containsKey("xl/workbook.xml")) { "No es un archivo .xlsx válido" }

        val shared = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(String(it, Charsets.UTF_8)) }
            ?: emptyList()

        val sheetPath = resolveSheet(entries, sheetName)
            ?: throw IllegalArgumentException(
                if (sheetName != null) "La hoja '$sheetName' no existe en el archivo"
                else "El libro no contiene hojas")
        val sheetXml = entries[sheetPath]
            ?: throw IllegalArgumentException("Hoja '$sheetName' no encontrada en el paquete")

        return parseSheet(String(sheetXml, Charsets.UTF_8), shared)
    }

    private fun unzip(bytes: ByteArray): HashMap<String, ByteArray> {
        val entries = HashMap<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var e: ZipEntry?
            while (zip.nextEntry.also { e = it } != null) {
                entries[e!!.name] = zip.readBytes()
            }
        }
        return entries
    }

    /** Resuelve nombre de hoja → ruta interna; null = primera hoja. */
    private fun resolveSheet(entries: Map<String, ByteArray>, sheetName: String?): String? {
        val workbook = entries["xl/workbook.xml"] ?: return null
        val doc = parseXml(String(workbook, Charsets.UTF_8))
        val sheetNodes = doc.getElementsByTagName("sheet")
        var chosen: Element? = null
        for (i in 0 until sheetNodes.length) {
            val el = sheetNodes.item(i) as Element
            if (sheetName == null || el.getAttribute("name").equals(sheetName, ignoreCase = true)) {
                chosen = el; break
            }
        }
        chosen ?: return null
        val rid = chosen.getAttributeNS(
            "http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id")
            .ifEmpty { chosen.getAttribute("r:id") }
        val relsXml = entries["xl/_rels/workbook.xml.rels"] ?: return null
        val rels = parseXml(String(relsXml, Charsets.UTF_8))
        val rel = (0 until rels.getElementsByTagName("Relationship").length)
            .map { rels.getElementsByTagName("Relationship").item(it) as Element }
            .firstOrNull { it.getAttribute("Id") == rid } ?: return null
        val target = rel.getAttribute("Target")           // p.ej. "worksheets/sheet1.xml"
        return if (target.startsWith("xl/")) target else "xl/$target"
    }

    private fun parseSharedStrings(xml: String): List<String> {
        val doc = parseXml(xml)
        val out = mutableListOf<String>()
        val sis = doc.getElementsByTagName("si")
        for (i in 0 until sis.length) {
            val si = sis.item(i) as Element
            val sb = StringBuilder()
            val texts = si.getElementsByTagName("t")
            for (j in 0 until texts.length) sb.append(texts.item(j).textContent)
            out.add(sb.toString())
        }
        return out
    }

    private fun parseSheet(xml: String, shared: List<String>): List<List<String>> {
        val doc = parseXml(xml)
        val rows = mutableListOf<List<String>>()
        val rowNodes = doc.getElementsByTagName("row")
        for (i in 0 until rowNodes.length) {
            val rowEl = rowNodes.item(i) as Element
            val cells = mutableListOf<Pair<Int, String>>()
            val cellNodes = rowEl.getElementsByTagName("c")
            var seq = 0
            for (j in 0 until cellNodes.length) {
                val c = cellNodes.item(j) as Element
                val ref = c.getAttribute("r")               // p.ej. "B3"
                val col = if (ref.isNotEmpty()) colIndex(ref.filter { it.isLetter() }) else seq
                seq = col + 1
                val t = c.getAttribute("t")
                val value = when (t) {
                    "s" -> c.getElementsByTagName("v").item(0)?.textContent?.toIntOrNull()
                        ?.let { shared.getOrNull(it) } ?: ""
                    "inlineStr" -> {
                        val ts = c.getElementsByTagName("t")
                        buildString { for (k in 0 until ts.length) append(ts.item(k).textContent) }
                    }
                    "b" -> if (c.getElementsByTagName("v").item(0)?.textContent == "1") "VERDADERO" else "FALSO"
                    "str" -> c.getElementsByTagName("v").item(0)?.textContent ?: ""
                    else -> c.getElementsByTagName("v").item(0)?.textContent ?: ""
                }
                cells.add(col to value)
            }
            val maxCol = cells.maxOfOrNull { it.first } ?: -1
            val row = MutableList(maxCol + 1) { "" }
            for ((col, v) in cells) row[col] = v.trim()
            rows.add(row)
        }
        return rows
    }

    /** "A"→0, "B"→1, "AA"→26 … */
    private fun colIndex(letters: String): Int {
        var n = 0
        for (ch in letters.uppercase()) n = n * 26 + (ch - 'A' + 1)
        return n - 1
    }

    private fun parseXml(xml: String): org.w3c.dom.Document {
        val f = DocumentBuilderFactory.newInstance()
        f.isNamespaceAware = true
        // Endurecer: la plantilla la genera el usuario; sin entidades externas ni DTD.
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        f.setFeature("http://xml.org/sax/features/external-general-entities", false)
        f.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        f.isXIncludeAware = false
        f.isExpandEntityReferences = false
        return f.newDocumentBuilder().parse(InputSource(StringReader(xml)))
    }
}
