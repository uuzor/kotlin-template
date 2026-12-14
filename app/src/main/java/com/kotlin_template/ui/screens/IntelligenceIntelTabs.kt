package com.kotlin_template.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kotlin_template.WalletUiState
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.SmartMoneySignal
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import com.kotlin_template.widget.CrypinWidgetSnapshot
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
fun LazyListScope.exitPlannerTabItems(
    state: WalletUiState,
    onLaunchExitWizard: (String) -> Unit,
    onShowWidgetPreview: () -> Unit,
) {
    item {
        val context = LocalContext.current
        val backend = remember(context) { TailBriefApiService(context) }
        val ext = CrypinTheme.colors
        val heldTokens = state.tokens.filter { it.holdingsAmount > 0.0 }.ifEmpty { state.tokens.take(4) }
        var selectedId by remember { mutableStateOf(heldTokens.first().id) }
        var dropdownExpanded by remember { mutableStateOf(false) }
        val token = heldTokens.firstOrNull { it.id == selectedId } ?: heldTokens.first()
        var sellAmountInput by remember(token.id) {
            mutableStateOf(
                String.format(Locale.US, "%.4f", if (token.holdingsAmount > 0) token.holdingsAmount else 1.0)
            )
        }
        val sellQty = sellAmountInput.toDoubleOrNull() ?: 0.0
        val sellUsd = sellQty * token.priceUsd
        val pools = remember(token.id, sellUsd, backend) {
            backend.buildDerivedPools(
                symbol = token.symbol,
                totalLiquidityUsd = maxOf(140_000.0, token.volume24hUsd * 0.08),
                volume24hUsd = maxOf(250_000.0, token.volume24hUsd),
                sellUsd = maxOf(100.0, sellUsd),
            )
        }
        val bestPool = pools.firstOrNull { it.isRecommended } ?: pools.first()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Exit Planner — Realistic Sell Cost",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                    ) {
                        OutlinedTextField(
                            value = "${token.name} (${token.symbol}) • Bal ${String.format(Locale.US, "%.4f", token.holdingsAmount)}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Position to Exit") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                        ) {
                            heldTokens.forEach { candidate ->
                                DropdownMenuItem(
                                    text = { Text("${candidate.name} (${candidate.symbol}) — ${formatUsd(candidate.holdingsValueUsd)}") },
                                    onClick = {
                                        selectedId = candidate.id
                                        dropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sellAmountInput,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) {
                                sellAmountInput = next
                            }
                        },
                        label = { Text("Exit Amount (${token.symbol})") },
                        suffix = { Text(formatUsd(sellUsd)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exit_planner_amount_input"),
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Best Exit Pool: ${bestPool.dexName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Est. Slippage: %.2f%% • Fill Time: ~%.1f min • Net: %s",
                                    bestPool.estimatedSlippagePct,
                                    bestPool.estimatedExitMinutes,
                                    formatUsd(sellUsd * (1.0 - (bestPool.estimatedSlippagePct + bestPool.feePct) / 100.0)),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            // Pool Slippage Table
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text("Pool", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.2f))
                        Text("Liquidity", style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                        Text("Slip / Time", style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    pools.forEachIndexed { idx, pool ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = pool.dexName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (pool.isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                )
                                Text(pool.poolName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = formatCompactUsd(pool.liquidityUsd),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f),
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f%%\n~%.1fm", pool.estimatedSlippagePct, pool.estimatedExitMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = if (pool.estimatedSlippagePct > 3.0) ext.loss else ext.gain,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (idx < pools.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onShowWidgetPreview,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Widget")
                }
                Button(
                    onClick = { onLaunchExitWizard(token.id) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("exit_planner_sign_button"),
                ) {
                    Text("Exit via Wallet")
                }
            }
        }
    }
}

fun LazyListScope.rwaDivergenceTabItems(
    state: WalletUiState,
    onRefreshRwa: () -> Unit,
    onToggleRwaAlert: (String) -> Unit,
    onTestDivergenceAlert: (RwaDivergenceItem) -> Unit,
    onTradeRwaSpread: (RwaDivergenceItem) -> Unit,
    onShowWidgetPreview: () -> Unit,
) {
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tokenized Stocks & RWA Spreads",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Solana on-chain pool price vs off-chain reference asset.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onRefreshRwa, shape = RoundedCornerShape(50)) {
                    Text("↻ Sync")
                }
                OutlinedButton(onClick = onShowWidgetPreview, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Rounded.Widgets, contentDescription = "Widget", modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                }
            }
        }
    }

    items(state.rwaItems, key = { it.id }) { item ->
        val ext = CrypinTheme.colors
        val spreadColor = if (item.isDiscount) ext.gain else ext.loss
        val spreadWord = if (item.isDiscount) "Discount" else "Premium"
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                1.dp,
                if (item.isAlertTriggered) spreadColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.symbol} • ${item.category}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = spreadColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = String.format(Locale.US, "%+.2f%% %s", item.spreadPct, spreadWord),
                            style = MaterialTheme.typography.labelMedium,
                            color = spreadColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Onchain: ${formatUsd(item.onchainPriceUsd)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFontFamily,
                    )
                    Text(
                        text = "Ref: ${formatUsd(item.referencePriceUsd)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Liq ${formatCompactUsd(item.poolLiquidityUsd)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Switch(
                            checked = item.isAlertArmed,
                            onCheckedChange = { onToggleRwaAlert(item.id) },
                        )
                        Text(
                            text = "Alert ≥ ${item.alertThresholdPct}%",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onTestDivergenceAlert(item) },
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = "Push Alert", modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                        }
                        Button(
                            onClick = { onTradeRwaSpread(item) },
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("Trade Spread")
                        }
                    }
                }
            }
        }
    }
}

