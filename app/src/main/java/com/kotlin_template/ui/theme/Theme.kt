package com.kotlin_template.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlin.math.min

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light"),
}

@Immutable
data class CrypinExtendedColors(
    val isDark: Boolean,
    val glowMid: Color,
    val glowDeep: Color,
    val navPill: Color,
    val cardTranslucent: Color,
    val heroGradient: List<Color>,
    val heroTextPrimary: Color,
    val heroTextSecondary: Color,
    val peekOneGradient: List<Color>,
    val peekTwoGradient: List<Color>,
    val gain: Color,
    val loss: Color,
    val textTertiary: Color,
    val chartLine: Color,
    val buyButtonContainer: Color,
    val buyButtonContent: Color,
)

private val DarkExtendedColors = CrypinExtendedColors(
    isDark = true,
    glowMid = EmeraldGlowMid,
    glowDeep = EmeraldGlowDeep,
    navPill = ObsidianNavPill.copy(alpha = 0.96f),
    cardTranslucent = ObsidianCard.copy(alpha = 0.78f),
    heroGradient = listOf(Color(0xFF152921), ObsidianCard, Color(0xFF111513)),
    heroTextPrimary = TextPrimaryDark,
    heroTextSecondary = TextSecondaryDark,
    peekOneGradient = listOf(Color(0xFF2B2012), Color(0xFF1F1810)),
    peekTwoGradient = listOf(Color(0xFF1A2033), Color(0xFF141824)),
    gain = GainGreen,
    loss = LossCoral,
    textTertiary = TextTertiaryDark,
    chartLine = Color(0xFFDDE4E0),
    buyButtonContainer = Color.White,
    buyButtonContent = ObsidianBg,
)

private val LightExtendedColors = CrypinExtendedColors(
    isDark = false,
    glowMid = LightEmeraldGlowMid,
    glowDeep = LightEmeraldGlowDeep,
    navPill = LightNavPill.copy(alpha = 0.97f),
    cardTranslucent = LightCard,
    heroGradient = listOf(Color(0xFF162720), Color(0xFF101714), Color(0xFF0A0D0C)),
    heroTextPrimary = Color.White,
    heroTextSecondary = Color(0xFFA7B3AE),
    peekOneGradient = listOf(Color(0xFFFFF6EB), Color(0xFFFEF0DD)),
    peekTwoGradient = listOf(Color(0xFFEEF2FF), Color(0xFFE4EAFF)),
    gain = Color(0xFF067647),
    loss = Color(0xFFB91C1C),
    textTertiary = TextTertiaryLight,
    chartLine = Color(0xFF0E9F57),
    buyButtonContainer = Color(0xFF0E1412),
    buyButtonContent = Color.White,
)

val LocalCrypinColors = staticCompositionLocalOf { DarkExtendedColors }

object CrypinTheme {
    val colors: CrypinExtendedColors
        @Composable get() = LocalCrypinColors.current

    val spacing: CrypinSpacing
        @Composable get() = LocalCrypinSpacing.current

    val dimens: CrypinDimens
        @Composable get() = LocalCrypinDimens.current

    val iconSizes: CrypinIconSizes
        @Composable get() = LocalCrypinIconSizes.current
}

private val CrypinDarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = TextPrimaryDark,
    secondary = TextPrimaryDark,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianCardElevated,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = EmeraldMuted,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldGlowDeep,
    onTertiaryContainer = EmeraldAccent,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = LossCoral,
    onError = TextPrimaryDark,
)

private val CrypinLightColorScheme = lightColorScheme(
    primary = LightEmeraldAccent,
    onPrimary = Color.White,
    primaryContainer = LightEmeraldContainer,
    onPrimaryContainer = TextPrimaryLight,
    secondary = TextPrimaryLight,
    onSecondary = Color.White,
    secondaryContainer = LightCardElevated,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = LightEmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = LightEmeraldContainer,
    onTertiaryContainer = Color(0xFF0A5C35),
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightCard,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCardElevated,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = Color(0xFFB91C1C),
    onError = Color.White,
)

@Composable
fun KotlinTemplateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (isDark) CrypinDarkColorScheme else CrypinLightColorScheme
    val extendedColors = if (isDark) DarkExtendedColors else LightExtendedColors

    // Responsive design tokens + capped font scaling (max 1.15) so large
    // system font settings cannot break layouts.
    val widthDp = LocalConfiguration.current.screenWidthDp
    val dimens = remember(widthDp) { CrypinDimens.calculate(widthDp) }
    val iconSizes = remember(dimens.scale) { CrypinIconSizes(dimens.scale) }
    val density = LocalDensity.current
    val cappedDensity = remember(density.density, density.fontScale) {
        Density(density.density, fontScale = min(density.fontScale, 1.15f))
    }

    CompositionLocalProvider(
        LocalCrypinColors provides extendedColors,
        LocalCrypinSpacing provides dimens.spacing,
        LocalCrypinDimens provides dimens,
        LocalCrypinIconSizes provides iconSizes,
        LocalDensity provides cappedDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
