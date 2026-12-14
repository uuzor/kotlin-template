package com.kotlin_template.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.kotlin_template.model.HolderGuardSettings
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.ui.theme.CrypinTheme

/**
 * Holder Guard one-tap enable sheet: monitors on-chain safety score,
 * top-10 holder concentration and pool liquidity, with push-alert
 * thresholds (prefilled from current settings) and a Save action that
 * persists settings + creates the backend alert rules.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolderGuardSheet(
    token: TokenMarketInfo,
    settings: HolderGuardSettings,
    securityReport: TokenSecurityReport?,
    onDismiss: () -> Unit,
    onSave: (HolderGuardSettings) -> Unit,
) {
    val spacing = CrypinTheme.spacing
    val dimens = CrypinTheme.dimens
    val sizes = CrypinTheme.iconSizes
    val haptic = LocalHapticFeedback.current

    var guardOn by remember(token.id) {
        mutableStateOf(settings.watchMintFreezeAuthority || settings.watchTop10Jump)
    }
    var watchAuthorities by remember(token.id) { mutableStateOf(settings.watchMintFreezeAuthority) }
    var watchTop10 by remember(token.id) { mutableStateOf(settings.watchTop10Jump) }
    var requireBiometric by remember(token.id) {
        mutableStateOf(settings.requireBiometricForFlaggedExit)
    }
    var liquidityThreshold by remember(token.id) {
        mutableStateOf(settings.liquidityDropThresholdPct.toString())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Holder Guard",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                    )
                    Text(
                        text = "${token.name} (${token.symbol}) • push alerts on safety changes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AppIcon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Holder Guard",
                    containerSize = sizes.containerSmall,
                    glyphSize = sizes.glyphInline,
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onDismiss,
                )
            }

            Surface(
                shape = RoundedCornerShape(dimens.cornerMedium),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    GuardMonitorRow(
                        label = "Safety score",
                        value = securityReport?.let {
                            "${it.securityScore.toInt()}/100 • ${it.verdict}"
                        } ?: "—",
                    )
                    GuardMonitorRow(
                        label = "Top-10 holders",
                        value = securityReport?.let {
                            String.format(java.util.Locale.US, "%.1f%%", it.top10HoldersPct)
                        } ?: "—",
                    )
                    GuardMonitorRow(
                        label = "Pool liquidity",
                        value = securityReport?.let {
                            formatCompactUsd(it.poolLiquidityUsd)
                        } ?: "—",
                    )
                    GuardMonitorRow(
                        label = "Mint / freeze authority",
                        value = securityReport?.let {
                            if (it.mintAuthorityEnabled || it.freezeAuthorityEnabled) {
                                "Active — review"
                            } else {
                                "Revoked"
                            }
                        } ?: "—",
                    )
                }
            }

            GuardToggleRow(
                title = "Holder Guard",
                subtitle = "Monitor safety score, holders and liquidity",
                checked = guardOn,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    guardOn = it
                },
            )
            GuardToggleRow(
                title = "Mint / freeze authority changes",
                subtitle = "Alert if authorities change on-chain",
                checked = watchAuthorities,
                onCheckedChange = { watchAuthorities = it },
                enabled = guardOn,
            )
            GuardToggleRow(
                title = "Top-10 holder concentration jump",
                subtitle = "Alert on unhealthy holder concentration",
                checked = watchTop10,
                onCheckedChange = { watchTop10 = it },
                enabled = guardOn,
            )

            OutlinedTextField(
                value = liquidityThreshold,
                onValueChange = { liquidityThreshold = it.filter { c -> c.isDigit() } },
                label = { Text("Liquidity drop threshold (%)", maxLines = 1) },
                singleLine = true,
                enabled = guardOn,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            GuardToggleRow(
                title = "Biometric gate for flagged exits",
                subtitle = "Require confirmation before selling flagged tokens",
                checked = requireBiometric,
                onCheckedChange = { requireBiometric = it },
                enabled = guardOn,
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(
                        HolderGuardSettings(
                            watchMintFreezeAuthority = guardOn && watchAuthorities,
                            watchTop10Jump = guardOn && watchTop10,
                            liquidityDropThresholdPct = (
                                liquidityThreshold.toIntOrNull() ?: 20
                                ).coerceIn(1, 90),
                            requireBiometricForFlaggedExit = guardOn && requireBiometric,
                        ),
                    )
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimens.touchTargetMin),
            ) {
                Text("Save Holder Guard", maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun GuardMonitorRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun GuardToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val spacing = CrypinTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Switch(
            checked = checked && enabled,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/**
 * Exit Planner sheet: best pool to sell into, slippage per pool, estimated
 * exit time, recent trade volume and total exit cost for the user's holdings.
 * (Home-screen widget for this is a deliberate follow-up, not built here.)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitPlannerSheet(
    token: TokenMarketInfo,
    securityReport: TokenSecurityReport?,
    onDismiss: () -> Unit,
    onOpenSafetyCheck: () -> Unit,
) {
    val spacing = CrypinTheme.spacing
    val dimens = CrypinTheme.dimens
    val sizes = CrypinTheme.iconSizes
    val pools = securityReport?.pools.orEmpty()
    val bestPool = pools.firstOrNull { it.isRecommended }
        ?: pools.minByOrNull { it.estimatedSlippagePct }
    val holdingsValueUsd = token.holdingsValueUsd
    val exitCostPct = bestPool?.estimatedSlippagePct ?: 0.0
    val exitCostUsd = holdingsValueUsd * exitCostPct / 100.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Exit Planner",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                    )
                    Text(
                        text = "${token.symbol} • ${formatUsd(token.priceUsd)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                AppIcon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Exit Planner",
                    containerSize = sizes.containerSmall,
                    glyphSize = sizes.glyphInline,
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onDismiss,
                )
            }

            Surface(
                shape = RoundedCornerShape(dimens.cornerMedium),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    GuardMonitorRow(
                        label = "Your holdings",
                        value = "${String.format(java.util.Locale.US, "%,.4f", token.holdingsAmount)} ${token.symbol}",
                    )
                    GuardMonitorRow(
                        label = "Holdings value",
                        value = formatUsd(holdingsValueUsd),
                    )
                    GuardMonitorRow(
                        label = "Best pool",
                        value = bestPool?.let { "${it.dexName} • ${it.poolName}" } ?: "—",
                    )
                    GuardMonitorRow(
                        label = "Est. exit cost",
                        value = String.format(
                            java.util.Locale.US,
                            "%s (%.2f%%)",
                            formatUsd(exitCostUsd),
                            exitCostPct,
                        ),
                    )
                    GuardMonitorRow(
                        label = "Est. net received",
                        value = formatUsd((holdingsValueUsd - exitCostUsd).coerceAtLeast(0.0)),
                    )
                    GuardMonitorRow(
                        label = "24h trade volume",
                        value = formatCompactUsd(token.volume24hUsd),
                    )
                }
            }

            if (pools.isEmpty()) {
                Text(
                    text = "Run a safety check to load live pool quotes for this token.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                )
                Button(
                    onClick = onOpenSafetyCheck,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = dimens.touchTargetMin),
                ) {
                    Text("Run safety check", maxLines = 1, softWrap = false)
                }
            } else {
                Text(
                    text = "Pools by estimated slippage",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                pools.sortedBy { it.estimatedSlippagePct }.forEach { pool ->
                    Surface(
                        shape = RoundedCornerShape(dimens.cornerMedium),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${pool.dexName} • ${pool.poolName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (pool.isRecommended) {
                                    Text(
                                        text = "Best",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    "Liquidity %s • slippage %.2f%% • ~%.1f min to exit",
                                    formatCompactUsd(pool.liquidityUsd),
                                    pool.estimatedSlippagePct,
                                    pool.estimatedExitMinutes,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Intentionally no home-screen widget here (optional later step).
        }
    }
}
