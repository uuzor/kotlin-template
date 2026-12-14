package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kotlin_template.R
import com.kotlin_template.model.ActivityAlertItem
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.CrypinStarburstLogo
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.theme.CrypinTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    var revealed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splash_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "splash_alpha",
    )

    LaunchedEffect(Unit) {
        revealed = true
        delay(1300)
        onFinished()
    }

    CrypinBackdrop(
        modifier = Modifier
            .clickable { onFinished() }
            .testTag("splash_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .scale(scale)
                    .alpha(alpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.size(104.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CrypinStarburstLogo(size = 58.dp)
                    }
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.splash_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .alpha(alpha),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    text = stringResource(R.string.splash_footer_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
fun OnboardingWelcomeScreen(
    isLoading: Boolean,
    onConnectWallet: () -> Unit,
    onContinueGuest: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "orbital")
    val floatOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_offset",
    )
    val ext = CrypinTheme.colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val borderColor = MaterialTheme.colorScheme.outline

    CrypinBackdrop(modifier = Modifier.testTag("onboarding_welcome_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CrypinStarburstLogo(size = 22.dp)
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                TextButton(
                    onClick = onContinueGuest,
                    enabled = !isLoading,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button"),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.18f), Color.Transparent),
                        ),
                        radius = size.minDimension / 2f,
                    )
                    drawCircle(
                        color = borderColor.copy(alpha = 0.7f),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    drawCircle(
                        color = borderColor.copy(alpha = 0.45f),
                        radius = size.minDimension * 0.28f,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.45f)),
                    modifier = Modifier.size(76.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CrypinStarburstLogo(size = 42.dp)
                    }
                }

                Box(modifier = Modifier.offset(x = (-92).dp, y = (-58 + floatOffset).dp)) {
                    FloatingOrbBadge(tokenId = "solana", symbol = "SOL")
                }
                Box(modifier = Modifier.offset(x = 88.dp, y = (-68 - floatOffset).dp)) {
                    FloatingOrbBadge(tokenId = "bitcoin", symbol = "BTC")
                }
                Box(modifier = Modifier.offset(x = (-96).dp, y = (54 - floatOffset).dp)) {
                    FloatingOrbBadge(tokenId = "ethereum", symbol = "ETH")
                }
                Box(modifier = Modifier.offset(x = 92.dp, y = (46 + floatOffset).dp)) {
                    FloatingOrbBadge(tokenId = "usd-coin", symbol = "USDC")
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.offset(y = 104.dp),
                ) {
                    Text(
                        text = "SOL ⇄ USDC",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_welcome_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.onboarding_welcome_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = onConnectWallet,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("onboarding_connect_wallet_button"),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_connect_wallet),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                OutlinedButton(
                    onClick = onContinueGuest,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("onboarding_guest_button"),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_explore_fake_wallet),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Text(
                    text = stringResource(R.string.onboarding_terms_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun FloatingOrbBadge(tokenId: String, symbol: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 4.dp,
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            TokenBadge(tokenId = tokenId, symbol = symbol, size = 36.dp)
        }
    }
}

@Composable
fun OnboardingAlertsScreen(
    previewAlerts: List<ActivityAlertItem>,
    onEnableAlerts: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = CrypinTheme.colors
    CrypinBackdrop(modifier = Modifier.testTag("onboarding_alerts_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss() }
                        .testTag("alerts_close_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✕",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                BellVectorIcon(tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text(
                            text = stringResource(R.string.onboarding_alerts_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.onboarding_alerts_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                previewAlerts.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TokenBadge(
                                tokenId = item.tokenId,
                                symbol = item.tokenId.take(3).uppercase(),
                                size = 38.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = item.timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textTertiary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = onEnableAlerts,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("alerts_enable_button"),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_enable_alerts),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("alerts_later_button"),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_maybe_later),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BellVectorIcon(tint: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.65f)
            lineTo(w * 0.25f, h * 0.42f)
            cubicTo(w * 0.25f, h * 0.20f, w * 0.75f, h * 0.20f, w * 0.75f, h * 0.42f)
            lineTo(w * 0.75f, h * 0.65f)
            lineTo(w * 0.85f, h * 0.76f)
            lineTo(w * 0.15f, h * 0.76f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        drawLine(
            color = tint,
            start = Offset(w * 0.42f, h * 0.85f),
            end = Offset(w * 0.58f, h * 0.85f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun OnboardingPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        OnboardingWelcomeScreen(isLoading = false, onConnectWallet = {}, onContinueGuest = {})
    }
}

@Preview(name = "Onboarding · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun OnboardingPreviewContentPreview320() {
    OnboardingPreviewContent()
}

@Preview(name = "Onboarding · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun OnboardingPreviewContentPreview411() {
    OnboardingPreviewContent()
}

@Preview(name = "Onboarding · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun OnboardingPreviewContentPreview600() {
    OnboardingPreviewContent()
}

@Composable
private fun SplashPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        SplashScreen(onFinished = {})
    }
}

@Preview(name = "Splash · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun SplashPreviewContentPreview320() {
    SplashPreviewContent()
}

@Preview(name = "Splash · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun SplashPreviewContentPreview411() {
    SplashPreviewContent()
}

@Preview(name = "Splash · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun SplashPreviewContentPreview600() {
    SplashPreviewContent()
}

// endregion
