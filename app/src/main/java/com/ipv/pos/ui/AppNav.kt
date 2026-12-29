package com.ipv.pos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ipv.pos.data.sync.SyncWorker
import com.ipv.pos.ui.components.GestureHintCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ipv.pos.IpvApplication
import com.ipv.pos.R
import com.ipv.pos.data.db.UserEntity
import com.ipv.pos.domain.UserRole
import com.ipv.pos.ui.screens.AuthViewModel
import com.ipv.pos.ui.screens.IpvAppHolder
import com.ipv.pos.ui.screens.IpvVmFactory
import com.ipv.pos.ui.screens.ImportScreen
import com.ipv.pos.ui.screens.InventoryScreen
import com.ipv.pos.ui.screens.LoginScreen
import com.ipv.pos.ui.screens.PosScreen
import com.ipv.pos.ui.screens.ProductEditScreen
import com.ipv.pos.ui.screens.SettingsScreen
import com.ipv.pos.ui.screens.StockMoveScreen
import com.ipv.pos.ui.screens.CashScreen
import com.ipv.pos.ui.screens.CustomerScreen
import com.ipv.pos.ui.screens.InvoiceScreen
import com.ipv.pos.ui.screens.ReportScreen
import com.ipv.pos.ui.screens.TaxCalculatorScreen
import com.ipv.pos.ui.screens.UsersScreen
import com.ipv.pos.ui.screens.BackupLicenseScreen
import com.ipv.pos.ui.screens.AuditScreen
import com.ipv.pos.ui.screens.PlaceholderScreen

/**
 * Grafo completo de las 15 pantallas del MVP (spec §3), vacío pero conectado.
 * Home muestra accesos rápidos filtrados por rol (matriz de permisos spec §2).
 * La sesión se lee de AppGraph.sessionUser (singleton), NO de un ViewModel por
 * destino — los VMs de Navigation se recrean y perderían al usuario logueado.
 */
object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val POS = "pos"
    const val CHECKOUT = "checkout"
    const val CASH = "cash"
    const val INVENTORY = "inventory"
    const val PRODUCT_EDIT = "product_edit"
    const val STOCK_MOVE = "stock_move"
    const val CUSTOMERS = "customers"
    const val INVOICES = "invoices"
    const val REPORTS = "reports"
    const val USERS = "users"
    const val SETTINGS = "settings"
    const val BACKUP_LICENSE = "backup_license"
    const val AUDIT = "audit"
    const val IMPORT_DATA = "import_data"
    const val TAX_CALCULATOR = "tax_calculator"
}

