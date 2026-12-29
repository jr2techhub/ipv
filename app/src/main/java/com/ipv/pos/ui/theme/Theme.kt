package com.ipv.pos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Sistema visual Dark Mode estilo Bootstrap / Minimalista para IPV POS.
 * Fondo oscuro elegante (Slate 900), acentos Esmeralda (Success/Primary) y tipografía limpia.
 */
private val DarkSlateBackground = Color(0xFF0F172A) // Slate 900
private val DarkSurface = Color(0xFF1E293B)          // Slate 800
private val DarkSurfaceVariant = Color(0xFF334155)   // Slate 700
private val BootstrapEmerald = Color(0xFF10B981)    // Emerald 500 (Primary)
private val BootstrapEmeraldContainer = Color(0xFF064E3B)
private val BootstrapAmber = Color(0xFFF59E0B)       // Amber 500 (Warning)
private val BootstrapRed = Color(0xFFEF4444)         // Red 500 (Danger)
private val BootstrapTextPrimary = Color(0xFFF8FAFC) // Slate 50
private val BootstrapTextSecondary = Color(0xFF94A3B8) // Slate 400
private val BootstrapOutline = Color(0xFF475569)     // Slate 600

private val DarkScheme = darkColorScheme(
    primary = BootstrapEmerald,
    onPrimary = Color.White,
    primaryContainer = BootstrapEmeraldContainer,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = BootstrapAmber,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    error = BootstrapRed,
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = DarkSlateBackground,
    onBackground = BootstrapTextPrimary,
    surface = DarkSurface,
    onSurface = BootstrapTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = BootstrapTextSecondary,
    outline = BootstrapOutline,
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF047857),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8),
)

@Composable
fun IpvTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}

val AlertRed = BootstrapRed
val CashAmber = BootstrapAmber
