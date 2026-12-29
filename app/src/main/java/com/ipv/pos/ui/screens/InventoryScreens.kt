package com.ipv.pos.ui.screens

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.db.ProductEntity
import com.ipv.pos.data.db.StockMovementEntity
import com.ipv.pos.data.repo.ProductRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InventoryViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph

    var products by mutableStateOf<List<ProductRepository.ProductWithStock>>(emptyList())
        private set
    var searchQuery by mutableStateOf("")
    var errorMessage by mutableStateOf<String?>(null)

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            graph.productRepository.observeProductsWithStock().collectLatest { list ->
                products = list
            }
        }
    }

    val filteredProducts: List<ProductRepository.ProductWithStock>
        get() {
            if (searchQuery.isBlank()) return products
            val q = searchQuery.trim().lowercase()
            return products.filter {
                it.product.name.lowercase().contains(q) ||
                it.product.sku.lowercase().contains(q) ||
                (it.product.barcode != null && it.product.barcode.lowercase().contains(q))
            }
        }

    fun adjustStock(productId: String, delta: Double, reason: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val user = graph.sessionUser.value
            val userId = user?.id ?: "system"
            graph.productRepository.addStockMovement(userId, productId, "ADJUSTMENT", delta, null, reason.ifBlank { "Ajuste manual de inventario" })
                .onSuccess { loadProducts(); onDone() }
                .onFailure { errorMessage = it.message }
        }
    }

    fun deleteProduct(productId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val user = graph.sessionUser.value
            val userId = user?.id ?: "system"
            graph.productRepository.deleteProduct(userId, productId)
                .onSuccess { loadProducts(); onDone() }
                .onFailure { errorMessage = it.message }
        }
    }
}

class ProductEditViewModel(app: Application, private val productId: String?) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph

    var sku by mutableStateOf("")
    var barcode by mutableStateOf("")
    var name by mutableStateOf("")
    var unit by mutableStateOf("und")
    var costPrice by mutableStateOf("0.0")
    var salePrice by mutableStateOf("0.0")
    var minStock by mutableStateOf("0.0")
    var maxStock by mutableStateOf("9999.0")
    var initialStock by mutableStateOf("0.0")
    var errorMessage by mutableStateOf<String?>(null)
    var isSaved by mutableStateOf(false)

    init {
        if (productId != null) {
            viewModelScope.launch {
                graph.productRepository.getProduct(productId)?.let { p ->
                    sku = p.sku
                    barcode = p.barcode ?: ""
                    name = p.name
                    unit = p.unit
                    costPrice = p.cost_price.toString()
                    salePrice = p.sale_price.toString()
                    minStock = p.min_stock.toString()
                    maxStock = p.max_stock.toString()
                }
            }
        }
    }

    fun save(onSuccess: () -> Unit) {
        viewModelScope.launch {
            errorMessage = null
            if (sku.isBlank() || name.isBlank()) {
                errorMessage = "SKU y Nombre son obligatorios"
                return@launch
            }
            val cost = costPrice.toDoubleOrNull() ?: 0.0
            val price = salePrice.toDoubleOrNull() ?: 0.0
            val min = minStock.toDoubleOrNull() ?: 0.0
            val max = maxStock.toDoubleOrNull() ?: 9999.0
            val stock = initialStock.toDoubleOrNull()

            val user = graph.sessionUser.value
            val userId = user?.id ?: "system"

            graph.productRepository.saveProduct(
                userId = userId,
                id = productId,
                sku = sku,
                barcode = barcode,
                name = name,
                categoryId = null,
                unit = unit,
                costPrice = cost,
                salePrice = price,
                taxRate = 0.10,
                minStock = min,
                maxStock = max,
                isService = 0,
                initialStock = stock
            ).onSuccess {
                isSaved = true
                onSuccess()
            }.onFailure {
                errorMessage = it.message ?: "Error al guardar el producto"
            }
        }
    }
}

