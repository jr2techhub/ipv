package com.ipv.pos.data.repo

import com.ipv.pos.data.db.IpvDatabase
import com.ipv.pos.data.db.PaymentEntity
import com.ipv.pos.data.db.SaleEntity
import com.ipv.pos.data.db.SaleItemEntity
import com.ipv.pos.data.db.StockMovementEntity
import com.ipv.pos.domain.CartLine
import com.ipv.pos.domain.CartRules
import com.ipv.pos.domain.CheckoutError
import com.ipv.pos.domain.Currency
import com.ipv.pos.domain.PaymentMethod
import com.ipv.pos.domain.SaleStatus
import com.ipv.pos.domain.StockMovementType
import com.ipv.pos.domain.Uuidv7
import com.ipv.pos.domain.lineTotal
import com.ipv.pos.domain.taxOf
import com.ipv.pos.domain.toDecimal
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Registro de ventas del POS (Sprint 2).
 *
 * Una venta COMPLETED se persiste en UNA transacción Room (arquitectura §7):
 * sale + sale_items + payment + stock_movements (SALE, cantidad negativa) +
 * entradas de outbox + auditoría. Si algo falla, no queda nada a medias.
 *
 * El stock NO se guarda como valor absoluto: se deriva de SUM(stock_movements).
 */
