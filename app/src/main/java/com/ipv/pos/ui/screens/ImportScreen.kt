package com.ipv.pos.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.R
import com.ipv.pos.ui.components.GestureHintCard

private const val XLSX_MIME =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

/**
 * Carga masiva de productos: descargar plantilla → elegir .xlsx → preview con
 * errores por fila → importar. La plantilla se guarda donde elija el usuario
 * (CreateDocument → normalmente Descargas).
 */
@Composable
fun ImportScreen(vm: ImportViewModel = viewModel(factory = IpvVmFactory.factory), onBack: () -> Unit) {
    val context = LocalContext.current
    val state = vm.state

    // Elegir archivo .xlsx existente
    val pickFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val name = it.lastPathSegment ?: "archivo.xlsx"
            val bytes = context.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
            if (bytes != null) vm.onFilePicked(name, bytes)
            else vm.onFilePicked(name, ByteArray(0))
        }
    }

    // Guardar la plantilla en la ubicación que elija el usuario
    val saveTemplate = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(XLSX_MIME)
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.openOutputStream(it)?.use { out ->
                    out.write(vm.templateBytes())
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.import_title), style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { saveTemplate.launch("plantilla_productos_ipv.xlsx") }) {
                Text(stringResource(R.string.import_download_template))
            }
            Button(onClick = { pickFile.launch(arrayOf(XLSX_MIME, "application/vnd.ms-excel", "*/*")) }) {
                Text(stringResource(R.string.import_pick_file))
            }
        }

        when (val s = state) {
            is ImportViewModel.UiState.Idle ->
                Text(stringResource(R.string.import_idle_hint), style = MaterialTheme.typography.bodyMedium)

            is ImportViewModel.UiState.Error ->
                Text(s.message, color = MaterialTheme.colorScheme.error)

            is ImportViewModel.UiState.Importing ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                    Text(stringResource(R.string.import_importing))
                }

            is ImportViewModel.UiState.Done -> {
                Text(
                    stringResource(R.string.import_done, s.inserted, s.skipped, s.invalid),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.reset() }) { Text(stringResource(R.string.import_again)) }
                    OutlinedButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
                }
            }

            is ImportViewModel.UiState.PreviewState -> PreviewContent(s.preview, vm, onBack)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PreviewContent(
    p: ImportViewModel.Preview,
    vm: ImportViewModel,
    onBack: () -> Unit,
) {
    var detail by remember { mutableStateOf<String?>(null) }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.import_preview_summary, p.fileName, p.totalValid, p.totalInvalid),
            style = MaterialTheme.typography.titleMedium,
        )
        GestureHintCard(
            hintKey = "import_long_press",
            icon = "👆",
            text = stringResource(R.string.gesture_long_press),
        )

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // ---- Productos ----
            if (p.products.valid.isNotEmpty() || p.products.invalid.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.import_section_products)) }
                items(p.products.valid) { row ->
                    Text(
                        "✓ #${row.rowNum}  ${row.sku} — ${row.name}" +
                            (row.categoryName?.let { "  [$it]" } ?: "") +
                            "  stock:${row.initialStock}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.combinedClickable(
                            onClick = {},
                            onLongClick = {
                                detail = buildString {
                                    appendLine("SKU: ${row.sku}")
                                    appendLine("Nombre: ${row.name}")
                                    row.categoryName?.let { appendLine("Categoría: $it") }
                                    row.barcode?.let { appendLine("Código de barras: $it") }
                                    appendLine("Unidad: ${row.unit}")
                                    appendLine("Costo: ${row.costPrice}  Venta: ${row.salePrice}")
                                    appendLine("Impuesto: ${(row.taxRate * 100).toInt()}%")
                                    appendLine("Stock inicial: ${row.initialStock}  Mínimo: ${row.minStock}")
                                    appendLine("Servicio: ${if (row.isService) "sí" else "no"}")
                                }
                            },
                        ),
                    )
                }
                items(p.products.invalid) { row ->
                    Text(
                        "✗ #${row.rowNum}  ${row.reason}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            // ---- Clientes ----
            if (p.customers.valid.isNotEmpty() || p.customers.invalid.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.import_section_customers)) }
                items(p.customers.valid) { row ->
                    Text(
                        "✓ #${row.rowNum}  ${row.name}" +
                            (row.creditLimit?.let { "  crédito:$it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                items(p.customers.invalid) { row ->
                    Text(
                        "✗ #${row.rowNum}  ${row.reason}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            // ---- Proveedores ----
            if (p.suppliers.valid.isNotEmpty() || p.suppliers.invalid.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.import_section_suppliers)) }
                items(p.suppliers.valid) { row ->
                    Text(
                        "✓ #${row.rowNum}  ${row.name}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                items(p.suppliers.invalid) { row ->
                    Text(
                        "✗ #${row.rowNum}  ${row.reason}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.import() },
                enabled = p.totalValid > 0,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.import_confirm, p.totalValid)) }
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.btn_back)) }
        }
    }

    detail?.let { d ->
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(stringResource(R.string.gesture_detail_title)) },
            text = { Text(d) },
            confirmButton = {
                TextButton(onClick = { detail = null }) { Text(stringResource(R.string.gesture_got_it)) }
            },
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
}