@Composable
fun IpvApp() {
    val nav = rememberNavController()
    val graph = remember { (IpvAppHolder.app as IpvApplication).graph }

    // Restaurar sesión del empleado si la app se reinició durante la jornada.
    LaunchedEffect(Unit) {
        if (graph.sessionUser.value == null) {
            val uid = graph.settings.get<String>(AuthViewModel.SESSION_USER_KEY) { it }
            if (!uid.isNullOrBlank()) {
                val user = graph.db.usersDao().byId(uid)
                if (user != null && user.active == 1 && user.deleted == 0) {
                    graph.sessionUser.value = user
                } else {
                    graph.settings.put(AuthViewModel.SESSION_USER_KEY, "")
                }
            }
        }
    }

    Scaffold { inner ->
        NavHost(navController = nav, startDestination = Routes.HOME, modifier = Modifier.padding(inner)) {
            composable(Routes.LOGIN) {
                val vm: AuthViewModel = viewModel(factory = IpvVmFactory.factory)
                val sessionUser by graph.sessionUser.collectAsState()
                LoginScreen(vm)
                LaunchedEffect(sessionUser) {
                    if (sessionUser != null) {
                        nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    }
                }
            }
            composable(Routes.HOME) {
                val graph = remember { (IpvAppHolder.app as IpvApplication).graph }
                val scope = rememberCoroutineScope()
                val sessionUser by graph.sessionUser.collectAsState()

                LaunchedEffect(Unit) {
                    if (graph.sessionUser.value == null) {
                        val uid = graph.settings.get<String>(AuthViewModel.SESSION_USER_KEY) { it }
                        if (!uid.isNullOrBlank()) {
                            val user = graph.db.usersDao().byId(uid)
                            if (user != null && user.active == 1 && user.deleted == 0) {
                                graph.sessionUser.value = user
                            }
                        }
                        if (graph.sessionUser.value == null) {
                            val activeUsers = graph.db.usersDao().observeActiveUsers().first()
                            if (activeUsers.isEmpty()) {
                                graph.auth.bootstrapAdmin("Administrador", "1234")
                                    .onSuccess { admin ->
                                        graph.sessionUser.value = admin
                                        graph.settings.put(AuthViewModel.SESSION_USER_KEY, admin.id)
                                    }
                            } else {
                                val defaultUser = activeUsers.first()
                                graph.sessionUser.value = defaultUser
                                graph.settings.put(AuthViewModel.SESSION_USER_KEY, defaultUser.id)
                            }
                        }
                    }
                }

                val user = sessionUser
                if (user == null) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {
                    LaunchedEffect(user.id) {
                        com.ipv.pos.data.db.DatabaseSeeder.seedIfNeeded(graph, user.id)
                    }
                    HomeScreen(
                        user = user,
                        onOpen = { route -> nav.navigate(route) },
                        onLogout = {
                            scope.launch { graph.settings.put(AuthViewModel.SESSION_USER_KEY, "") }
                            graph.sessionUser.value = null
                            nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                        },
                    )
                }
            }
            // Sprints 1–5 reemplazan placeholders sin tocar el grafo:
            composable(Routes.POS) {
                PosScreen(onBack = {
                    nav.navigate(Routes.HOME) { popUpTo(Routes.POS) { inclusive = true } }
                })
            }
            composable(Routes.CHECKOUT) { PlaceholderScreen("Cobro") { nav.popBackStack() } }
            composable(Routes.CASH) { CashScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.INVENTORY) {
                InventoryScreen(
                    onBack = { nav.popBackStack() },
                    onAddProduct = { nav.navigate(Routes.PRODUCT_EDIT) },
                    onEditProduct = { id -> nav.navigate("${Routes.PRODUCT_EDIT}?productId=$id") },
                    onViewKardex = { id -> nav.navigate("${Routes.STOCK_MOVE}/$id") }
                )
            }
            composable(
                route = "${Routes.PRODUCT_EDIT}?productId={productId}",
                arguments = listOf(androidx.navigation.navArgument("productId") {
                    nullable = true
                    type = androidx.navigation.NavType.StringType
                })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")
                ProductEditScreen(productId = productId, onBack = { nav.popBackStack() })
            }
            composable(
                route = "${Routes.STOCK_MOVE}/{productId}",
                arguments = listOf(androidx.navigation.navArgument("productId") {
                    type = androidx.navigation.NavType.StringType
                })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                StockMoveScreen(productId = productId, onBack = { nav.popBackStack() })
            }
            composable(Routes.CUSTOMERS) { CustomerScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.INVOICES) { InvoiceScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.REPORTS) { ReportScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.TAX_CALCULATOR) { TaxCalculatorScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.USERS) { UsersScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onBack = { nav.popBackStack() },
                    onOpenImport = { nav.navigate(Routes.IMPORT_DATA) }
                )
            }
            composable(Routes.BACKUP_LICENSE) { BackupLicenseScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.AUDIT) { AuditScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.IMPORT_DATA) {
                ImportScreen(onBack = { nav.popBackStack() })
            }
        }
    }
}

