package com.ipv.pos.ui.screens

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ipv.pos.IpvApplication
import com.ipv.pos.data.import.PartiesImport
import com.ipv.pos.data.import.ProductImport
import com.ipv.pos.data.import.Xlsx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Estado de la pantalla de carga masiva: plantilla → archivo → preview → importación.
 * El parseo XLSX y la plantilla se generan en Dispatchers.Default (I/O + CPU).
 *
 * La plantilla tiene 3 hojas de datos: Productos, Clientes, Proveedores.
 * Si el usuario sube un archivo de una sola hoja (solo productos), las demás
 * secciones quedan vacías y no bloquean la importación.
 */
class ImportViewModel(app: Application) : AndroidViewModel(app) {

    private val graph = (app as IpvApplication).graph

    /** Preview consolidado de las 3 secciones. */
    data class Preview(
        val fileName: String,
        val products: ProductImport.ParseResult,
        val customers: PartiesImport.CustomerResult,
        val suppliers: PartiesImport.SupplierResult,
    ) {
        val totalValid get() = products.valid.size + customers.valid.size + suppliers.valid.size
        val totalInvalid get() = products.invalid.size + customers.invalid.size + suppliers.invalid.size
    }

    sealed interface UiState {
        data object Idle : UiState
        data class PreviewState(val preview: Preview) : UiState
        data object Importing : UiState
        data class Done(
            val inserted: Int,
            val skipped: Int,
            val invalid: Int,
        ) : UiState
        data class Error(val message: String) : UiState
    }

    var state by mutableStateOf<UiState>(UiState.Idle)
        private set

    /** Bytes de la plantilla .xlsx lista para que la UI la guarde donde elija el usuario. */
    fun templateBytes(): ByteArray = ProductImport.templateBytes()

    /** Recibe el contenido del archivo elegido por el usuario y produce el preview. */
    fun onFilePicked(fileName: String, bytes: ByteArray) {
        viewModelScope.launch {
            state = withContext(Dispatchers.Default) {
                runCatching {
                    val products = runCatching {
                        ProductImport.parse(Xlsx.readSheet(bytes, "Productos"))
                    }.getOrElse { ProductImport.ParseResult(emptyList(), emptyList()) }
                    val customers = runCatching {
                        PartiesImport.parseCustomers(Xlsx.readSheet(bytes, "Clientes"))
                    }.getOrElse { PartiesImport.CustomerResult(emptyList(), emptyList()) }
                    val suppliers = runCatching {
                        PartiesImport.parseSuppliers(Xlsx.readSheet(bytes, "Proveedores"))
                    }.getOrElse { PartiesImport.SupplierResult(emptyList(), emptyList()) }
                    UiState.PreviewState(Preview(fileName, products, customers, suppliers)) as UiState
                }.getOrElse { UiState.Error(it.message ?: "No se pudo leer el archivo") }
            }
        }
    }

    fun import() {
        val s = state as? UiState.PreviewState ?: return
        val userId = graph.sessionUser.value?.id ?: return
        val p = s.preview
        viewModelScope.launch {
            state = UiState.Importing
            state = withContext(Dispatchers.Default) {
                runCatching {
                    val res = graph.bulkImport.importAll(
                        userId = userId,
                        products = p.products.valid,
                        customers = p.customers.valid,
                        suppliers = p.suppliers.valid,
                        invalidCount = p.totalInvalid,
                    )
                    UiState.Done(res.totalInserted, res.totalSkipped, res.totalInvalid)
                }.getOrElse { UiState.Error(it.message ?: "Error al importar") }
            }
        }
    }

    fun reset() { state = UiState.Idle }
}
