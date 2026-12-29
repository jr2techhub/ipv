package com.ipv.pos.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.ipv.pos.R
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.domain.CartLine
import com.ipv.pos.domain.CartRules
import com.ipv.pos.domain.PaymentMethod
import com.ipv.pos.domain.formatCup
import com.ipv.pos.domain.lineTotal
import com.ipv.pos.domain.toDecimal
import java.math.BigDecimal
import java.util.concurrent.Executors

/**
 * Pantalla de Punto de Venta (POS).
 *
 * Permite armar el carrito de tres formas:
 *  - Escanear código de barras en vivo (cámara).
 *  - Seleccionar desde la lista de productos.
 *  - Tomar/seleccionar una foto de un código de barras.
 *
 * Al cobrar, la venta se registra en una sola transacción Room (sale + items +
 * payment + stock_movements + outbox + auditoría).
 */
@Composable
fun PosScreen(
    vm: PosViewModel = viewModel(factory = IpvVmFactory.factory),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showScanner by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.onImagePicked(it) }
    }

    val totals = if (vm.cart.isNotEmpty()) {
        CartRules.computeTotals(vm.cart, BigDecimal.ZERO)
    } else null

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ---- Encabezado ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
            Text(stringResource(R.string.pos_title), style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = { vm.clearCart() }, enabled = vm.cart.isNotEmpty()) {
                Text(stringResource(R.string.pos_clear_cart))
            }
        }

        // ---- Acciones de agregado ----
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showScanner = true }) {
                Text(stringResource(R.string.pos_scan))
            }
            OutlinedButton(onClick = { showPicker = true }) {
                Text(stringResource(R.string.pos_list))
            }
            OutlinedButton(onClick = { pickImage.launch("image/*") }) {
                Text(stringResource(R.string.pos_image))
            }
        }

        // ---- Mensajes ----
        vm.message?.let { msg ->
            Text(
                msg,
                color = if (vm.messageIsError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        // ---- Carrito ----
        if (vm.cart.isEmpty()) {
            Text(
                stringResource(R.string.pos_empty_cart),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(vm.cart, key = { it.productId }) { line ->
                    CartLineRow(
                        line = line,
                        onMinus = { vm.updateQuantity(line.productId, -1) },
                        onPlus = { vm.updateQuantity(line.productId, +1) },
                        onRemove = { vm.removeLine(line.productId) },
                    )
                }
            }
        }

        // ---- Totales y cobro ----
        if (totals != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TotalRow(stringResource(R.string.pos_subtotal), formatCup(totals.subtotal))
                TotalRow(stringResource(R.string.pos_tax), formatCup(totals.taxTotal))
                TotalRow(
                    stringResource(R.string.pos_total),
                    formatCup(totals.total),
                    isTotal = true,
                )

                // Método de pago: por ahora solo efectivo CUP; MLC/USD y Transfermóvil
                // se incorporan con tipo de cambio / QR en el siguiente sprint.
                Text(stringResource(R.string.pos_payment_method), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethodButton(
                        label = stringResource(R.string.pos_pay_cup),
                        selected = vm.paymentMethod == PaymentMethod.CASH_CUP,
                        enabled = true,
                        onClick = { vm.selectPaymentMethod(PaymentMethod.CASH_CUP) },
                    )
                    PaymentMethodButton(
                        label = stringResource(R.string.pos_pay_mlc),
                        selected = vm.paymentMethod == PaymentMethod.CASH_MLC,
                        enabled = false,
                        onClick = {},
                    )
                    PaymentMethodButton(
                        label = stringResource(R.string.pos_pay_usd),
                        selected = vm.paymentMethod == PaymentMethod.CASH_USD,
                        enabled = false,
                        onClick = {},
                    )
                    PaymentMethodButton(
                        label = stringResource(R.string.pos_pay_transfer),
                        selected = vm.paymentMethod == PaymentMethod.TRANSFER_MOVIL,
                        enabled = true,
                        onClick = { vm.selectPaymentMethod(PaymentMethod.TRANSFER_MOVIL) },
                    )
                }

                // Transfermóvil: QR + tipo de cambio + confirmación manual del cajero.
                if (vm.paymentMethod == PaymentMethod.TRANSFER_MOVIL) {
                    TransferMobileSection(vm = vm, totalCup = totals.total.toDecimal())
                }

                Button(
                    onClick = { vm.completeSale() },
                    enabled = !vm.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (vm.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                    }
                    Text(stringResource(R.string.pos_checkout))
                }
            }
        }
    }

    // ---- Diálogos ----
    if (showScanner) {
        BarcodeScannerDialog(
            onDetected = { code ->
                vm.onBarcodeScanned(code)
                showScanner = false
            },
            onDismiss = { showScanner = false },
        )
    }

    if (showPicker) {
        ProductPickerDialog(
            products = vm.products,
            onSelect = { product ->
                vm.addProduct(product)
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun CartLineRow(
    line: CartLine,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onRemove: () -> Unit,
) {
    val lineTotalCents = lineTotal(line.unitPrice, line.quantity) - line.lineDiscountCents
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(line.productName, style = MaterialTheme.typography.titleSmall)
                Text(formatCup(lineTotalCents), style = MaterialTheme.typography.titleSmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onMinus) { Text("−") }
                    Text("${line.quantity.toPlainString()}", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onPlus) { Text("+") }
                }
                TextButton(onClick = onRemove) { Text(stringResource(R.string.pos_remove)) }
            }
        }
    }
}

