package com.kotlin_template.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Window-width buckets. Thresholds mirror Material's WindowSizeClass
 * (Compact < 600dp, Medium < 840dp, Expanded >= 840dp); derived here from
 * `LocalConfiguration.screenWidthDp` directly so the design system needs
 * no extra window dependency.
 */
enum class CrypinWindowWidth { COMPACT, MEDIUM, EXPANDED }

/**
 * Responsive dimension tokens.
 *
 * Scale factor is width-based: `screenWidthDp / 360` clamped to
 * [0.9, 1.15], applied to spacing and icon sizes. Content is capped at
 * [contentMaxWidth] (600dp) and centered on larger screens via
 * [screenHorizontalPadding].
 */
class CrypinDimens(
    val widthDp: Int,
    val scale: Float,
) {
    val spacing: CrypinSpacing = CrypinSpacing(scale)

    val windowWidth: CrypinWindowWidth
        get() = when {
            widthDp < 600 -> CrypinWindowWidth.COMPACT
            widthDp < 840 -> CrypinWindowWidth.MEDIUM
            else -> CrypinWindowWidth.EXPANDED
        }

    val contentMaxWidth: Dp get() = 600.dp

    /** Screen edge padding, plus centering offset when wider than 600dp. */
    val screenHorizontalPadding: Dp
        get() {
            val centeredExtra = if (widthDp > 600) ((widthDp - 600) / 2f).dp else 0.dp
            return spacing.lg + centeredExtra
        }

    val headerHeight: Dp get() = 56.dp
    val bottomNavHeight: Dp get() = 56.dp

    /** Bottom padding so scrollable content clears the floating bottom nav. */
    val mainBottomContentPadding: Dp get() = bottomNavHeight + spacing.lg

    val buySellBarHeight: Dp get() = 48.dp

    /** Bottom padding so scrollable content clears the token Buy/Sell bar. */
    val tokenDetailBottomPadding: Dp
        get() = buySellBarHeight + spacing.sm + spacing.sm + spacing.lg

    val tokenRowMinHeight: Dp get() = (64f * scale).coerceIn(60f, 68f).dp

    val touchTargetMin: Dp get() = 44.dp

    val cornerSmall: Dp get() = 12.dp * scale
    val cornerMedium: Dp get() = 18.dp * scale
    val cornerLarge: Dp get() = 24.dp * scale

    fun scaled(value: Float): Dp = value.dp * scale

    companion object {
        fun calculate(widthDp: Int): CrypinDimens {
            val scale = (widthDp / 360f).coerceIn(0.9f, 1.15f)
            return CrypinDimens(widthDp = widthDp, scale = scale)
        }
    }
}

val LocalCrypinDimens = staticCompositionLocalOf { CrypinDimens.calculate(360) }

@Composable
fun rememberCrypinDimens(): CrypinDimens {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return remember(widthDp) { CrypinDimens.calculate(widthDp) }
}