class SaleRepository(
    private val db: IpvDatabase,
    private val outbox: OutboxWriter,
    private val audit: AuditWriter,
    private val settings: SettingsRepository,
) {
    private val sales get() = db.salesDao()
    private val catalog get() = db.catalogDao()

    /**
     * Completa una venta en efectivo (CUP por defecto). Devuelve la venta persistida
     * o un error de negocio (stock insuficiente, descuentos inválidos, carrito vacío).
     */
    suspend fun completeSale(
        userId: String,
        lines: List<CartLine>,
        paymentMethod: PaymentMethod = PaymentMethod.CASH_CUP,
        exchangeRate: BigDecimal? = null,
    ): Result<SaleEntity> {
        if (lines.isEmpty()) return Result.failure(IllegalStateException("El carrito está vacío"))

        val license = settings.licenseState()
        val trialSecurity = com.ipv.pos.domain.TrialSecurity(db)
        val trialStatus = trialSecurity.checkTrialStatus(System.currentTimeMillis(), license.tier == com.ipv.pos.domain.LicenseTier.PREMIUM)
        if (trialStatus is com.ipv.pos.domain.TrialStatus.TrialExpired) {
            return Result.failure(IllegalStateException("PERIODO DE PRUEBA FINALIZADO (14 días). Ingrese una licencia oficial válida en Ajustes / Respaldo y Licencia para continuar vendiendo."))
        }
        if (trialStatus is com.ipv.pos.domain.TrialStatus.ClockTampered) {
            return Result.failure(IllegalStateException("ERROR DE SEGURIDAD: Manipulación del reloj del sistema detectada."))
        }

        // Pagos en moneda extranjera requieren tipo de cambio manual (ADR-001 §1.4).
        val payCurrency = paymentMethod.currencyDefault
        if (payCurrency != Currency.CUP && (exchangeRate == null || exchangeRate <= BigDecimal.ZERO)) {
            return Result.failure(IllegalStateException("Tipo de cambio requerido para ${payCurrency.code}"))
        }

        // Validaciones de dominio ANTES de tocar la BD (no hay nada que revertir).
        CartRules.validateLineDiscounts(lines)?.let { err ->
            return Result.failure(IllegalStateException(err.toMessage()))
        }
        val allowNegative = settings.get<Boolean>("allow_negative_stock") { it.toBooleanStrictOrNull() } ?: false
        // Stock se consulta una vez por producto (suspend) y se pasa como mapa a la regla pura.
        val stockByProduct = HashMap<String, BigDecimal>()
        for (line in lines) {
            if (line.isService || stockByProduct.containsKey(line.productId)) continue
            stockByProduct[line.productId] = BigDecimal.valueOf(catalog.stockOf(line.productId))
        }
        val stockOf: (String) -> BigDecimal? = { productId -> stockByProduct[productId] }
        CartRules.aggregatedStockViolation(lines, stockOf, allowNegative)?.let { err ->
            return Result.failure(IllegalStateException(err.toMessage()))
        }

        val totals = CartRules.computeTotals(lines, BigDecimal.ZERO)
        val now = System.currentTimeMillis()
        val saleId = Uuidv7.new(now)

        return outbox.withTransaction {
            val sale = SaleEntity(
                id = saleId,
                customer_id = null,
                user_id = userId,
                subtotal = totals.subtotal.toDecimal().toDouble(),
                discount = totals.discountTotal.toDecimal().toDouble(),
                tax_total = totals.taxTotal.toDecimal().toDouble(),
                total = totals.total.toDecimal().toDouble(),
                payment_method = paymentMethod.name,
                status = SaleStatus.COMPLETED.name,
                sold_at = now,
                created_at = now,
                updated_at = now,
            )
            sales.insertSale(sale)
            outbox.enqueueMap("sales", saleId, OutboxWriter.Op.INSERT,
                "id" to saleId, "user_id" to userId, "total" to sale.total,
                "payment_method" to paymentMethod.name, "status" to sale.status,
                "sold_at" to now)

            for (line in lines) {
                val lineTotalCents = lineTotal(line.unitPrice, line.quantity)
                val taxableBase = lineTotalCents - line.lineDiscountCents
                val taxCents = taxOf(taxableBase, line.taxRate)
                val itemId = Uuidv7.new(now)
                val item = SaleItemEntity(
                    id = itemId,
                    sale_id = saleId,
                    product_id = line.productId,
                    quantity = line.quantity.toDouble(),
                    unit_price = line.unitPrice.toDouble(),
                    discount = line.lineDiscountCents.toDecimal().toDouble(),
                    tax = taxCents.toDecimal().toDouble(),
                    created_at = now,
                    updated_at = now,
                )
                sales.insertSaleItem(item)
                outbox.enqueueMap("sale_items", itemId, OutboxWriter.Op.INSERT,
                    "id" to itemId, "sale_id" to saleId, "product_id" to line.productId,
                    "quantity" to item.quantity, "unit_price" to item.unit_price,
                    "discount" to item.discount, "tax" to item.tax, "created_at" to now)
            }

            val paymentId = Uuidv7.new(now)
            // Monto del pago en la moneda del método; para MLC/USD se convierte desde CUP.
            val (payAmount, payRate) = if (payCurrency == Currency.CUP) {
                totals.total.toDecimal().toDouble() to null
            } else {
                val rate = exchangeRate!! // validado arriba
                val foreign = totals.total.toDecimal()
                    .divide(rate, 2, RoundingMode.HALF_UP)
                foreign.toDouble() to rate.toDouble()
            }
            val payment = PaymentEntity(
                id = paymentId,
                sale_id = saleId,
                method = paymentMethod.name,
                amount = payAmount,
                currency = payCurrency.code,
                exchange_rate = payRate,
                created_at = now,
                updated_at = now,
            )
            sales.insertPayment(payment)
            outbox.enqueueMap("payments", paymentId, OutboxWriter.Op.INSERT,
                "id" to paymentId, "sale_id" to saleId, "method" to paymentMethod.name,
                "amount" to payment.amount, "currency" to payment.currency,
                "exchange_rate" to payment.exchange_rate, "created_at" to now)

            // Stock: movimiento SALE con cantidad negativa (append-only).
            for (line in lines) {
                if (line.isService) continue
                val mvId = Uuidv7.new(now)
                val qty = -line.quantity.toDouble()
                catalog.insertStockMovement(StockMovementEntity(
                    id = mvId,
                    product_id = line.productId,
                    type = StockMovementType.SALE.name,
                    quantity = qty,
                    reference_id = saleId,
                    user_id = userId,
                    occurred_at = now,
                    created_at = now,
                    updated_at = now,
                ))
                outbox.enqueueMap("stock_movements", mvId, OutboxWriter.Op.INSERT,
                    "id" to mvId, "product_id" to line.productId,
                    "type" to StockMovementType.SALE.name, "quantity" to qty,
                    "reference_id" to saleId, "user_id" to userId, "occurred_at" to now)
            }

            audit.log(userId, AuditWriter.Action.SALE, "sales", saleId,
                after = AuditWriter.obj(
                    "total" to sale.total,
                    "items" to lines.size,
                    "payment_method" to paymentMethod.name,
                ))

            val invoiceId = Uuidv7.new(now)
            val folio = "INV-${System.currentTimeMillis().toString().takeLast(6)}"
            val invoice = com.ipv.pos.data.db.InvoiceEntity(
                id = invoiceId,
                folio = folio,
                customer_id = null,
                sale_id = saleId,
                issue_date = now,
                status = "ISSUED",
                created_at = now,
                updated_at = now,
            )
            db.invoiceDao().insertInvoice(invoice)
            outbox.enqueueMap("invoices", invoiceId, OutboxWriter.Op.INSERT,
                "id" to invoiceId, "folio" to folio, "sale_id" to saleId,
                "issue_date" to now, "status" to "ISSUED")

            for (line in lines) {
                val lineTotalCents = lineTotal(line.unitPrice, line.quantity)
                val taxableBase = lineTotalCents - line.lineDiscountCents
                val taxCents = taxOf(taxableBase, line.taxRate)
                val invItemId = Uuidv7.new(now)
                val invItem = com.ipv.pos.data.db.InvoiceItemEntity(
                    id = invItemId,
                    invoice_id = invoiceId,
                    product_id = line.productId,
                    description = line.productName,
                    quantity = line.quantity.toDouble(),
                    unit_price = line.unitPrice.toDouble(),
                    tax_rate = line.taxRate.toDouble(),
                    tax_amount = taxCents.toDecimal().toDouble(),
                    total = lineTotalCents.toDecimal().toDouble(),
                    created_at = now,
                    updated_at = now,
                )
                db.invoiceDao().insertInvoiceItem(invItem)
                outbox.enqueueMap("invoice_items", invItemId, OutboxWriter.Op.INSERT,
                    "id" to invItemId, "invoice_id" to invoiceId, "description" to line.productName,
                    "quantity" to invItem.quantity, "total" to invItem.total)
            }

            Result.success(sale)
        }
    }

    private fun CheckoutError.toMessage(): String = when (this) {
        is CheckoutError.EmptyCart -> "El carrito está vacío"
        is CheckoutError.InsufficientStock -> "Stock insuficiente para el producto"
        is CheckoutError.LineDiscountExceedsTotal -> "El descuento de una línea excede su total"
        is CheckoutError.PaymentsDoNotCoverTotal -> "Los pagos no cubren el total"
        is CheckoutError.DiscountExceedsRoleCap -> "Descuento supera el tope del rol"
        is CheckoutError.CreditRequiresCustomer -> "La venta a crédito requiere cliente"
        is CheckoutError.CreditLimitExceeded -> "Límite de crédito excedido"
        is CheckoutError.FreeTierNoCredit -> "El plan FREE no permite crédito"
        CheckoutError.NoSession -> "No hay sesión de caja abierta"
    }
}
