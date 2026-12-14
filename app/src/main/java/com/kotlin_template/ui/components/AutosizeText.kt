package com.kotlin_template.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily

/**
 * Shrink-to-fit text: measures the layout and steps the font size down
 * until the text fits on one line. Used for prices/amounts so they can
 * **never** wrap to a second line (the "$1,47 / 3.9 / 3" bug).
 */
@Composable
fun AutosizeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
    useMonoFont: Boolean = false,
) {
    AutosizeText(
        text = AnnotatedString(text),
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines,
        textAlign = textAlign,
        useMonoFont = useMonoFont,
    )
}

@Composable
fun AutosizeText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
    useMonoFont: Boolean = false,
) {
    val baseStyle = if (useMonoFont) {
        style.copy(fontFamily = JetBrainsMonoFontFamily)
    } else {
        style
    }
    var shrinkFactor by remember(text.text, baseStyle.fontSize) { mutableStateOf(1f) }
    val effectiveStyle = if (baseStyle.fontSize == TextUnit.Unspecified) {
        baseStyle
    } else {
        baseStyle.copy(fontSize = baseStyle.fontSize * shrinkFactor)
    }
    Text(
        text = text,
        modifier = modifier,
        style = effectiveStyle,
        color = color,
        maxLines = maxLines,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = textAlign,
        onTextLayout = { result ->
            if (result.didOverflowWidth && shrinkFactor > 0.45f) {
                shrinkFactor = (shrinkFactor - 0.08f).coerceAtLeast(0.45f)
            }
        },
    )
}

/** Single-line, autosizing USD price. */
@Composable
fun AutosizePriceText(
    priceUsd: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = MaterialTheme.colorScheme.onBackground,
    textAlign: TextAlign = TextAlign.Start,
) {
    AutosizeText(
        text = formatUsd(priceUsd),
        modifier = modifier,
        style = style,
        color = color,
        maxLines = 1,
        textAlign = textAlign,
        useMonoFont = true,
    )
}
