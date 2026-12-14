package com.kotlin_template.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale
import kotlin.math.abs

/**
 * RWA spread badge: pool price vs off-chain reference price.
 * Colour scale: green under 1%, amber from 1% to 3%, red beyond.
 * Tapping the badge opens alert setup (handled by the caller).
 */
@Composable
fun SpreadBadge(
    spreadPct: Double,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val ext = CrypinTheme.colors
    val spacing = CrypinTheme.spacing
    val absPct = abs(spreadPct)
    val container: Color
    val content: Color
    when {
        absPct < 1.0 -> {
            container = ext.gain.copy(alpha = 0.16f)
            content = ext.gain
        }
        absPct < 3.0 -> {
            container = Color(0xFFF59E0B).copy(alpha = 0.18f)
            content = if (ext.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
        }
        else -> {
            container = ext.loss.copy(alpha = 0.16f)
            content = ext.loss
        }
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        modifier = if (onClick != null) {
            modifier.clickable { onClick() }
        } else {
            modifier
        },
    ) {
        Text(
            text = String.format(Locale.US, "%+.2f%%", spreadPct),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
            ),
            color = content,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
        )
    }
}