/** Accesos rápidos según rol — la matriz se aplica también en dominio (no solo UI). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(user: UserEntity, onOpen: (String) -> Unit, onLogout: () -> Unit) {
    val role = UserRole.valueOf(user.role)
    val context = LocalContext.current
    val graph = remember { (context.applicationContext as IpvApplication).graph }
    val scope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(false) }
    var syncStatusMessage by remember { mutableStateOf<String?>(null) }
    var syncStatusIsError by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = {
                refreshing = true
                scope.launch {
                    val report = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        graph.syncEngine.syncNow()
                    }
                    val isErr = !report.ok
                    val msg = when {
                        report.error == "Servidor no configurado" -> "Sincronización deshabilitada: Configura la URL del servidor en Ajustes."
                        isErr -> "Error de sincronización: ${report.error}"
                        else -> "Sincronización completada: ${report.pushed} enviados, ${report.pulled} recibidos."
                    }
                    syncStatusMessage = msg
                    syncStatusIsError = isErr
                    refreshing = false
                }
            },
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
                    .padding(top = 28.dp, bottom = 16.dp), // Movido hacia abajo para no tapar la barra de notificaciones
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                syncStatusMessage?.let { msg ->
                    Surface(
                        color = if (syncStatusIsError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (syncStatusIsError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            androidx.compose.material3.TextButton(onClick = { syncStatusMessage = null }) {
                                Text("OK")
                            }
                        }
                    }
                }

                OfflineSyncBanner()
                GestureHintCard(
                    hintKey = "home_pull_refresh",
                    icon = "🔄",
                    text = stringResource(R.string.gesture_pull_refresh),
                )

                // Header de bienvenida elegante
                androidx.compose.material3.ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    stringResource(R.string.hello_user, user.name),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    roleLabel(role),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            androidx.compose.material3.OutlinedButton(onClick = onLogout) {
                                Text(stringResource(R.string.btn_logout))
                            }
                        }
                    }
                }

                Text("Operaciones", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                DashboardMenuCard(
                    title = stringResource(R.string.btn_sell),
                    subtitle = "Registrar nueva venta o cobrar en caja",
                    icon = "🛒",
                    onClick = { onOpen(Routes.POS) }
                )
                DashboardMenuCard(
                    title = stringResource(R.string.btn_cash),
                    subtitle = "Control de efectivo y apertura/cierre de turno",
                    icon = "💵",
                    onClick = { onOpen(Routes.CASH) }
                )

                if (role != UserRole.CASHIER) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Inventario y Ventas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_inventory),
                        subtitle = "Gestión de productos, stock, mínimos y máximos",
                        icon = "📦",
                        onClick = { onOpen(Routes.INVENTORY) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_reports),
                        subtitle = "Resumen financiero, métricas y exportación PDF",
                        icon = "📊",
                        onClick = { onOpen(Routes.REPORTS) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_customers),
                        subtitle = "Directorio de clientes y cuentas por cobrar",
                        icon = "👥",
                        onClick = { onOpen(Routes.CUSTOMERS) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_invoices),
                        subtitle = "Comprobantes y folios legales de facturación",
                        icon = "📄",
                        onClick = { onOpen(Routes.INVOICES) }
                    )
                    DashboardMenuCard(
                        title = "Cálculo de Tributos y DJ ONAT",
                        subtitle = "Impuestos mensuales y Declaración Jurada anual",
                        icon = "🧾",
                        onClick = { onOpen(Routes.TAX_CALCULATOR) }
                    )
                }

                if (role == UserRole.ADMIN) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Administración", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_users),
                        subtitle = "Roles, perfiles y permisos de empleados",
                        icon = "👤",
                        onClick = { onOpen(Routes.USERS) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_audit),
                        subtitle = "Trazabilidad y registro de operaciones de caja",
                        icon = "📋",
                        onClick = { onOpen(Routes.AUDIT) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_settings),
                        subtitle = "Ajustes del negocio, tasas de cambio e impresoras",
                        icon = "⚙️",
                        onClick = { onOpen(Routes.SETTINGS) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_backup_license),
                        subtitle = "Copias de seguridad cifradas y gestión de licencia",
                        icon = "💾",
                        onClick = { onOpen(Routes.BACKUP_LICENSE) }
                    )
                    DashboardMenuCard(
                        title = stringResource(R.string.btn_import_data),
                        subtitle = "Carga masiva de inventario y catálogos (XLSX)",
                        icon = "📥",
                        onClick = { onOpen(Routes.IMPORT_DATA) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardMenuCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(icon, style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "→",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text("🚧", style = MaterialTheme.typography.displayLarge)
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 16.dp))
            Text(stringResource(R.string.under_construction), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
            Button(onClick = onBack, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.btn_back))
            }
        }
    }
}

/**
 * Banner persistente de alerta offline (spec §5.4): si el dispositivo lleva más
 * del umbral configurado sin sincronizar y hay datos pendientes, avisa al dueño
 * de que sus datos no están respaldados. NUNCA bloquea la venta — solo informa.
 */
@Composable
private fun OfflineSyncBanner() {
    val context = LocalContext.current
    var warn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val graph = (context.applicationContext as IpvApplication).graph
        warn = graph.syncEngine.shouldWarnOffline()
    }
    if (warn) {
        Surface(color = MaterialTheme.colorScheme.errorContainer) {
            Text(
                stringResource(R.string.sync_offline_warning),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

@Composable
private fun roleLabel(r: UserRole): String = when (r) {
    UserRole.ADMIN -> stringResource(R.string.role_admin)
    UserRole.MANAGER -> stringResource(R.string.role_manager)
    UserRole.CASHIER -> stringResource(R.string.role_cashier)
}
