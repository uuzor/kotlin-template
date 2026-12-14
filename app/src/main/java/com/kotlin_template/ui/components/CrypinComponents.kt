package com.kotlin_template.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kotlin_template.R
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.model.MainTab
import com.kotlin_template.ui.theme.BitcoinOrange
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.DashBlue
import com.kotlin_template.ui.theme.EthereumIndigo
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import com.kotlin_template.ui.theme.PepeGreen
import com.kotlin_template.ui.theme.SolanaCyan
import com.kotlin_template.ui.theme.SolanaViolet
import com.kotlin_template.ui.theme.TracPurple
import com.kotlin_template.ui.theme.UsdcBlue
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CrypinBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val bgColor = MaterialTheme.colorScheme.background
    val ext = CrypinTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ext.glowMid.copy(alpha = if (ext.isDark) 0.55f else 0.70f),
                        ext.glowDeep.copy(alpha = if (ext.isDark) 0.25f else 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.72f, size.height * 0.06f),
                    radius = size.width * 1.1f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ext.glowDeep.copy(alpha = if (ext.isDark) 0.35f else 0.45f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.75f,
                )
            )
        }
        content()
    }
}

@Composable
fun CrypinStarburstLogo(
    size: Dp = 28.dp,
    tint: Color = MaterialTheme.colorScheme.onBackground,
    centerColor: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.46f
        val innerR = this.size.minDimension * 0.16f
        val strokeW = this.size.minDimension * 0.11f

        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val startX = cx + (innerR * cos(angle)).toFloat()
            val startY = cy + (innerR * sin(angle)).toFloat()
            val endX = cx + (outerR * cos(angle)).toFloat()
            val endY = cy + (outerR * sin(angle)).toFloat()
            drawLine(
                color = tint,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeW,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(
            color = centerColor,
            radius = this.size.minDimension * 0.11f,
            center = Offset(cx, cy),
        )
    }
}

@Composable
fun TokenBadge(
    tokenId: String,
    symbol: String,
    imageUrl: String? = null,
    size: Dp = 40.dp,
) {
    if (!imageUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = "$symbol logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            loading = {
                FallbackTokenEmblem(tokenId = tokenId, symbol = symbol, size = size)
            },
            error = {
                FallbackTokenEmblem(tokenId = tokenId, symbol = symbol, size = size)
            },
        )
    } else {
        FallbackTokenEmblem(tokenId = tokenId, symbol = symbol, size = size)
    }
}

@Composable
private fun FallbackTokenEmblem(
    tokenId: String,
    symbol: String,
    size: Dp,
) {
    val bgColor = when (tokenId) {
        "bitcoin" -> BitcoinOrange
        "ethereum" -> EthereumIndigo
        "solana" -> Color(0xFF14181C)
        "usd-coin", "usdc" -> UsdcBlue
        "origintrail" -> Color(0xFF231F36)
        "dash" -> DashBlue
        "pepe" -> PepeGreen
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        when (tokenId) {
            "solana" -> {
                Canvas(modifier = Modifier.size(size * 0.62f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val barH = h * 0.2f
                    val skew = w * 0.15f
                    val brush = Brush.linearGradient(listOf(SolanaCyan, SolanaViolet))
                    val ys = listOf(h * 0.14f, h * 0.42f, h * 0.70f)
                    ys.forEachIndexed { idx, y ->
                        val path = Path().apply {
                            if (idx % 2 == 0) {
                                moveTo(skew, y)
                                lineTo(w, y)
                                lineTo(w - skew, y + barH)
                                lineTo(0f, y + barH)
                            } else {
                                moveTo(0f, y)
                                lineTo(w - skew, y)
                                lineTo(w, y + barH)
                                lineTo(skew, y + barH)
                            }
                            close()
                        }
                        drawPath(path, brush = brush)
                    }
                }
            }
            "ethereum" -> {
                Canvas(modifier = Modifier.size(size * 0.56f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val topPath = Path().apply {
                        moveTo(w / 2f, 0f)
                        lineTo(w * 0.85f, h * 0.5f)
                        lineTo(w / 2f, h * 0.64f)
                        lineTo(w * 0.15f, h * 0.5f)
                        close()
                    }
                    val bottomPath = Path().apply {
                        moveTo(w / 2f, h * 0.72f)
                        lineTo(w * 0.85f, h * 0.57f)
                        lineTo(w / 2f, h)
                        lineTo(w * 0.15f, h * 0.57f)
                        close()
                    }
                    drawPath(topPath, Color.White)
                    drawPath(bottomPath, Color.White.copy(alpha = 0.75f))
                }
            }
            "origintrail" -> {
                Canvas(modifier = Modifier.size(size * 0.62f)) {
                    drawArc(
                        color = TracPurple,
                        startAngle = 35f,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = Stroke(width = size.toPx() * 0.13f, cap = StrokeCap.Round),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = size.toPx() * 0.08f,
                        center = Offset(this.size.width * 0.78f, this.size.height * 0.36f),
                    )
                }
            }
            else -> {
                val glyph = when (tokenId) {
                    "bitcoin" -> "₿"
                    "usd-coin", "usdc" -> "$"
                    "dash" -> "Đ"
                    else -> symbol.take(1).uppercase()
                }
                Text(
                    text = glyph,
                    color = if (bgColor == MaterialTheme.colorScheme.primaryContainer) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        Color.White
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.44f).sp,
                )
            }
        }
    }
}

@Composable
fun SplitDecimalPrice(
    priceUsd: Double,
    style: TextStyle,
    modifier: Modifier = Modifier,
    integerColor: Color = MaterialTheme.colorScheme.onBackground,
    decimalColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val formatted = formatUsd(priceUsd)
    val dotIndex = formatted.indexOf('.')
    val annotated = buildAnnotatedString {
        if (dotIndex >= 0) {
            withStyle(SpanStyle(color = integerColor)) {
                append(formatted.substring(0, dotIndex))
            }
            withStyle(SpanStyle(color = decimalColor)) {
                append(formatted.substring(dotIndex))
            }
        } else {
            withStyle(SpanStyle(color = integerColor)) {
                append(formatted)
            }
        }
    }
    // Autosizing so prices never wrap mid-number on narrow screens.
    AutosizeText(
        text = annotated,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = integerColor,
        modifier = modifier,
        maxLines = 1,
    )
}

@Composable
fun ChangeIndicatorText(
    changePct: Double,
    style: TextStyle = MaterialTheme.typography.bodySmall,
) {
    val isPositive = changePct >= 0.0
    val ext = CrypinTheme.colors
    val color = if (isPositive) ext.gain else ext.loss
    val arrow = if (isPositive) "↗" else "↘"
    val sign = if (isPositive) "+" else "-"
    val text = String.format(Locale.US, "%s %s%.2f%%", arrow, sign, abs(changePct))
    Text(
        text = text,
        style = style.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Medium),
        color = color,
        maxLines = 1,
        softWrap = false,
    )
}

