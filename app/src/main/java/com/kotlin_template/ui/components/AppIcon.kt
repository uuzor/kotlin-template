package com.kotlin_template.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import com.kotlin_template.ui.theme.CrypinTheme

/**
 * The single icon entry point for the app. Guarantees centering: the glyph
 * always sits in a fixed-size Box with [Alignment.Center]. Visual container
 * is 36–40dp (optional soft circular tonal background) with a 20–22dp glyph;
 * when [onClick] is set the touch target expands to >= 44dp around it.
 *
 * Icons should be Material Symbols Rounded / Icons.Rounded (filled,
 * soft-edged glyphs) — never emoji or ad-hoc text glyphs.
 */
@Composable
fun AppIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    containerSize: Dp = CrypinTheme.iconSizes.containerMedium,
    glyphSize: Dp = CrypinTheme.iconSizes.glyph,
    backgroundColor: Color? = null,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
) {
    val touchTarget = CrypinTheme.iconSizes.touchTarget
    var effectiveModifier = modifier
    if (testTag != null) effectiveModifier = effectiveModifier.testTag(testTag)

    val glyph: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(containerSize)
                .clip(CircleShape)
                .background(backgroundColor ?: Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(glyphSize),
            )
        }
    }

    if (onClick != null) {
        val outerSize = if (containerSize > touchTarget) containerSize else touchTarget
        Box(
            modifier = effectiveModifier
                .size(outerSize)
                .clip(CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            glyph()
        }
    } else {
        Box(
            modifier = effectiveModifier.size(containerSize),
            contentAlignment = Alignment.Center,
        ) {
            glyph()
        }
    }
}
