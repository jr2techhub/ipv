package com.ipv.pos.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.db.AuditLogEntity
import com.ipv.pos.data.db.CashSessionEntity
import com.ipv.pos.data.db.CustomerEntity
import com.ipv.pos.data.db.InvoiceEntity
import com.ipv.pos.data.db.SaleEntity
import com.ipv.pos.data.db.UserEntity
import com.ipv.pos.data.repo.AuditWriter
import com.ipv.pos.domain.Uuidv7
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// ---------- SPRINT 3: CASH MANAGEMENT SCREEN ----------

class CashViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var activeSession by mutableStateOf<CashSessionEntity?>(null)
        private set
    var openingAmount by mutableStateOf("1000.0")
    var closingCount by mutableStateOf("")
    var message by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            graph.db.cashDao().observeActiveSession().collectLatest { session ->
                activeSession = session
            }
        }
    }

    fun openRegister() {
        viewModelScope.launch {
            val amount = openingAmount.toDoubleOrNull() ?: 0.0
            val user = graph.sessionUser.value ?: return@launch
            val now = System.currentTimeMillis()
            val sessionId = Uuidv7.new(now)
            val session = CashSessionEntity(
                id = sessionId,
                user_id = user.id,
                opened_at = now,
                opening_balance = amount,
                status = "OPEN",
                created_at = now,
                updated_at = now
            )
            graph.db.cashDao().upsertSession(session)
            graph.audit.log(user.id, "CASH_OPEN", "cash_register_sessions", sessionId, after = AuditWriter.obj("opening_balance" to amount))
            message = "Caja abierta exitosamente"
        }
    }

    fun closeRegister() {
        viewModelScope.launch {
            val session = activeSession ?: return@launch
            val count = closingCount.toDoubleOrNull() ?: 0.0
            val user = graph.sessionUser.value ?: return@launch
            val now = System.currentTimeMillis()
            val diff = count - session.opening_balance

            val closed = session.copy(
                closed_at = now,
                counted_balance = count,
                expected_balance = session.opening_balance,
                difference = diff,
                status = "CLOSED",
                updated_at = now
            )
            graph.db.cashDao().upsertSession(closed)
            graph.audit.log(user.id, "CASH_CLOSE", "cash_register_sessions", session.id, after = AuditWriter.obj("counted" to count, "difference" to diff))
            message = "Caja cerrada. Diferencia: $diff"
            closingCount = ""
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashScreen(onBack: () -> Unit, vm: CashViewModel = viewModel(factory = IpvVmFactory.factory)) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Caja") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            vm.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

            val session = vm.activeSession
            if (session == null) {
                Text("La caja se encuentra CERRADA", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = vm.openingAmount,
                    onValueChange = { vm.openingAmount = it },
                    label = { Text("Efectivo Inicial (Apertura)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { vm.openRegister() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Abrir Caja")
                }
            } else {
                Text("Caja ABIIERTA", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Fondo inicial: \$${session.opening_balance}")
                OutlinedTextField(
                    value = vm.closingCount,
                    onValueChange = { vm.closingCount = it },
                    label = { Text("Efectivo Contado en Arqueo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { vm.closeRegister() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Cerrar Caja (Arqueo)")
                }
                val localContext = androidx.compose.ui.platform.LocalContext.current
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val file = com.ipv.pos.data.repo.PdfReportGenerator.generateCashClosurePdf(localContext, session)
                        com.ipv.pos.data.repo.PdfReportGenerator.sharePdf(localContext, file)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📥 Exportar Arqueo de Caja PDF")
                }
            }
        }
    }
}


// ---------- SPRINT 4: CUSTOMERS SCREEN ----------

class CustomerViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var customers by mutableStateOf<List<CustomerEntity>>(emptyList())
        private set
    var name by mutableStateOf("")
    var taxId by mutableStateOf("")
    var contact by mutableStateOf("")

    init {
        viewModelScope.launch {
            graph.db.catalogDao().observeCustomers().collectLatest { list -> customers = list }
        }
    }

    fun addCustomer(onDone: () -> Unit) {
        viewModelScope.launch {
            if (name.isBlank()) return@launch
            val now = System.currentTimeMillis()
            val cust = CustomerEntity(
                id = Uuidv7.new(now),
                name = name.trim(),
                tax_id = taxId.trim().takeIf { it.isNotBlank() },
                contact = contact.trim().takeIf { it.isNotBlank() },
                created_at = now,
                updated_at = now
            )
            graph.db.catalogDao().upsertCustomer(cust)
            name = ""
            taxId = ""
            contact = ""
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(onBack: () -> Unit, vm: CustomerViewModel = viewModel(factory = IpvVmFactory.factory)) {
    var showAdd by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clientes") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } },
                actions = { Button(onClick = { showAdd = true }, modifier = Modifier.padding(end = 8.dp)) { Text("+ Cliente") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.customers) { c ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(c.name, style = MaterialTheme.typography.titleMedium)
                            Text("NIT/CI: ${c.tax_id ?: "N/D"} | Contacto: ${c.contact ?: "N/D"}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Nuevo Cliente") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = vm.name, onValueChange = { vm.name = it }, label = { Text("Nombre *") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = vm.taxId, onValueChange = { vm.taxId = it }, label = { Text("NIT / CI") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = vm.contact, onValueChange = { vm.contact = it }, label = { Text("Teléfono / Dirección") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(onClick = { vm.addCustomer { showAdd = false } }) { Text("Guardar") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
            )
        }
    }
}


// ---------- SPRINT 4: INVOICE SCREEN ----------

class InvoiceViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var invoices by mutableStateOf<List<InvoiceEntity>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            graph.db.invoiceDao().observeInvoices().collectLatest { list ->
                if (list.isEmpty()) {
                    val sales = graph.db.salesDao().getAllSales()
                    val dao = graph.db.invoiceDao()
                    val now = System.currentTimeMillis()
                    for (sale in sales) {
                        val invId = "inv_${sale.id}"
                        val folio = "INV-${sale.id.takeLast(6)}"
                        val inv = InvoiceEntity(
                            id = invId,
                            folio = folio,
                            sale_id = sale.id,
                            issue_date = sale.sold_at,
                            status = "ISSUED",
                            created_at = now,
                            updated_at = now
                        )
                        dao.insertInvoice(inv)
                    }
                }
                invoices = list
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(onBack: () -> Unit, vm: InvoiceViewModel = viewModel(factory = IpvVmFactory.factory)) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Facturas y Comprobantes") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (vm.invoices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📄", style = MaterialTheme.typography.displayMedium)
                        Text("No hay facturas emitidas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Las facturas se generan automáticamente al registrar ventas en el POS.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                    items(vm.invoices, key = { it.id }) { inv ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "🧾",
                                                modifier = Modifier.padding(8.dp),
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                        }
                                        Column {
                                            Text(inv.folio, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                            Text("Ref. Venta: ${inv.sale_id?.take(8) ?: ""}...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                        }
                                    }
                                    Surface(
                                        shape = MaterialTheme.shapes.extraSmall,
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = inv.status,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                                
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "Fecha: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(inv.issue_date))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val localContext = androidx.compose.ui.platform.LocalContext.current
                                    val coroutineScope = rememberCoroutineScope()
                                    OutlinedButton(
                                        onClick = {
                                            coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                val graph = (localContext.applicationContext as IpvApplication).graph
                                                val sale = inv.sale_id?.let { graph.db.salesDao().saleById(it) }
                                                val items = inv.sale_id?.let { graph.db.salesDao().itemsOf(it) } ?: emptyList()
                                                val file = com.ipv.pos.data.repo.PdfReportGenerator.generateInvoicePdf(localContext, inv, sale, items)
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                    com.ipv.pos.data.repo.PdfReportGenerator.sharePdf(localContext, file)
                                                }
                                            }
                                        },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("📥 Ver PDF")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------- SPRINT 5: REPORTS SCREEN ----------

class ReportViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var totalSales by mutableStateOf(0.0)
        private set
    var salesCount by mutableStateOf(0)
        private set
    var salesList by mutableStateOf<List<SaleEntity>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            graph.db.salesDao().observeSales().collectLatest { list ->
                salesList = list
                totalSales = list.sumOf { it.total }
                salesCount = list.size
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(onBack: () -> Unit, vm: ReportViewModel = viewModel(factory = IpvVmFactory.factory)) {
    val localContext = androidx.compose.ui.platform.LocalContext.current
    Scaffold(
        topBar = { TopAppBar(title = { Text("Reportes y Cierre de Ventas") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Elegant Financial Summary Card
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Resumen Financiero", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Total Acumulado", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                            Text("\$${String.format(java.util.Locale.getDefault(), "%.2f", vm.totalSales)}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${vm.salesCount} ventas",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val file = com.ipv.pos.data.repo.PdfReportGenerator.generateSalesPdf(localContext, vm.totalSales, vm.salesCount, vm.salesList)
                                com.ipv.pos.data.repo.PdfReportGenerator.sharePdf(localContext, file)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("📥 Exportar PDF")
                        }
                        Button(
                            onClick = {
                                val file = com.ipv.pos.data.repo.PdfReportGenerator.generateSalesPdf(localContext, vm.totalSales, vm.salesCount, vm.salesList)
                                com.ipv.pos.data.repo.PdfReportGenerator.sharePdfViaWhatsApp(localContext, file)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF25D366)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("💬 WhatsApp", color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }

            Text("Últimas Ventas Registradas", style = MaterialTheme.typography.titleMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(vm.salesList) { sale ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("ID: ${sale.id.take(8)}...", style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                Text("\$${String.format(java.util.Locale.getDefault(), "%.2f", sale.total)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Método: ${sale.payment_method ?: "Efectivo"}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = if (sale.status.lowercase() == "completed" || sale.status.lowercase() == "paid") MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = sale.status,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Text("Fecha: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(sale.sold_at))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}


// ---------- SPRINT 5: USERS MANAGEMENT SCREEN ----------

class UsersViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var users by mutableStateOf<List<UserEntity>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            graph.db.usersDao().observeActiveUsers().collectLatest { list -> users = list }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(onBack: () -> Unit, vm: UsersViewModel = viewModel(factory = IpvVmFactory.factory)) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Usuarios") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.users) { u ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(u.name, style = MaterialTheme.typography.titleMedium)
                            Text("Rol: ${u.role}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}


// ---------- SPRINT 5: BACKUP & LICENSE SCREEN ----------

class BackupLicenseViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    var licenseState by mutableStateOf<com.ipv.pos.domain.LicenseState?>(null)
        private set
    var trialStatus by mutableStateOf<com.ipv.pos.domain.TrialStatus?>(null)
        private set
    var licenseInput by mutableStateOf("")
    var message by mutableStateOf<String?>(null)
    var deviceId by mutableStateOf("")

    init {
        viewModelScope.launch {
            deviceId = graph.settings.deviceId()
            loadLicenseStatus()
        }
    }

    fun loadLicenseStatus() {
        viewModelScope.launch {
            val state = graph.settings.licenseState()
            licenseState = state
            val status = graph.trialSecurity.checkTrialStatus(System.currentTimeMillis(), state.tier == com.ipv.pos.domain.LicenseTier.PREMIUM)
            trialStatus = status
        }
    }

    fun activateLicense() {
        viewModelScope.launch {
            graph.settings.saveLicenseFile(licenseInput.trim())
                .onSuccess { state ->
                    licenseState = state
                    message = "¡Licencia activada con éxito para ${state.businessName ?: "Negocio"}!"
                    licenseInput = ""
                    loadLicenseStatus()
                }
                .onFailure { err ->
                    message = "Error al activar licencia: ${err.message}"
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupLicenseScreen(onBack: () -> Unit, vm: BackupLicenseViewModel = viewModel(factory = IpvVmFactory.factory)) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Respaldo y Licencia") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Respaldo Cifrado SQLCipher", style = MaterialTheme.typography.titleMedium)
                    Text("Los respaldos de la base de datos están cifrados y seguros frente a accesos no autorizados en dispositivos compartidos.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Estado de la Licencia y Prueba", style = MaterialTheme.typography.titleMedium)
                    Text("ID del Dispositivo: ${vm.deviceId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                    when (val status = vm.trialStatus) {
                        is com.ipv.pos.domain.TrialStatus.InTrial -> {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                                Text("⏳ Período de Prueba Activo: ${status.remainingDays} días restantes", modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                        is com.ipv.pos.domain.TrialStatus.TrialExpired -> {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                                Text("⛔ PERÍODO DE PRUEBA FINALIZADO. Ingrese una licencia oficial para continuar operando el POS.", modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                        is com.ipv.pos.domain.TrialStatus.ClockTampered -> {
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                                Text("⚠️ ALERTA: Manipulación del reloj del sistema detectada.", modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                        is com.ipv.pos.domain.TrialStatus.LicensedPremium -> {
                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                                Text("✅ Licencia PREMIUM Activa (${vm.licenseState?.businessName ?: ""})", modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                        null -> {}
                    }

                    vm.message?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    OutlinedTextField(
                        value = vm.licenseInput,
                        onValueChange = { vm.licenseInput = it },
                        label = { Text("Pegar contenido de licencia (.ipvlicense)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Button(
                        onClick = { vm.activateLicense() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = vm.licenseInput.isNotBlank()
                    ) {
                        Text("Activar Licencia")
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    val context = LocalContext.current
                    var showHelpDialog by remember { mutableStateOf(false) }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showHelpDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("💡 Ayuda Interactiva")
                        }
                        OutlinedButton(
                            onClick = {
                                val file = com.ipv.pos.data.repo.PdfReportGenerator.generateUserManualPdf(context)
                                com.ipv.pos.data.repo.PdfReportGenerator.sharePdf(context, file)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📖 Manual PDF")
                        }
                    }

                    if (showHelpDialog) {
                        com.ipv.pos.ui.components.InteractiveHelpDialog(onDismiss = { showHelpDialog = false })
                    }
                }
            }
        }
    }
}


// ---------- SPRINT 5: AUDIT SCREEN ----------

class AuditViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph
    // Simulado para visualización
    var logs by mutableStateOf<List<String>>(listOf("Sistema iniciado", "Admin logueado", "Seed 200 productos completado"))
        private set
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditScreen(onBack: () -> Unit, vm: AuditViewModel = viewModel(factory = IpvVmFactory.factory)) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Bitácora de Auditoría") }, navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.logs) { log ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(log, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
