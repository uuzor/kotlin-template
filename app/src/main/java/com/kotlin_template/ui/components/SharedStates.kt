package com.kotlin_template.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import com.kotlin_template.ui.theme.CrypinTheme

/** Pulsing placeholder block used for loading skeletons. */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = CrypinTheme.dimens.cornerMedium,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmerAlpha",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha)),
    )
}

/** A column of shimmer rows matching list-row rhythm. */
@Composable
fun ShimmerRows(
    count: Int = 3,
    modifier: Modifier = Modifier,
) {
    val spacing = CrypinTheme.spacing
    val dimens = CrypinTheme.dimens
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        repeat(count) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.tokenRowMinHeight),
            )
        }
    }
}

/** Consistent empty state for every list. */
@Composable
fun EmptyState(
    title: String,
    message: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Info,
) {
    val spacing = CrypinTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xxl, horizontal = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppIcon(
            imageVector = icon,
            contentDescription = null,
            containerSize = CrypinTheme.iconSizes.containerSmall,
            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
            )
        }
    }
}

/** Consistent error state with optional retry. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    val spacing = CrypinTheme.spacing
    val ext = CrypinTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xxl, horizontal = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppIcon(
            imageVector = Icons.Rounded.Warning,
            contentDescription = null,
            containerSize = CrypinTheme.iconSizes.containerSmall,
            backgroundColor = ext.loss.copy(alpha = 0.15f),
            tint = ext.loss,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.loss,
            textAlign = TextAlign.Center,
            maxLines = 3,
        )
        if (onRetry != null) {
            TextButton(onClick = onRetry) {
                Text(text = "Retry", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
