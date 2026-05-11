package com.safekids.watch.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Palette for Harmain Guardian — premium circular wearable UI for Hajj & Umrah.
 */
object HarmainPalette {
    val Graphite = Color(0xFF0A0C10)
    val GraphiteElevated = Color(0xFF141820)
    val GraphiteCard = Color(0xFF1A1F2A)
    val Cyan = Color(0xFF2EC5E8)
    val CyanDeep = Color(0xFF0891B2)
    val SoftPink = Color(0xFFF472B6)
    val PinkDeep = Color(0xFFDB2777)
    val Purple = Color(0xFFA78BFA)
    val PurpleDeep = Color(0xFF7C3AED)
    val WhiteHighlight = Color(0xFFF8FAFC)
    val GlassEdge = Color(0x33FFFFFF)
    val GlowCyan = Color(0x552EC5E8)
    val GlowPink = Color(0x55F472B6)
    val Success = Color(0xFF34D399)
    val MutedLabel = Color(0xFF94A3B8)

    val ScreenBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1B4B),
            Graphite,
            Color(0xFF020617),
        ),
    )

    val ScreenVignette = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color(0x66000000),
        ),
    )

    fun tileGradientSos(): Brush = Brush.linearGradient(
        listOf(Color(0xFFFB7185), Color(0xFFBE123C), Color(0xFF881337)),
    )

    fun tileGradientLocation(): Brush = Brush.linearGradient(
        listOf(Cyan, CyanDeep, Color(0xFF0E7490)),
    )

    fun tileGradientCallAudio(): Brush = Brush.linearGradient(
        listOf(Purple, PurpleDeep, Color(0xFF4C1D95)),
    )

    fun tileGradientCallVideo(): Brush = Brush.linearGradient(
        listOf(SoftPink, Purple, PurpleDeep),
    )

    fun tileGradientMessages(): Brush = Brush.linearGradient(
        listOf(SoftPink, Color(0xFFEC4899), PinkDeep),
    )

    fun tileGradientWatch(): Brush = Brush.linearGradient(
        listOf(Color(0xFF6366F1), PurpleDeep, Color(0xFF312E81)),
    )

    fun tileGradientNeutral(): Brush = Brush.linearGradient(
        listOf(GraphiteCard, Color(0xFF334155), GraphiteElevated),
    )

    fun roleChildButton(): Brush = Brush.linearGradient(
        listOf(SoftPink, Purple, PurpleDeep),
    )

    fun roleParentButton(): Brush = Brush.linearGradient(
        listOf(Cyan, Color(0xFF38BDF8), PurpleDeep),
    )

    fun primaryActionButton(): Brush = Brush.horizontalGradient(
        listOf(Cyan, Purple),
    )
}