@Composable
fun FloatingCrypinNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = CrypinTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = ext.navPill,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val bgColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                    val iconTint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bgColor)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        NavTabIcon(
                            tab = tab,
                            tint = iconTint,
                            accentFill = MaterialTheme.colorScheme.primary,
                            filled = selected,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: MainTab,
    tint: Color,
    accentFill: Color,
    filled: Boolean,
) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tab) {
            MainTab.DASHBOARD -> {
                val house = Path().apply {
                    moveTo(w * 0.14f, h * 0.48f)
                    lineTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.48f)
                    lineTo(w * 0.86f, h * 0.86f)
                    lineTo(w * 0.14f, h * 0.86f)
                    close()
                }
                if (filled) {
                    drawPath(house, color = tint)
                    drawCircle(
                        color = accentFill,
                        radius = w * 0.12f,
                        center = Offset(w * 0.5f, h * 0.62f),
                    )
                } else {
                    drawPath(house, color = tint, style = stroke)
                }
            }
            MainTab.MARKETS -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.34f,
                    center = Offset(w * 0.44f, h * 0.44f),
                    style = stroke,
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.68f, h * 0.68f),
                    end = Offset(w * 0.90f, h * 0.90f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                val pulse = Path().apply {
                    moveTo(w * 0.25f, h * 0.48f)
                    lineTo(w * 0.37f, h * 0.36f)
                    lineTo(w * 0.49f, h * 0.52f)
                    lineTo(w * 0.62f, h * 0.34f)
                }
                drawPath(pulse, color = tint, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
            }
            MainTab.SWAP -> {
                drawArc(
                    color = tint,
                    startAngle = -140f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    style = stroke,
                )
                drawArc(
                    color = tint,
                    startAngle = 40f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    style = stroke,
                )
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f))
            }
            MainTab.PORTFOLIO -> {
                val heights = listOf(h * 0.28f, h * 0.50f, h * 0.72f)
                heights.forEach { y ->
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.20f, y - h * 0.08f),
                        size = Size(w * 0.60f, h * 0.16f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else stroke,
                    )
                }
            }
            MainTab.WALLET -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.56f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.58f, h * 0.42f),
                    size = Size(w * 0.30f, h * 0.18f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
    }
}

fun formatUsd(value: Double): String {
    return when {
        value >= 1000.0 -> String.format(Locale.US, "$%,.2f", value)
        value >= 1.0 -> String.format(Locale.US, "$%.2f", value)
        value >= 0.01 -> String.format(Locale.US, "$%.4f", value)
        value > 0.0 -> String.format(Locale.US, "$%.6f", value)
        else -> "$0.00"
    }
}

fun formatCompactUsd(value: Double): String {
    return when {
        value >= 1_000_000_000_000.0 -> String.format(Locale.US, "$%.2fT", value / 1_000_000_000_000.0)
        value >= 1_000_000_000.0 -> String.format(Locale.US, "$%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000.0 -> String.format(Locale.US, "$%.2fM", value / 1_000_000.0)
        value >= 1_000.0 -> String.format(Locale.US, "$%.2fK", value / 1_000.0)
        value > 0.0 -> formatUsd(value)
        else -> "—"
    }
}

fun formatCompactSupply(value: Double?, symbol: String): String {
    if (value == null || value <= 0.0) return "∞ $symbol"
    return when {
        value >= 1_000_000_000.0 -> String.format(Locale.US, "%.2fB %s", value / 1_000_000_000.0, symbol)
        value >= 1_000_000.0 -> String.format(Locale.US, "%.2fM %s", value / 1_000_000.0, symbol)
        value >= 1_000.0 -> String.format(Locale.US, "%.1fK %s", value / 1_000.0, symbol)
        else -> String.format(Locale.US, "%.0f %s", value, symbol)
    }
}

@Composable
fun DataAttributionFooter(
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.data_by_coingecko_api),
            style = MaterialTheme.typography.labelSmall.copy(
                textDecoration = TextDecoration.Underline,
            ),
            color = textColor,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    runCatching { uriHandler.openUri(TailBriefApiService.ATTRIBUTION_URL) }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("coingecko_attribution_link"),
        )
    }
}
