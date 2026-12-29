package com.ipv.pos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenImport: () -> Unit,
    vm: SettingsViewModel = viewModel(factory = IpvVmFactory.factory)
) {
    var url by remember { mutableStateOf(vm.serverUrl) }
    var key by remember { mutableStateOf(vm.apiKey) }

    var showWipeDialog by remember { mutableStateOf(false) }
    var showSeedDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(stringResource(R.string.settings_server_url)) },
                placeholder = { Text("https://api.ejemplo.cu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text(stringResource(R.string.settings_api_key)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.saveServer(url, key) }) {
                    Text(stringResource(R.string.settings_save))
                }
            }

            HorizontalDivider()

            Text(stringResource(R.string.settings_sync_section), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.settings_pending, vm.pendingCount),
                style = MaterialTheme.typography.bodyMedium,
            )
            vm.lastSyncAt?.let {
                Text(
                    stringResource(R.string.settings_last_sync,
                        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(it))),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            vm.lastError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { vm.syncNow() }, enabled = !vm.syncing) {
                    Text(stringResource(R.string.settings_sync_now))
                }
                OutlinedButton(onClick = { vm.scheduleBackgroundSync() }) {
                    Text(stringResource(R.string.settings_sync_schedule))
                }
                if (vm.syncing) CircularProgressIndicator(modifier = Modifier.padding(start = 8.dp))
            }
            vm.syncMessage?.let {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(it, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(R.string.settings_gestures_hints),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = vm.gesturesHints, onCheckedChange = { vm.onGesturesHintsChanged(it) })
            }

            HorizontalDivider()

            // Database & Datasets management section
            Text("Gestión de Base de Datos y Sets de Datos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("📥 Carga Inicial (Excel / XLSX)")
                    }

                    Button(
                        onClick = { showSeedDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("🧪 Cargar Base de Datos de Prueba (200 Prod)")
                    }

                    OutlinedButton(
                        onClick = { showWipeDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("🗑️ Borrar Base de Datos")
                    }

                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = vm.hasBackup
                    ) {
                        Text("🔄 Restaurar Base de Datos Anterior (Respaldo Oculto)")
                    }
                }
            }
        }
    }

    // Dialogs for destructive actions
    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("¿Está seguro?") },
            text = { Text("Se borrará toda la base de datos actual. Se creará automáticamente un respaldo oculto antes de proceder por seguridad.") },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeDialog = false
                        vm.wipeDatabase {}
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showSeedDialog) {
        AlertDialog(
            onDismissRequest = { showSeedDialog = false },
            title = { Text("Cargar Base de Datos de Prueba") },
            text = { Text("Esta acción eliminará los datos actuales y cargará 200 productos y clientes de demostración. Se creará un respaldo oculto previo.") },
            confirmButton = {
                Button(onClick = {
                    showSeedDialog = false
                    vm.loadTestDatabase {}
                }) {
                    Text("Cargar Demo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSeedDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Carga Inicial (XLSX)") },
            text = { Text("La carga inicial requiere vaciar la base de datos existente para importar el catálogo desde Excel. Se creará un respaldo oculto por seguridad antes de continuar.") },
            confirmButton = {
                Button(onClick = {
                    showImportDialog = false
                    onOpenImport()
                }) {
                    Text("Continuar a Importación")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restaurar Base de Datos Anterior") },
            text = { Text("¿Desea sobrescribir la base de datos actual con el último respaldo oculto guardado?") },
            confirmButton = {
                Button(onClick = {
                    showRestoreDialog = false
                    vm.restoreDatabase {}
                }) {
                    Text("Restaurar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
