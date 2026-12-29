package com.ipv.pos.data.repo

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ipv.pos.data.db.CashSessionEntity
import com.ipv.pos.data.db.InvoiceEntity
import com.ipv.pos.data.db.ProductWithStockEntity
import com.ipv.pos.data.db.SaleEntity
import com.ipv.pos.data.db.SaleItemEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {
    private val currencySymbol = "\u0024"

    fun generateSalesPdf(context: Context, totalSales: Double, salesCount: Int, sales: List<SaleEntity>): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = Color.DKGRAY
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val cardPaint = Paint().apply {
            color = Color.rgb(241, 245, 249)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            isAntiAlias = true
        }

        var y = 50f
        canvas.drawText("IPV POS — REPORTE DE VENTAS", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        canvas.drawText("Emitido el: ${dateFormat.format(Date())}", 50f, y, subtitlePaint)
        y += 30f

        // Financial Summary Card Background
        canvas.drawRoundRect(50f, y, 545f, y + 80f, 8f, 8f, cardPaint)
        y += 25f
        canvas.drawText("RESUMEN FINANCIERO", 70f, y, headerPaint)
        y += 22f
        canvas.drawText("• Total Acumulado: $currencySymbol${String.format(Locale.getDefault(), "%.2f", totalSales)}", 70f, y, paint)
        canvas.drawText("• Transacciones: $salesCount", 340f, y, paint)
        y += 45f

        canvas.drawText("DETALLE DE TRANSACCIONES (Últimas 25)", 50f, y, headerPaint)
        y += 15f

        // Table Header
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 20f
        val tableHeaderPaint = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = Color.rgb(71, 85, 105)
            isAntiAlias = true
        }
        canvas.drawText("ID VENTA", 50f, y, tableHeaderPaint)
        canvas.drawText("MÉTODO", 200f, y, tableHeaderPaint)
        canvas.drawText("ESTADO", 340f, y, tableHeaderPaint)
        canvas.drawText("TOTAL", 460f, y, tableHeaderPaint)
        y += 8f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 22f

        val rowPaint = Paint().apply {
            textSize = 11f
            color = Color.rgb(15, 23, 42)
            isAntiAlias = true
        }

        for (sale in sales.take(25)) {
            if (y > 780f) break
            canvas.drawText(sale.id.take(8), 50f, y, rowPaint)
            canvas.drawText(sale.payment_method ?: "Efectivo", 200f, y, rowPaint)
            canvas.drawText(sale.status, 340f, y, rowPaint)
            canvas.drawText("$currencySymbol${String.format(Locale.getDefault(), "%.2f", sale.total)}", 460f, y, rowPaint)
            y += 24f
        }

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "reporte_ventas_${System.currentTimeMillis()}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun generateCashClosurePdf(context: Context, session: CashSessionEntity): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = Color.DKGRAY
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val cardPaint = Paint().apply {
            color = Color.rgb(241, 245, 249)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            isAntiAlias = true
        }

        var y = 50f
        canvas.drawText("IPV POS — CIERRE DE CAJA (ARQUEO)", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        canvas.drawText("Emitido el: ${dateFormat.format(Date())}", 50f, y, subtitlePaint)
        y += 30f

        canvas.drawRoundRect(50f, y, 545f, y + 150f, 8f, 8f, cardPaint)
        y += 25f
        canvas.drawText("DETALLES DE LA SESIÓN DE CAJA", 70f, y, headerPaint)
        y += 25f
        canvas.drawText("• ID de Caja: ${session.id}", 70f, y, paint)
        y += 22f
        canvas.drawText("• Estado: ${session.status}", 70f, y, paint)
        y += 22f
        canvas.drawText("• Efectivo Inicial (Apertura): $currencySymbol${String.format(Locale.getDefault(), "%.2f", session.opening_balance)}", 70f, y, paint)
        y += 22f
        canvas.drawText("• Efectivo Contado (Arqueo): $currencySymbol${String.format(Locale.getDefault(), "%.2f", session.counted_balance ?: 0.0)}", 70f, y, paint)
        y += 22f
        val diff = session.difference ?: 0.0
        canvas.drawText("• Diferencia: $currencySymbol${String.format(Locale.getDefault(), "%.2f", diff)}", 70f, y, paint)

        y += 50f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 30f
        canvas.drawText("Firma del Cajero / Responsable: _______________________", 50f, y, paint)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "arqueo_caja_${System.currentTimeMillis()}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun generateInvoicePdf(context: Context, invoice: InvoiceEntity, sale: SaleEntity?, items: List<SaleItemEntity>): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = Color.DKGRAY
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            isAntiAlias = true
        }

        var y = 50f
        canvas.drawText("IPV POS — COMPROBANTE DE VENTA", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        canvas.drawText("Factura / Folio: ${invoice.folio}", 50f, y, headerPaint)
        y += 18f
        canvas.drawText("Fecha: ${dateFormat.format(Date(invoice.issue_date))}", 50f, y, subtitlePaint)
        y += 25f

        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 20f

        val tableHeaderPaint = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = Color.rgb(71, 85, 105)
            isAntiAlias = true
        }
        canvas.drawText("PRODUCTO ID", 50f, y, tableHeaderPaint)
        canvas.drawText("CANT.", 260f, y, tableHeaderPaint)
        canvas.drawText("P. UNIT", 350f, y, tableHeaderPaint)
        canvas.drawText("TOTAL", 460f, y, tableHeaderPaint)
        y += 8f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 22f

        val rowPaint = Paint().apply {
            textSize = 11f
            color = Color.rgb(15, 23, 42)
            isAntiAlias = true
        }

        for (item in items) {
            if (y > 700f) break
            canvas.drawText(item.product_id.take(10), 50f, y, rowPaint)
            canvas.drawText("${item.quantity}", 260f, y, rowPaint)
            canvas.drawText("$currencySymbol${String.format(Locale.getDefault(), "%.2f", item.unit_price)}", 350f, y, rowPaint)
            val itemTotal = item.quantity * item.unit_price - item.discount
            canvas.drawText("$currencySymbol${String.format(Locale.getDefault(), "%.2f", itemTotal)}", 460f, y, rowPaint)
            y += 22f
        }

        y += 10f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 25f

        sale?.let {
            canvas.drawText("Subtotal: $currencySymbol${String.format(Locale.getDefault(), "%.2f", it.subtotal)}", 350f, y, rowPaint)
            y += 20f
            canvas.drawText("Descuento: $currencySymbol${String.format(Locale.getDefault(), "%.2f", it.discount)}", 350f, y, rowPaint)
            y += 20f
            canvas.drawText("Impuestos (IVA): $currencySymbol${String.format(Locale.getDefault(), "%.2f", it.tax_total)}", 350f, y, rowPaint)
            y += 24f
            val totalPaint = Paint().apply {
                textSize = 14f
                isFakeBoldText = true
                color = Color.rgb(0, 102, 68)
                isAntiAlias = true
            }
            canvas.drawText("TOTAL: $currencySymbol${String.format(Locale.getDefault(), "%.2f", it.total)}", 350f, y, totalPaint)
        }

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "comprobante_${invoice.folio.replace("/", "_")}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun generateInventoryPdf(context: Context, products: List<ProductWithStockEntity>): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = Color.DKGRAY
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            isAntiAlias = true
        }

        var y = 50f
        canvas.drawText("IPV POS — REPORTE DE INVENTARIO", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        canvas.drawText("Emitido el: ${dateFormat.format(Date())}", 50f, y, subtitlePaint)
        y += 30f

        canvas.drawText("CATÁLOGO Y STOCK ACTUAL", 50f, y, headerPaint)
        y += 15f

        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 20f
        val tableHeaderPaint = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = Color.rgb(71, 85, 105)
            isAntiAlias = true
        }
        canvas.drawText("PRODUCTO", 50f, y, tableHeaderPaint)
        canvas.drawText("PRECIO", 280f, y, tableHeaderPaint)
        canvas.drawText("STOCK", 370f, y, tableHeaderPaint)
        canvas.drawText("VALOR", 460f, y, tableHeaderPaint)
        y += 8f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 22f

        val rowPaint = Paint().apply {
            textSize = 11f
            color = Color.rgb(15, 23, 42)
            isAntiAlias = true
        }

        for (item in products.take(25)) {
            if (y > 780f) break
            val name = if (item.product.name.length > 22) item.product.name.take(20) + "..." else item.product.name
            canvas.drawText(name, 50f, y, rowPaint)
            canvas.drawText("$currencySymbol${String.format(Locale.getDefault(), "%.2f", item.product.sale_price)}", 280f, y, rowPaint)
            canvas.drawText("${item.stock}", 370f, y, rowPaint)
            val valTotal = item.stock * item.product.sale_price
            canvas.drawText("$currencySymbol${String.format(Locale.getDefault(), "%.2f", valTotal)}", 460f, y, rowPaint)
            y += 24f
        }

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "reporte_inventario_${System.currentTimeMillis()}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun generateTaxReportPdf(
        context: Context,
        monthlyRevenue: Double,
        monthlyTax: Double,
        annualRevenue: Double,
        taxableBase: Double,
        annualTax: Double,
        advances: Double,
        balanceDue: Double
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = Color.DKGRAY
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            isAntiAlias = true
        }
        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
            isAntiAlias = true
        }

        var y = 50f
        canvas.drawText("IPV POS — REPORTE FISCAL Y TRIBUTOS ONAT", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        canvas.drawText("Emitido el: ${dateFormat.format(Date())}", 50f, y, subtitlePaint)
        y += 30f

        canvas.drawText("1. TRIBUTOS MENSUALES", 50f, y, headerPaint)
        y += 22f
        canvas.drawText("• Ingresos Brutos Mensuales: $currencySymbol${String.format(Locale.getDefault(), "%.2f", monthlyRevenue)}", 70f, y, paint)
        y += 20f
        canvas.drawText("• Total Tributos Mensuales a Pagar: $currencySymbol${String.format(Locale.getDefault(), "%.2f", monthlyTax)}", 70f, y, paint)
        y += 35f

        canvas.drawText("2. DECLARACIÓN JURADA ANUAL (DJ ONAT)", 50f, y, headerPaint)
        y += 22f
        canvas.drawText("• Ingresos Brutos Anuales: $currencySymbol${String.format(Locale.getDefault(), "%.2f", annualRevenue)}", 70f, y, paint)
        y += 20f
        canvas.drawText("• Base Imponible Neta: $currencySymbol${String.format(Locale.getDefault(), "%.2f", taxableBase)}", 70f, y, paint)
        y += 20f
        canvas.drawText("• Impuesto Anual Calculado: $currencySymbol${String.format(Locale.getDefault(), "%.2f", annualTax)}", 70f, y, paint)
        y += 20f
        canvas.drawText("• Menos Pagos a Cuenta: $currencySymbol${String.format(Locale.getDefault(), "%.2f", advances)}", 70f, y, paint)
        y += 22f
        canvas.drawText("• Saldo Final a Pagar (DJ): $currencySymbol${String.format(Locale.getDefault(), "%.2f", balanceDue)}", 70f, y, paint)

        y += 50f
        canvas.drawLine(50f, y, 545f, y, linePaint)
        y += 30f
        canvas.drawText("Firma del Contribuyente: ________________________________", 50f, y, paint)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "reporte_tributos_onat_${System.currentTimeMillis()}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun generateUserManualPdf(context: Context): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
            color = Color.rgb(0, 102, 68)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(30, 41, 59)
            isAntiAlias = true
        }
        val paint = Paint().apply {
            textSize = 11f
            color = Color.BLACK
            isAntiAlias = true
        }

        var y = 45f
        canvas.drawText("MANUAL DE USUARIO — IPV POS", 50f, y, titlePaint)
        y += 20f
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        canvas.drawText("Sistema Offline-First para MIPYMES y TCPs — ${dateFormat.format(Date())}", 50f, y, subtitlePaint)
        y += 25f

        val sections = listOf(
            "1. Inicio y Seguridad:" to "Al abrir la app por primera vez, crea el usuario ADMIN con PIN de 4 dígitos. La base de datos está cifrada con SQLCipher (segura en dispositivos compartidos).",
            "2. Ventas (POS):" to "Selecciona productos del catálogo, añade al carrito y procesa el cobro (Efectivo CUP, MLC, USD con tipo de cambio). La venta genera el ticket y descuenta stock automáticamente.",
            "3. Gestión de Caja:" to "Registra el efectivo inicial al abrir turno y realiza el arqueo al cerrar para comparar el efectivo esperado versus el contado con diferencia y reporte PDF.",
            "4. Inventario y Catálogo:" to "Administra productos, SKU, precios y stock mínimo/máximo. Realiza ajustes manuales y exporta el reporte de valoración en PDF.",
            "5. Tributos y DJ ONAT:" to "Calcula de forma independiente tus tributos mensuales (Ventas 10% + Desarrollo Local 1%) y proyecta tu Declaración Jurada Anual (DJ) sin depender de LiteERP.",
            "6. Licenciamiento Offline:" to "La app incluye 14 días de prueba. Para activar la versión completa, ingresa tu clave firmada (.ipvlicense) en Respaldo y Licencia."
        )

        for ((header, body) in sections) {
            canvas.drawText(header, 50f, y, subtitlePaint)
            y += 18f
            canvas.drawText(body, 50f, y, paint)
            y += 30f
        }

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "manual_usuario_ipv_pos.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        return file
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Compartir Reporte PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun sharePdfViaWhatsApp(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "📊 Reporte / Comprobante - IPV POS")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        var launched = false
        for (pkg in packages) {
            try {
                val whatsappIntent = Intent(intent).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(whatsappIntent)
                launched = true
                break
            } catch (_: Exception) {
                // Try next package
            }
        }

        if (!launched) {
            sharePdf(context, file)
        }
    }
}