class StockMoveViewModel(app: Application, private val productId: String) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph

    var product by mutableStateOf<ProductEntity?>(null)
        private set
    var movements by mutableStateOf<List<StockMovementEntity>>(emptyList())
        private set
    var errorMessage by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            product = graph.productRepository.getProduct(productId)
            graph.db.catalogDao().observeStockMovements(productId).collectLatest { list ->
                movements = list
            }
        }
    }

    fun addMovement(type: String, qtyStr: String, costStr: String?, reason: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            errorMessage = null
            val qty = qtyStr.toDoubleOrNull()
            if (qty == null || qty == 0.0) {
                errorMessage = "Cantidad inválida"
                return@launch
            }
            val cost = costStr?.toDoubleOrNull()
            val user = graph.sessionUser.value
            val userId = user?.id ?: "system"

            graph.productRepository.addStockMovement(userId, productId, type, qty, cost, reason)
                .onSuccess { onDone() }
                .onFailure { errorMessage = it.message }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onBack: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (String) -> Unit,
    onViewKardex: (String) -> Unit,
    vm: InventoryViewModel = viewModel(factory = IpvVmFactory.factory)
) {
    var selectedProductForStock by remember { mutableStateOf<ProductRepository.ProductWithStock?>(null) }
    var adjustmentQty by remember { mutableStateOf("") }
    var adjustmentReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario y Catálogo") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                },
                actions = {
                    val localContext = androidx.compose.ui.platform.LocalContext.current
                    OutlinedButton(
                        onClick = {
                            val converted = vm.products.map { com.ipv.pos.data.db.ProductWithStockEntity(it.product, it.stock) }
                            val file = com.ipv.pos.data.repo.PdfReportGenerator.generateInventoryPdf(localContext, converted)
                            com.ipv.pos.data.repo.PdfReportGenerator.sharePdf(localContext, file)
                        },
                        modifier = Modifier.padding(end = 4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("📥 PDF")
                    }
                    Button(
                        onClick = onAddProduct,
                        modifier = Modifier.padding(end = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("＋ Nuevo")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = vm.searchQuery,
                onValueChange = { vm.searchQuery = it },
                label = { Text("Buscar por nombre, SKU o código de barras") },
                leadingIcon = { Text("🔍") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            vm.errorMessage?.let {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(it, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }

            if (vm.filteredProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📦", style = MaterialTheme.typography.displayMedium)
                        Text("No se encontraron productos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Agrega nuevos productos o ajusta tu búsqueda.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(vm.filteredProducts, key = { it.product.id }) { item ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditProduct(item.product.id) },
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.product.name, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                        Text("SKU: ${item.product.sku} | Barcode: ${item.product.barcode ?: "N/D"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "\$${String.format(java.util.Locale.getDefault(), "%.2f", item.product.sale_price)}",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        val isLow = item.stock <= item.product.min_stock
                                        val isExceeded = item.stock > item.product.max_stock
                                        val statusColor = when {
                                            isLow -> MaterialTheme.colorScheme.error
                                            isExceeded -> MaterialTheme.colorScheme.secondary
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                        Text(
                                            "Stock: ${item.stock} ${item.product.unit}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = statusColor,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                        )
                                        Text(
                                            "Mín: ${item.product.min_stock} | Máx: ${item.product.max_stock}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(
                                            onClick = { selectedProductForStock = item },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("± Stock")
                                        }
                                        TextButton(onClick = { onViewKardex(item.product.id) }) {
                                            Text("Kardex")
                                        }
                                        TextButton(onClick = { vm.deleteProduct(item.product.id) { vm.loadProducts() } }) {
                                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Stock Adjustment Dialog
        selectedProductForStock?.let { prod ->
            AlertDialog(
                onDismissRequest = { selectedProductForStock = null },
                title = { Text("Ajustar Stock: ${prod.product.name}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Stock actual: ${prod.stock} ${prod.product.unit} (Máx: ${prod.product.max_stock})", style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = adjustmentQty,
                            onValueChange = { adjustmentQty = it },
                            label = { Text("Cantidad a sumar/restar (ej: 10 o -5)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = adjustmentReason,
                            onValueChange = { adjustmentReason = it },
                            label = { Text("Motivo del ajuste") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val delta = adjustmentQty.toDoubleOrNull() ?: 0.0
                        if (delta != 0.0) {
                            vm.adjustStock(prod.product.id, delta, adjustmentReason) {
                                selectedProductForStock = null
                                adjustmentQty = ""
                                adjustmentReason = ""
                            }
                        }
                    }) {
                        Text("Aplicar Ajuste")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedProductForStock = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(
    productId: String?,
    onBack: () -> Unit,
) {
    val factory = remember(productId) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = IpvAppHolder.app as Application
                return ProductEditViewModel(app, productId) as T
            }
        }
    }
    val vm: ProductEditViewModel = viewModel(factory = factory)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (productId == null) "Nuevo Producto" else "Editar Producto") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = vm.sku, onValueChange = { vm.sku = it }, label = { Text("SKU *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = vm.barcode, onValueChange = { vm.barcode = it }, label = { Text("Código de barras") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = vm.name, onValueChange = { vm.name = it }, label = { Text("Nombre del producto *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = vm.unit, onValueChange = { vm.unit = it }, label = { Text("Unidad (und, kg, lt)") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vm.costPrice,
                    onValueChange = { vm.costPrice = it },
                    label = { Text("Costo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vm.salePrice,
                    onValueChange = { vm.salePrice = it },
                    label = { Text("Precio de Venta") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vm.minStock,
                    onValueChange = { vm.minStock = it },
                    label = { Text("Stock Mínimo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vm.maxStock,
                    onValueChange = { vm.maxStock = it },
                    label = { Text("Stock Máximo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            if (productId == null) {
                OutlinedTextField(
                    value = vm.initialStock,
                    onValueChange = { vm.initialStock = it },
                    label = { Text("Stock Inicial") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            vm.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { vm.save(onBack) },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Guardar Producto")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockMoveScreen(
    productId: String,
    onBack: () -> Unit,
) {
    val factory = remember(productId) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = IpvAppHolder.app as Application
                return StockMoveViewModel(app, productId) as T
            }
        }
    }
    val vm: StockMoveViewModel = viewModel(factory = factory)
    var showDialog by remember { mutableStateOf(false) }
    var moveType by remember { mutableStateOf("PURCHASE") }
    var quantityStr by remember { mutableStateOf("") }
    var costStr by remember { mutableStateOf("") }
    var reasonStr by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kardex / Movimientos: ${vm.product?.name ?: ""}") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                },
                actions = {
                    Button(onClick = { showDialog = true }, modifier = Modifier.padding(end = 8.dp)) {
                        Text("+ Movimiento")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            vm.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(vm.movements) { mov ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tipo: ${mov.type}", style = MaterialTheme.typography.titleMedium)
                                Text("Cant: ${mov.quantity}", style = MaterialTheme.typography.titleMedium, color = if (mov.quantity > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            }
                            Text("Razón: ${mov.reason ?: "Sin razón"} | Costo unitario: \$${mov.unit_cost ?: 0.0}", style = MaterialTheme.typography.bodyMedium)
                            Text("Fecha: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(mov.occurred_at))}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Registrar Movimiento de Stock") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = moveType, onValueChange = { moveType = it }, label = { Text("Tipo (PURCHASE, ADJUSTMENT, RETURN)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = quantityStr, onValueChange = { quantityStr = it }, label = { Text("Cantidad (+/-)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("Costo unitario (opcional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = reasonStr, onValueChange = { reasonStr = it }, label = { Text("Razón / Nota") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        vm.addMovement(moveType, quantityStr, costStr, reasonStr) {
                            showDialog = false
                            quantityStr = ""
                            costStr = ""
                            reasonStr = ""
                        }
                    }) {
                        Text("Registrar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
