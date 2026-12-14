package com.kotlin_template.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Single spacing scale for the whole app: 4, 8, 12, 16, 20, 24 dp only.
 * Values are multiplied by the responsive width scale factor
 * (see [CrypinDimens]) so the same tokens look right from 320dp phones
 * to tablets. No magic dp numbers outside this file / [CrypinDimens].
 */
class CrypinSpacing(private val scale: Float = 1f) {
    val xs: Dp get() = 4.dp * scale
    val sm: Dp get() = 8.dp * scale
    val md: Dp get() = 12.dp * scale
    val lg: Dp get() = 16.dp * scale
    val xl: Dp get() = 20.dp * scale
    val xxl: Dp get() = 24.dp * scale

    /** Standard screen edge padding. */
    val screen: Dp get() = lg

    /** Gap between major sections. */
    val section: Dp get() = xl

    /** Inner padding for cards. */
    val card: Dp get() = xl

    fun scaled(value: Float): Dp = value.dp * scale
}

val LocalCrypinSpacing = staticCompositionLocalOf { CrypinSpacing(1f) }
