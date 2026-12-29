package com.ipv.pos.ui.screens

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.domain.CartLine
import com.ipv.pos.domain.Cents
import com.ipv.pos.domain.Currency
import com.ipv.pos.domain.PaymentMethod
import java.math.BigDecimal
import kotlinx.coroutines.launch

/**
 * ViewModel del Punto de Venta (POS).
 *
 * Tres formas de agregar productos al carrito:
 *  1. Escaneo en vivo del código de barras (CameraX + ML Kit).
 *  2. Selección desde la lista de productos.
 *  3. Foto/imagen de un código de barras (ML Kit sobre imagen estática).
 *
 * El carrito vive en memoria (Compose state) y se persiste como venta COMPLETED
 * al cobrar, en una sola transacción Room con outbox + auditoría.
 */
class PosViewModel(app: Application) : AndroidViewModel(app) {

    private val graph = (app as IpvApplication).graph

    var products by mutableStateOf<List<ProductEntity>>(emptyList())
        private set

    var cart by mutableStateOf<List<CartLine>>(emptyList())
        private set

    var isSaving by mutableStateOf(false)
        private set

    var paymentMethod by mutableStateOf(PaymentMethod.CASH_CUP)
        private set

    // Transfermóvil: tipo de cambio CUP→MLC y datos de la cuenta destino (settings).
    var exchangeRateInput by mutableStateOf("")
        private set
    private var transferCard = ""
    private var transferPhone = ""
    private var transferOperation = "PAGO"

    var message by mutableStateOf<String?>(null)
        private set
    var messageIsError by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            graph.db.catalogDao().observeProducts().collect { products = it }
        }
        viewModelScope.launch {
            transferCard = graph.settings.get("transfermovil_card") { it } ?: ""
            transferPhone = graph.settings.get("transfermovil_phone") { it } ?: ""
            transferOperation = graph.settings.get("transfermovil_operation") { it } ?: "PAGO"
            exchangeRateInput = graph.settings.get("exchange_rate_mlc") { it } ?: ""
        }
    }

    // ---------- Agregar productos ----------

    fun addProduct(product: ProductEntity) {
        val existing = cart.indexOfFirst { it.productId == product.id }
        if (existing >= 0) {
            val line = cart[existing]
            cart = cart.toMutableList().also {
                it[existing] = line.copy(quantity = line.quantity + BigDecimal.ONE)
            }
        } else {
            cart = cart + CartLine(
                productId = product.id,
                productName = product.name,
                quantity = BigDecimal.ONE,
                unitPrice = BigDecimal.valueOf(product.sale_price),
                taxRate = BigDecimal.valueOf(product.tax_rate),
                isService = product.is_service == 1,
                lineDiscountCents = Cents.ZERO,
            )
        }
        clearMessage()
    }

    /** Busca por código de barras y agrega el producto si existe. */
    fun addByBarcode(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val product = graph.db.catalogDao().productByBarcode(trimmed)
            if (product != null) {
                addProduct(product)
            } else {
                showMessage("No se encontró producto con código: $trimmed", isError = true)
            }
        }
    }

    /** Callback del escáner en vivo. */
    fun onBarcodeScanned(code: String) = addByBarcode(code)

    /** Procesa una imagen estática (foto de código de barras) con ML Kit. */
    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            val image = runCatching { InputImage.fromFilePath(getApplication(), uri) }
                .getOrElse {
                    showMessage("No se pudo leer la imagen", isError = true)
                    return@launch
                }
            BarcodeScanning.getClient().process(image)
                .addOnSuccessListener { barcodes ->
                    val value = barcodes.firstOrNull()?.rawValue
                    if (value.isNullOrBlank()) {
                        showMessage("No se encontró código de barras en la imagen", isError = true)
                    } else {
                        addByBarcode(value)
                    }
                }
                .addOnFailureListener {
                    showMessage("Error al analizar la imagen", isError = true)
                }
        }
    }

    // ---------- Carrito ----------

    fun updateQuantity(productId: String, delta: Int) {
        val idx = cart.indexOfFirst { it.productId == productId }
        if (idx < 0) return
        val line = cart[idx]
        val newQty = line.quantity + BigDecimal.valueOf(delta.toLong())
        cart = if (newQty <= BigDecimal.ZERO) {
            cart.toMutableList().also { it.removeAt(idx) }
        } else {
            cart.toMutableList().also { it[idx] = line.copy(quantity = newQty) }
        }
    }

    fun removeLine(productId: String) {
        cart = cart.filterNot { it.productId == productId }
    }

    fun clearCart() {
        cart = emptyList()
        clearMessage()
    }

    // ---------- Cobro ----------

    fun selectPaymentMethod(method: PaymentMethod) {
        paymentMethod = method
        clearMessage()
    }

    fun onExchangeRateChange(value: String) {
        exchangeRateInput = value
        clearMessage()
    }

    /** Monto en MLC equivalente al total CUP, según el tipo de cambio ingresado. */
    fun transferAmountForeign(totalCup: BigDecimal): BigDecimal? {
        val rate = exchangeRateInput.replace(',', '.').toBigDecimalOrNull() ?: return null
        if (rate <= BigDecimal.ZERO) return null
        return totalCup.divide(rate, 2, java.math.RoundingMode.HALF_UP)
    }

    /** Payload del QR Transfermóvil: TRANSFERMOVIL_ETECSA,<operación>,<tarjeta>,<teléfono>,<monto>. */
    fun transferQrPayload(amountForeign: BigDecimal): String {
        val amountStr = amountForeign.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()
        return "TRANSFERMOVIL_ETECSA,$transferOperation,$transferCard,$transferPhone,$amountStr"
    }

    fun completeSale() {
        if (cart.isEmpty()) {
            showMessage("El carrito está vacío", isError = true)
            return
        }
        val userId = graph.sessionUser.value?.id
        if (userId == null) {
            showMessage("Sesión no válida", isError = true)
            return
        }
        isSaving = true
        clearMessage()
        val rate = if (paymentMethod.currencyDefault != Currency.CUP) {
            exchangeRateInput.replace(',', '.').toBigDecimalOrNull()
                ?.takeIf { it > BigDecimal.ZERO }
        } else null
        if (paymentMethod.currencyDefault != Currency.CUP && rate == null) {
            isSaving = false
            showMessage("Tipo de cambio requerido para ${paymentMethod.currencyDefault.code}", isError = true)
            return
        }
        viewModelScope.launch {
            graph.saleRepository.completeSale(userId, cart, paymentMethod, rate)
                .onSuccess {
                    cart = emptyList()
                    showMessage("Venta registrada correctamente")
                }
                .onFailure { e ->
                    showMessage(e.message ?: "No se pudo registrar la venta", isError = true)
                }
            isSaving = false
        }
    }

    // ---------- Mensajes ----------

    fun clearMessage() {
        message = null
        messageIsError = false
    }

    private fun showMessage(text: String, isError: Boolean = false) {
        message = text
        messageIsError = isError
    }
}
