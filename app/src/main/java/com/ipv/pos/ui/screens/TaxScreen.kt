package com.ipv.pos.ui.screens

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.repo.PdfReportGenerator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

class TaxCalculatorViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = (app as IpvApplication).graph

    var totalSalesMonth by mutableStateOf(0.0)
        private set
    var totalSalesYear by mutableStateOf(0.0)
        private set

    var customMonthlyRevenue by mutableStateOf("")
    var customAnnualRevenue by mutableStateOf("")
    var expenseDeductionPct by mutableStateOf("30.0")
    var taxRatePct by mutableStateOf("10.0")
    var localDevRatePct by mutableStateOf("1.0")
    var annualAdvancesPaid by mutableStateOf("0.0")

    init {
        viewModelScope.launch {
            graph.db.salesDao().observeSales().collectLatest { list ->
                val now = System.currentTimeMillis()
                val currentMonth = java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.MONTH)
                val currentYear = java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.YEAR)

                var mTotal = 0.0
                var yTotal = 0.0

                for (sale in list) {
                    val cal = java.util.Calendar.getInstance().apply { timeInMillis = sale.sold_at }
                    if (cal.get(java.util.Calendar.YEAR) == currentYear) {
                        yTotal += sale.total
                        if (cal.get(java.util.Calendar.MONTH) == currentMonth) {
                            mTotal += sale.total
                        }
                    }
                }

                totalSalesMonth = mTotal
                totalSalesYear = yTotal
                if (customMonthlyRevenue.isBlank()) customMonthlyRevenue = mTotal.toString()
                if (customAnnualRevenue.isBlank()) customAnnualRevenue = yTotal.toString()
            }
        }
    }

    val monthlyRevenue: Double
        get() = customMonthlyRevenue.toDoubleOrNull() ?: totalSalesMonth

    val annualRevenue: Double
        get() = customAnnualRevenue.toDoubleOrNull() ?: totalSalesYear

    val taxRate: Double
        get() = (taxRatePct.toDoubleOrNull() ?: 10.0) / 100.0

    val localDevRate: Double
        get() = (localDevRatePct.toDoubleOrNull() ?: 1.0) / 100.0

    val expensePct: Double
        get() = (expenseDeductionPct.toDoubleOrNull() ?: 30.0) / 100.0

    val monthlySalesTax: Double
        get() = monthlyRevenue * taxRate

    val monthlyLocalDevTax: Double
        get() = monthlyRevenue * localDevRate

    val totalMonthlyTax: Double
        get() = monthlySalesTax + monthlyLocalDevTax

    val annualDeductibleExpenses: Double
        get() = annualRevenue * expensePct

    val annualTaxableBase: Double
        get() = (annualRevenue - annualDeductibleExpenses).coerceAtLeast(0.0)

    val calculatedAnnualTax: Double
        get() {
            val base = annualTaxableBase
            return when {
                base <= 50000.0 -> base * 0.15
                base <= 200000.0 -> 7500.0 + (base - 50000.0) * 0.20
                base <= 500000.0 -> 37500.0 + (base - 200000.0) * 0.30
                else -> 127500.0 + (base - 500000.0) * 0.35
            }
        }

    val advancesPaid: Double
        get() = annualAdvancesPaid.toDoubleOrNull() ?: 0.0

    val finalAnnualBalanceDue: Double
        get() = (calculatedAnnualTax - advancesPaid)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxCalculatorScreen(
    onBack: () -> Unit,
    vm: TaxCalculatorViewModel = viewModel(factory = IpvVmFactory.factory)
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val currency = "$"
    var showLiteErpDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tributos y DJ ONAT") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } },
                actions = {
                    OutlinedButton(
                        onClick = { showLiteErpDialog = true },
                        modifier = Modifier.padding(end = 4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("☁️ LiteERP")
                    }
                    Button(
                        onClick = {
                            val file = PdfReportGenerator.generateTaxReportPdf(
                                context,
                                vm.monthlyRevenue,
                                vm.totalMonthlyTax,
                                vm.annualRevenue,
                                vm.annualTaxableBase,
                                vm.calculatedAnnualTax,
                                vm.advancesPaid,
                                vm.finalAnnualBalanceDue
                            )
                            PdfReportGenerator.sharePdf(context, file)
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("📥 PDF")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gestión Fiscal Independiente (Modo Sin LiteERP)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Calcula tus tributos mensuales obligatorios y proyecta tu Declaración Jurada Anual (DJ) para la ONAT.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                }
            }

            // Section 1: Monthly Taxes
            Text("1. Tributos Mensuales (Estimación)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = vm.customMonthlyRevenue,
                        onValueChange = { vm.customMonthlyRevenue = it },
                        label = { Text("Ingresos Brutos del Mes ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vm.taxRatePct,
                            onValueChange = { vm.taxRatePct = it },
                            label = { Text("Imp. Ventas/Servicios (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vm.localDevRatePct,
                            onValueChange = { vm.localDevRatePct = it },
                            label = { Text("Desarrollo Local (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Impuesto sobre Ventas:")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.monthlySalesTax)}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Contribución Desarrollo Local (1%):")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.monthlyLocalDevTax)}")
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Tributos Mensuales:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.totalMonthlyTax)}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Section 2: Annual Sworn Statement (DJ)
            Text("2. Declaración Jurada Anual (DJ ONAT)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = vm.customAnnualRevenue,
                        onValueChange = { vm.customAnnualRevenue = it },
                        label = { Text("Ingresos Brutos Anuales Acumulados ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vm.expenseDeductionPct,
                            onValueChange = { vm.expenseDeductionPct = it },
                            label = { Text("Gastos Deducibles (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vm.annualAdvancesPaid,
                            onValueChange = { vm.annualAdvancesPaid = it },
                            label = { Text("Pagos a cuenta ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Gastos Deducibles Estimados:")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.annualDeductibleExpenses)}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Base Imponible Neta:")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.annualTaxableBase)}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Impuesto Anual Calculado (Escala):")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.calculatedAnnualTax)}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• Menos Pagos a Cuenta:")
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", vm.advancesPaid)}")
                    }
                    HorizontalDivider()
                    val balanceColor = if (vm.finalAnnualBalanceDue >= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (vm.finalAnnualBalanceDue >= 0) "SALDO A PAGAR (DJ):" else "SALDO A FAVOR:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("$currency${String.format(Locale.getDefault(), "%.2f", kotlin.math.abs(vm.finalAnnualBalanceDue))}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = balanceColor)
                    }
                }
            }

            Button(
                onClick = { showLiteErpDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("☁️ Exportar Datos Fiscales a LiteERP")
            }
        }
    }

    if (showLiteErpDialog) {
        AlertDialog(
            onDismissRequest = { showLiteErpDialog = false },
            title = { Text("Exportar a LiteERP") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Los datos fiscales están listos para ser sincronizados con LiteERP.")
                    Text("• Ingresos mes: \$${String.format(Locale.getDefault(), "%.2f", vm.monthlyRevenue)}")
                    Text("• Tributos mes: \$${String.format(Locale.getDefault(), "%.2f", vm.totalMonthlyTax)}")
                    Text("• Ingresos anuales: \$${String.format(Locale.getDefault(), "%.2f", vm.annualRevenue)}")
                    Text("• Saldo DJ: \$${String.format(Locale.getDefault(), "%.2f", vm.finalAnnualBalanceDue)}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Nota: El endpoint de integración (API) está pendiente de desarrollo (se integrará mediante Swagger próximamente).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            },
            confirmButton = {
                Button(onClick = {
                    showLiteErpDialog = false
                    Toast.makeText(context, "Datos preparados para LiteERP (Pendiente Swagger)", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLiteErpDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