fun LazyListScope.smartMoneyTabItems(
    state: WalletUiState,
    onTestSmartMoneyAlert: (SmartMoneySignal) -> Unit,
    onOpenToken: (String) -> Unit,
) {
    item {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
        ) {
            Text(
                text = "Smart Money Signals — Observational on-chain activity on top traders for tokens you hold. Not investment or copy-trading advice.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
            )
        }
    }

    items(state.smartMoneySignals, key = { it.id }) { signal ->
        val context = LocalContext.current
        val ext = CrypinTheme.colors
        val actionColor = if (signal.action == "BUY") ext.gain else ext.loss
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TokenBadge(tokenId = signal.tokenId, symbol = signal.symbol, size = 34.dp)
                        Column {
                            Text(signal.traderLabel, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${signal.traderAddress} • ${signal.txTimeAgo}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = actionColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "${signal.action} ${formatCompactUsd(signal.amountUsd)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = actionColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                Text(
                    text = String.format(
                        Locale.US,
                        "Trader realized PnL: +%.1f%% • Token: %s",
                        signal.realizedPnlPct,
                        signal.symbol,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { CrypinShareHelper.shareSmartMoneySignal(context, signal) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Share Card")
                    }
                    OutlinedButton(
                        onClick = { onTestSmartMoneyAlert(signal) },
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = "Push Alert", modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                    }
                    Button(
                        onClick = { onOpenToken(signal.tokenId) },
                        shape = RoundedCornerShape(50),
                    ) {
                        Text("Inspect")
                    }
                }
            }
        }
    }
}

/**
 * Progressive Disclosure Modal Bottom Sheet for Home-Screen Widget Approval & Pinning.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetApprovalSheet(
    snapshot: CrypinWidgetSnapshot,
    onDismiss: () -> Unit,
    onRefreshAndPin: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var step by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (step == 0) "Step 1 › Home Widget Preview" else "Step 2 › Confirm & Pin Widget",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            // Live Dark Bento Widget Preview Card matching Screenshot 1 aesthetic
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0E1311),
                border = BorderStroke(1.dp, Color(0xFF26302C)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Crypin Portfolio", style = MaterialTheme.typography.labelSmall, color = Color(0xFF96A39D))
                            Text(
                                formatUsd(snapshot.portfolioTotalUsd),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontFamily = JetBrainsMonoFontFamily,
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFF17201C)) {
                            Text(
                                "↻ ${snapshot.updatedAtLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF22E584),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF17201C),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${snapshot.watchedSymbol} Spot", style = MaterialTheme.typography.labelSmall, color = Color(0xFF96A39D))
                                Text(formatUsd(snapshot.watchedPriceUsd), style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text(
                                    String.format(Locale.US, "%+.2f%%", snapshot.watchedChangePct),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (snapshot.watchedChangePct >= 0) Color(0xFF22E584) else Color(0xFFE55B5B),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF17201C),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${snapshot.largestPositionSymbol} Exit Cost", style = MaterialTheme.typography.labelSmall, color = Color(0xFF96A39D))
                                Text(
                                    String.format(Locale.US, "~%.2f%% slip", snapshot.largestExitCostPct),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                )
                                Text(snapshot.rwaSpreadLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF22E584))
                            }
                        }
                    }
                }
            }

            if (step == 0) {
                Text(
                    text = "Displays live market balance, largest position exit slippage, and Solana RWA spread right on your Android launcher.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DataAttributionFooter(modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { step = 1 },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("widget_step_next_button"),
                ) {
                    Text("Continue to Approval")
                }
            } else {
                Text(
                    text = "Syncs current snapshot and asks your Android launcher to pin the Crypin Glance Widget.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DataAttributionFooter(modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { step = 0 },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text("Back")
                    }
                    Button(
                        onClick = {
                            onRefreshAndPin()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("widget_confirm_pin_button"),
                    ) {
                        Text("Pin Widget")
                    }
                }
            }
        }
    }
}
