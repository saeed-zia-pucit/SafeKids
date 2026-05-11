package com.safekids.watch.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HarmainDarkScheme = darkColorScheme(
    primary = HarmainPalette.Cyan,
    onPrimary = Color(0xFF020617),
    primaryContainer = Color(0xFF164E63),
    onPrimaryContainer = HarmainPalette.Cyan,
    secondary = HarmainPalette.SoftPink,
    onSecondary = Color(0xFF1E0A14),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = HarmainPalette.SoftPink,
    tertiary = HarmainPalette.Purple,
    onTertiary = Color(0xFF0F172A),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = HarmainPalette.Purple,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA),
    background = HarmainPalette.Graphite,
    onBackground = HarmainPalette.WhiteHighlight,
    surface = HarmainPalette.GraphiteElevated,
    onSurface = HarmainPalette.WhiteHighlight,
    surfaceVariant = HarmainPalette.GraphiteCard,
    onSurfaceVariant = HarmainPalette.MutedLabel,
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
)

@Composable
fun SafeKidsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HarmainDarkScheme,
        typography = HarmainTypography,
        shapes = HarmainShapes,
        content = content,
    )
}
