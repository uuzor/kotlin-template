package com.kotlin_template.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Icon sizing tokens. Glyphs are 20–22dp (responsive-clamped) inside
 * 36–40dp containers; the clickable touch target stays >= 44dp
 * (see AppIcon, which expands the hit area around the visual container).
 */
class CrypinIconSizes(private val scale: Float = 1f) {
    /** Primary icon glyph size, clamped to the 20–22dp band. */
    val glyph: Dp get() = (21f * scale).coerceIn(20f, 22f).dp

    /** Small inline glyphs (in-button / in-row accents). */
    val glyphInline: Dp get() = (18f * scale).coerceIn(16f, 20f).dp

    val containerSmall: Dp get() = 36.dp * scale
    val containerMedium: Dp get() = 40.dp * scale
    val touchTarget: Dp get() = 44.dp

    /** Standard token/asset badge diameter. */
    val tokenBadge: Dp get() = 36.dp * scale
    val tokenBadgeLarge: Dp get() = 44.dp * scale
}

val LocalCrypinIconSizes = staticCompositionLocalOf { CrypinIconSizes(1f) }