@Composable
private fun PaymentMethodButton(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    if (selected) {
        Button(onClick = onClick, enabled = enabled) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, enabled = enabled) { Text(label) }
    }
}

/** Sección de Transfermóvil: tipo de cambio, monto MLC, QR y confirmación manual. */
@Composable
private fun TransferMobileSection(vm: PosViewModel, totalCup: BigDecimal) {
    val amountForeign = vm.transferAmountForeign(totalCup)
    val payload = amountForeign?.let { vm.transferQrPayload(it) }
    val qr = remember(payload) { payload?.let { qrBitmap(it) } }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextField(
            value = vm.exchangeRateInput,
            onValueChange = { vm.onExchangeRateChange(it) },
            label = { Text(stringResource(R.string.pos_exchange_rate)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (amountForeign != null) {
            Text(
                stringResource(R.string.pos_transfer_amount, amountForeign.toPlainString()),
                style = MaterialTheme.typography.titleMedium,
            )
        } else {
            Text(
                stringResource(R.string.pos_transfer_rate_invalid),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (qr != null) {
            Image(
                bitmap = qr.asImageBitmap(),
                contentDescription = stringResource(R.string.pos_transfer_qr),
                modifier = Modifier.height(200.dp),
            )
        }
        Text(
            stringResource(R.string.pos_transfer_manual_confirm),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** Genera un Bitmap QR a partir de un string (ZXing core, sin dependencias de UI). */
private fun qrBitmap(content: String, size: Int = 512): Bitmap? {
    return try {
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun TotalRow(label: String, value: String, isTotal: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            style = if (isTotal) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyMedium,
        )
        Text(
            value,
            style = if (isTotal) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyMedium,
        )
    }
}

// ---------- Selector de producto desde lista ----------

@Composable
private fun ProductPickerDialog(
    products: List<ProductEntity>,
    onSelect: (ProductEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(products, query) {
        if (query.isBlank()) products
        else products.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.sku.contains(query, ignoreCase = true) ||
                it.barcode?.contains(query, ignoreCase = true) == true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pos_list_title)) },
        text = {
            Column {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.pos_search_product)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(filtered, key = { it.id }) { product ->
                        TextButton(
                            onClick = { onSelect(product) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(product.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "${product.sku} · ${formatCup(com.ipv.pos.domain.Cents.fromDoubleSafe(product.sale_price))}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_back)) }
        },
    )
}

// ---------- Escáner de código de barras en vivo ----------

@Composable
private fun BarcodeScannerDialog(
    onDetected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.pos_scan_title), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_back)) }
                }

                if (!hasPermission) {
                    Text(
                        stringResource(R.string.pos_camera_permission_denied),
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    val executor = remember { Executors.newSingleThreadExecutor() }
                    DisposableEffect(Unit) {
                        onDispose { executor.shutdown() }
                    }
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        update = { previewView ->
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val imageAnalysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                val scanner = BarcodeScanning.getClient()
                                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage == null) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val image = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees,
                                    )
                                    scanner.process(image)
                                        .addOnSuccessListener { barcodes ->
                                            barcodes.firstOrNull()?.rawValue?.let { value ->
                                                // Volver al hilo principal para actualizar UI.
                                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                    onDetected(value)
                                                }
                                            }
                                        }
                                        .addOnFailureListener { }
                                        .addOnCompleteListener { imageProxy.close() }
                                }
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageAnalysis,
                                )
                            }, ContextCompat.getMainExecutor(context))
                        },
                    )
                }
            }
        }
    }
}
