package com.ipv.pos.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ipv.pos.IpvApplication
import com.ipv.pos.R
import com.ipv.pos.data.repo.SettingsRepository
import kotlinx.coroutines.launch

/**
 * Sistema de sugerencias de gestos (coach marks ligeros).
 *
 * - Cada hint tiene una clave única; al pulsar "Entendido" se descarta para
 *   siempre (persistido en settings → sobrevive reinicios).
 * - El usuario puede apagar TODAS las sugerencias desde Ajustes
 *   (`gestures_hints_enabled` = "0").
 * - Nunca bloquea ni molesta: es una tarjeta pequeña que desaparece.
 */
object GestureHints {
    const val KEY_ENABLED = "gestures_hints_enabled"

    /** true por defecto; solo false si el usuario lo apagó explícitamente. */
    suspend fun isEnabled(settings: SettingsRepository): Boolean =
        settings.get(KEY_ENABLED) { it }?.toBooleanStrictOrNull() != false

    suspend fun isVisible(settings: SettingsRepository, hintKey: String): Boolean {
        if (!isEnabled(settings)) return false
        return settings.get("hint_$hintKey") { it } != "1"
    }

    suspend fun dismiss(settings: SettingsRepository, hintKey: String) {
        settings.put("hint_$hintKey", "1")
    }

    suspend fun setEnabled(settings: SettingsRepository, enabled: Boolean) {
        settings.put(KEY_ENABLED, if (enabled) "1" else "0")
    }
}

/**
 * Tarjeta de sugerencia de gesto. Se auto-gestiona: consulta prefs, se muestra
 * solo si el hint no fue descartado y las sugerencias están activadas.
 *
 * @param hintKey clave única y estable del hint (p.ej. "home_pull_refresh")
 * @param icon emoji/ícono del gesto
 * @param text texto descriptivo del gesto
 */
@Composable
fun GestureHintCard(
    hintKey: String,
    icon: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(hintKey) {
        val graph = (context.applicationContext as IpvApplication).graph
        visible = GestureHints.isVisible(graph.settings, hintKey)
    }

    if (!visible) return

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            Text("$icon  $text", style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f))
            TextButton(onClick = {
                visible = false
                scope.launch {
                    val graph = (context.applicationContext as IpvApplication).graph
                    GestureHints.dismiss(graph.settings, hintKey)
                }
            }) { Text(stringResource(R.string.gesture_got_it)) }
        }
    }
}
