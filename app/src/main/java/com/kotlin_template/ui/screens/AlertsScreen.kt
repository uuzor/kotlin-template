package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.kotlin_template.WalletUiState
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.model.IntelTab
import com.kotlin_template.ui.components.AppIcon
import com.kotlin_template.ui.components.EmptyState
import com.kotlin_template.ui.components.SpreadBadge
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import java.util.Locale

/**
 * Alerts tab: backend price/guard rules grouped by type, plus Holder Guard
 * detections, RWA spreads, Smart Money signals and the latest Safety Check
 * result. Every group links into the Intelligence Hub (max 2 taps).
 */
@Composable
fun AlertsTabScreen(
    state: WalletUiState,
    onOpenIntelTab: (IntelTab) -> Unit,
    onOpenToken: (String) -> Unit,
    onRefreshAlerts: () -> Unit,
    onDeleteAlert: (String) -> Unit,
    onOpenSafetyCheck: () -> Unit,
    onOpenQrScanner: () -> Unit,
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val priceAlerts = state.backendAlerts.filter {
        it.type == "price_above" || it.type == "price_below"
    }
    val guardRules = state.backendAlerts.filter {
        it.type != "price_above" && it.type != "price_below"
    }
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("alerts_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            start = dimens.screenHorizontalPadding,
            end = dimens.screenHorizontalPadding,
            top = spacing.md,
            bottom = dimens.mainBottomContentPadding + navBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidth),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                AppIcon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh alerts",
                    containerSize = CrypinTheme.iconSizes.containerMedium,
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onRefreshAlerts,
                    testTag = "alerts_refresh_button",
                )
            }
        }

        item {
            AlertGroupHeader(title = "Price Alerts", count = priceAlerts.size)
        }
        if (priceAlerts.isEmpty()) {
            item {
                EmptyState(
                    title = "No price alerts yet",
                    message = "Tap the bell on a token to create a price alert.",
                    modifier = Modifier.widthIn(max = dimens.contentMaxWidth),
                )
            }
        } else {
            items(priceAlerts, key = { "price_alert_${it.id}" }) { rule ->
                BackendRuleRow(
                    rule = rule,
                    onClick = { onOpenToken(rule.address) },
                    onDelete = { onDeleteAlert(rule.id) },
                    modifier = Modifier.widthIn(max = dimens.contentMaxWidth),
                )
            }
        }

        item {
            AlertGroupHeader(
                title = "Holder Guard",
                count = state.holderGuardAlerts.size + guardRules.size,
            )
        }
        items(state.holderGuardAlerts, key = { "guard_${it.id}" }) { alert ->
            Surface(
                shape = RoundedCornerShape(dimens.cornerMedium),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidth)
                    .clip(RoundedCornerShape(dimens.cornerMedium))
                    .clickable { onOpenIntelTab(IntelTab.HOLDER_GUARD) }
                    .testTag("alerts_guard_${alert.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = spacing.lg, vertical = spacing.md)
                        .heightIn(min = dimens.tokenRowMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    TokenBadge(
                        tokenId = alert.tokenId,
                        symbol = alert.symbol,
                        size = CrypinTheme.iconSizes.tokenBadge,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${alert.symbol} • ${alert.severityLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = alert.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        items(guardRules, key = { "guard_rule_${it.id}" }) { rule ->
            BackendRuleRow(
                rule = rule,
                onClick = { onOpenIntelTab(IntelTab.HOLDER_GUARD) },
                onDelete = { onDeleteAlert(rule.id) },
                modifier = Modifier.widthIn(max = dimens.contentMaxWidth),
            )
        }
        if (state.holderGuardAlerts.isEmpty() && guardRules.isEmpty()) {
            item {
                EmptyState(
                    title = "Holder Guard is quiet",
                    message = "No mint/freeze, holder-concentration or liquidity alerts.",
                    modifier = Modifier.widthIn(max = dimens.contentMaxWidth),
                )
            }
        }

        item {
            AlertGroupHeader(
                title = "RWA Spreads",
                count = state.rwaItems.count { it.isAlertArmed },
            )
        }
        items(state.rwaItems, key = { "rwa_${it.id}" }) { item ->
            Surface(
                shape = RoundedCornerShape(dimens.cornerMedium),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidth)
                    .clip(RoundedCornerShape(dimens.cornerMedium))
                    .clickable { onOpenIntelTab(IntelTab.RWA_DIVERGENCE) }
                    .testTag("alerts_rwa_${item.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = spacing.lg, vertical = spacing.md)
                        .heightIn(min = dimens.tokenRowMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    TokenBadge(
                        tokenId = item.coinGeckoId,
                        symbol = item.symbol,
                        size = CrypinTheme.iconSizes.tokenBadge,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.symbol} • ${formatUsd(item.onchainPriceUsd)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    SpreadBadge(spreadPct = item.spreadPct)
                }
            }
        }

        item {
            AlertGroupHeader(title = "Smart Money", count = state.smartMoneySignals.size)
        }
        items(state.smartMoneySignals, key = { "sm_${it.id}" }) { signal ->
            Surface(
                shape = RoundedCornerShape(dimens.cornerMedium),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dimens.contentMaxWidth)
                    .clip(RoundedCornerShape(dimens.cornerMedium))
                    .clickable { onOpenIntelTab(IntelTab.SMART_MONEY) }
                    .testTag("alerts_smart_${signal.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = spacing.lg, vertical = spacing.md)
                        .heightIn(min = dimens.tokenRowMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    TokenBadge(
                        tokenId = signal.tokenId,
                        symbol = signal.symbol,
                        size = CrypinTheme.iconSizes.tokenBadge,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${signal.traderLabel} ${signal.action} ${signal.symbol}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${formatUsd(signal.amountUsd)} • ${signal.txTimeAgo} • signal only",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        item {
            AlertGroupHeader(title = "Safety Check Results", count = if (state.activeSecurityReport != null) 1 else 0)
        }
        val report = state.activeSecurityReport
        if (report != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(dimens.cornerMedium),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = dimens.contentMaxWidth)
                        .clip(RoundedCornerShape(dimens.cornerMedium))
                        .clickable { onOpenSafetyCheck() }
                        .testTag("alerts_safety_result"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${report.symbol} safety score ${report.securityScore.toInt()}/100",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = report.oneLine.ifBlank { report.verdict },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = dimens.contentMaxWidth),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    EmptyState(
                        title = "No safety checks yet",
                        message = "Audit any mint, wallet or Solana Pay QR before you trade it.",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedButton(
                            onClick = onOpenSafetyCheck,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Open Safety Check", maxLines = 1)
                        }
                        Button(
                            onClick = onOpenQrScanner,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Scan to check", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertGroupHeader(title: String, count: Int) {
    val spacing = CrypinTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
            .padding(top = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun BackendRuleRow(
    rule: TailBriefAlertRule,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val symbol = rule.symbol.ifBlank { rule.address.take(4) }
    val thresholdText = rule.threshold?.let {
        String.format(Locale.US, " • %.2f", it)
    } ?: ""
    Surface(
        shape = RoundedCornerShape(dimens.cornerMedium),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.cornerMedium))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(start = spacing.lg, end = spacing.sm, top = spacing.md, bottom = spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            TokenBadge(
                tokenId = rule.address,
                symbol = symbol,
                size = CrypinTheme.iconSizes.tokenBadge,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${rule.type.replace('_', ' ')}$thresholdText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AppIcon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete alert for $symbol",
                tint = CrypinTheme.colors.loss,
                onClick = onDelete,
            )
        }
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun AlertsPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        AlertsTabScreen(state = WalletUiState(), onOpenIntelTab = {}, onOpenToken = {}, onRefreshAlerts = {}, onDeleteAlert = {}, onOpenSafetyCheck = {}, onOpenQrScanner = {})
    }
}

@Preview(name = "Alerts · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun AlertsPreviewContentPreview320() {
    AlertsPreviewContent()
}

@Preview(name = "Alerts · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun AlertsPreviewContentPreview411() {
    AlertsPreviewContent()
}

@Preview(name = "Alerts · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun AlertsPreviewContentPreview600() {
    AlertsPreviewContent()
}

// endregion
