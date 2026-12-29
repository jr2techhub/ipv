package com.ipv.pos.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InteractiveHelpDialog(onDismiss: () -> Unit) {
    var currentStep by remember { mutableStateOf(0) }

    val steps = listOf(
        Triple(
            "🛒 1. ¿Cómo vender en el POS?",
            "Entra a 'Vender (POS)', busca o escanea tus productos, agrégalos al carrito y pulsa Cobrar. Puedes cobrar en CUP, MLC o USD indicando el tipo de cambio.",
            "¡El ticket se genera al instante y descuenta stock offline!"
        ),
        Triple(
            "💵 2. Apertura y Cierre de Caja",
            "Entra a 'Gestión de Caja' al iniciar tu turno para registrar el fondo inicial. Al terminar, introduce el efectivo contado en el arqueo para obtener el reporte de diferencias en PDF.",
            "¡Control total de tu efectivo sin sorpresas!"
        ),
        Triple(
            "📦 3. Control de Inventario",
            "En 'Inventario y Catálogo' puedes registrar nuevos productos con sus precios, SKU y stock. Si el stock baja del mínimo, se marcará en rojo.",
            "¡Soporta carga masiva por Excel (XLSX)!"
        ),
        Triple(
            "🧾 4. Tributos y Declaración Jurada",
            "La pantalla 'Cálculo de Tributos y DJ ONAT' te permite calcular tus impuestos mensuales y tu Declaración Jurada anual de forma independiente, exportando los datos en PDF.",
            "¡Ideal para negocios sin conexión a LiteERP!"
        ),
        Triple(
            "🔐 5. Seguridad y Licencia",
            "Tus datos están cifrados con SQLCipher. El sistema incluye 14 días de prueba gratuita. Puedes activar tu licencia oficial firmada ingresando el código en 'Respaldo y Licencia'.",
            "¡Trabaja con total tranquilidad offline!"
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💡 Asistente de Ayuda IPV-POS", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("${currentStep + 1} / ${steps.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        },
        text = {
            val step = steps[currentStep]
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(step.first, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(step.second, style = MaterialTheme.typography.bodyMedium)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        step.third,
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (currentStep > 0) {
                    OutlinedButton(onClick = { currentStep-- }) {
                        Text("Anterior")
                    }
                }
                if (currentStep < steps.size - 1) {
                    Button(onClick = { currentStep++ }) {
                        Text("Siguiente →")
                    }
                } else {
                    Button(onClick = onDismiss) {
                        Text("¡Entendido!")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
