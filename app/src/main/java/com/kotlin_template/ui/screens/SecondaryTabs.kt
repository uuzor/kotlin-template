package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import com.kotlin_template.ui.components.AppIcon
import com.kotlin_template.ui.components.EmptyState
import com.kotlin_template.ui.components.AutosizeText

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kotlin_template.R
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.PortfolioSubTab
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.system.BiometricAuthHelper
import com.kotlin_template.system.CrypinNotificationHelper
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.SplitDecimalPrice
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.wallet.WalletAdapterMode
import com.solanamobile.seekerconnect.WalletAvailability
import com.solanamobile.seekerconnect.compose.SeekerConnectButton
import java.util.Locale

private enum class SwapPickerTarget {
    FROM,
    TO,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwapTabScreen(
    state: WalletUiState,
    onRefreshSwapQuote: (fromTokenId: String, toTokenId: String) -> Unit,
    onExecuteSwap: (fromTokenId: String, toTokenId: String, amountFrom: Double) -> Unit,
) {
    val ext = CrypinTheme.colors
    var fromId by remember { mutableStateOf("solana") }
    var toId by remember { mutableStateOf("usd-coin") }
    var amountInput by remember { mutableStateOf("0.789") }
    var pickerTarget by remember { mutableStateOf<SwapPickerTarget?>(null) }
    var sheetSearchQuery by remember { mutableStateOf("") }

    val fromToken = state.tokens.firstOrNull { it.id == fromId }
        ?: state.tokens.firstOrNull { it.id != toId }
        ?: state.tokens.first()
    val toToken = state.tokens.firstOrNull { it.id == toId && it.id != fromToken.id }
        ?: state.tokens.firstOrNull { it.id != fromToken.id }
        ?: state.tokens.last()

    LaunchedEffect(fromToken.id, toToken.id) {
        onRefreshSwapQuote(fromToken.id, toToken.id)
    }

    val amountFrom = amountInput.toDoubleOrNull() ?: 0.0
    val usdValue = amountFrom * fromToken.priceUsd
    val estimatedOut = if (toToken.priceUsd > 0.0) usdValue / toToken.priceUsd else 0.0
    val exchangeRate = if (toToken.priceUsd > 0.0) fromToken.priceUsd / toToken.priceUsd else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("swap_screen"),
        contentPadding = PaddingValues(start = CrypinTheme.dimens.screenHorizontalPadding, end = CrypinTheme.dimens.screenHorizontalPadding, top = CrypinTheme.spacing.sm, bottom = CrypinTheme.dimens.mainBottomContentPadding + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.action_swap),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onRefreshSwapQuote(fromToken.id, toToken.id) }
                        .testTag("swap_refresh_quote_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (state.isSwapQuoteLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = "↻",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = stringResource(R.string.swap_refresh_quote),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }

        item {
            // "You pay" card using Android native decimal keyboard
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.swap_you_pay),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = String.format(Locale.US, "Bal: %.4f %s", fromToken.holdingsAmount, fromToken.symbol),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (fromToken.holdingsAmount > 0.0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            amountInput = String.format(Locale.US, "%.4f", fromToken.holdingsAmount)
                                        }
                                        .testTag("swap_max_button"),
                                ) {
                                    Text(
                                        text = "MAX",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        ) {
                            if (amountInput.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = ext.textTertiary,
                                )
                            }
                            BasicTextField(
                                value = amountInput,
                                onValueChange = { next ->
                                    if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) {
                                        amountInput = next
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done,
                                ),
                                textStyle = MaterialTheme.typography.displayLarge.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontFeatureSettings = "tnum",
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("swap_amount_input"),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    sheetSearchQuery = ""
                                    pickerTarget = SwapPickerTarget.FROM
                                }
                                .testTag("swap_from_selector"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TokenBadge(
                                    tokenId = fromToken.id,
                                    symbol = fromToken.symbol,
                                    imageUrl = fromToken.imageUrl,
                                    size = 26.dp,
                                )
                                Text(
                                    text = "${fromToken.symbol} ⌄",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SplitDecimalPrice(
                            priceUsd = usdValue,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "1 ${fromToken.symbol} = ${formatUsd(fromToken.priceUsd)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            val newFrom = toToken.id
                            val newTo = fromToken.id
                            fromId = newFrom
                            toId = newTo
                            onRefreshSwapQuote(newFrom, newTo)
                        }
                        .testTag("swap_flip_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "⇅",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.swap_receive),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = String.format(Locale.US, "Bal: %.4f %s", toToken.holdingsAmount, toToken.symbol),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = formatSwapOutput(estimatedOut),
                            style = MaterialTheme.typography.headlineLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    sheetSearchQuery = ""
                                    pickerTarget = SwapPickerTarget.TO
                                }
                                .testTag("swap_to_selector"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TokenBadge(
                                    tokenId = toToken.id,
                                    symbol = toToken.symbol,
                                    imageUrl = toToken.imageUrl,
                                    size = 26.dp,
                                )
                                Text(
                                    text = "${toToken.symbol} ⌄",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SplitDecimalPrice(
                            priceUsd = usdValue,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "1 ${toToken.symbol} = ${formatUsd(toToken.priceUsd)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Live Backend Quote Breakdown Card
        item {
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
                        Text(
                            text = stringResource(R.string.swap_quote_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = state.lastSwapQuoteTimeLabel?.let { "Tail Brief • $it" } ?: "Live Quote",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.swap_rate_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "1 ${fromToken.symbol} ≈ ${formatSwapOutput(exchangeRate)} ${toToken.symbol}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.swap_network_fee_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "~0.000005 SOL ($0.001)",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onExecuteSwap(fromToken.id, toToken.id, amountFrom) },
                enabled = amountFrom > 0.0 && !state.isLoading,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                    .heightIn(min = 54.dp)
                    .testTag("swap_submit_button"),
            ) {
                Text(
                    text = stringResource(R.string.swap_review_sign),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        item {
            DataAttributionFooter(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            )
        }
    }

    pickerTarget?.let { target ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val filteredTokens = remember(state.tokens, sheetSearchQuery) {
            val q = sheetSearchQuery.trim()
            if (q.isEmpty()) {
                state.tokens
            } else {
                state.tokens.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.symbol.contains(q, ignoreCase = true)
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.swap_select_token),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                OutlinedTextField(
                    value = sheetSearchQuery,
                    onValueChange = { sheetSearchQuery = it },
                    placeholder = { Text(stringResource(R.string.swap_search_tokens_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("swap_sheet_search_input"),
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(filteredTokens, key = { "picker_${it.id}" }) { candidate ->
                        val isCurrentlySelected = when (target) {
                            SwapPickerTarget.FROM -> candidate.id == fromToken.id
                            SwapPickerTarget.TO -> candidate.id == toToken.id
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrentlySelected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isCurrentlySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    when (target) {
                                        SwapPickerTarget.FROM -> {
                                            if (candidate.id == toToken.id) {
                                                toId = fromToken.id
                                            }
                                            fromId = candidate.id
                                        }
                                        SwapPickerTarget.TO -> {
                                            if (candidate.id == fromToken.id) {
                                                fromId = toToken.id
                                            }
                                            toId = candidate.id
                                        }
                                    }
                                    pickerTarget = null
                                }
                                .testTag("swap_picker_token_${candidate.id}"),
                        ) {
                            SwapTokenPickerRow(token = candidate)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwapTokenPickerRow(token: TokenMarketInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TokenBadge(
            tokenId = token.id,
            symbol = token.symbol,
            imageUrl = token.imageUrl,
            size = 38.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = token.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (token.holdingsAmount > 0.0) {
                    String.format(Locale.US, "%s • Bal %.4f", token.symbol, token.holdingsAmount)
                } else {
                    token.symbol
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatUsd(token.priceUsd),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onBackground,
            )
            ChangeIndicatorText(changePct = token.change24hPct)
        }
    }
}

@Composable
fun PortfolioTabScreen(
    state: WalletUiState,
    onOpenToken: (String) -> Unit,
    onLaunchExitWizard: (String) -> Unit,
    onShowWidgetPreview: () -> Unit,
    onExportCsv: () -> Unit,
) {
    val context = LocalContext.current
    val ext = CrypinTheme.colors
    var subTab by remember { mutableStateOf(PortfolioSubTab.HOLDINGS) }
    val holdings = state.tokens.filter { it.holdingsAmount > 0.0 }
    val realizedTotal = state.tradeReceipts.sumOf { it.realizedPnlUsd }
    val unrealizedTotal = state.tradeReceipts.sumOf { it.unrealizedPnlUsd }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("portfolio_screen"),
        contentPadding = PaddingValues(start = CrypinTheme.dimens.screenHorizontalPadding, end = CrypinTheme.dimens.screenHorizontalPadding, top = CrypinTheme.spacing.sm, bottom = CrypinTheme.dimens.mainBottomContentPadding + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.portfolio_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    softWrap = false,
                )
                AutosizeText(
                    text = formatUsd(state.portfolioTotalUsd),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Realized PnL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = String.format(Locale.US, "+%s", formatUsd(realizedTotal)),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ext.gain,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Unrealized PnL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = String.format(Locale.US, "+%s", formatUsd(unrealizedTotal)),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ext.gain,
                            )
                        }
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                    .testTag("portfolio_subtab_selector"),
            ) {
                PortfolioSubTab.entries.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = subTab == tab,
                        onClick = { subTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PortfolioSubTab.entries.size,
                        ),
                        modifier = Modifier.testTag("portfolio_tab_${tab.name.lowercase()}"),
                    ) {
                        Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (subTab) {
            PortfolioSubTab.HOLDINGS -> {
                if (holdings.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No holdings yet",
                            message = "Buy or deposit a token and it will appear here.",
                            modifier = Modifier.widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        )
                    }
                }
                items(holdings, key = { "holding_${it.id}" }) { token ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenToken(token.id) }
                            .testTag("portfolio_row_${token.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TokenBadge(
                                tokenId = token.id,
                                symbol = token.symbol,
                                imageUrl = token.imageUrl,
                                size = CrypinTheme.iconSizes.tokenBadge,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = token.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.4f %s", token.holdingsAmount, token.symbol),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                SplitDecimalPrice(
                                    priceUsd = token.holdingsValueUsd,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                ChangeIndicatorText(changePct = token.change24hPct)
                            }
                        }
                    }
                }
            }

            PortfolioSubTab.EXIT_COST -> {
                exitPlannerTabItems(
                    state = state,
                    onLaunchExitWizard = onLaunchExitWizard,
                    onShowWidgetPreview = onShowWidgetPreview,
                )
            }

            PortfolioSubTab.RECEIPTS -> {
                item {
                    OutlinedButton(
                        onClick = onExportCsv,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                            .heightIn(min = 48.dp)
                            .testTag("portfolio_export_csv_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Export All Receipts CSV (Biometric)")
                    }
                }
                items(state.tradeReceipts, key = { it.id }) { receipt ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${receipt.pairLabel} • ${receipt.side}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = receipt.timestampIso,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%.4f %s @ %s • Total %s",
                                    receipt.amountToken,
                                    receipt.symbol,
                                    formatUsd(receipt.priceUsd),
                                    formatUsd(receipt.totalUsd),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Realized ${formatUsd(receipt.realizedPnlUsd)} • Unrealized ${formatUsd(receipt.unrealizedPnlUsd)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.gain,
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { CrypinShareHelper.shareTradeReceipt(context, receipt) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share Receipt", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text("Share", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            DataAttributionFooter(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            )
        }
    }
}

@Composable
fun WalletAdapterTabScreen(
    state: WalletUiState,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAdapterMode: (WalletAdapterMode) -> Unit,
    onConnect: () -> Unit,
    onSignIn: () -> Unit,
    onSignMessage: () -> Unit,
    onDisconnect: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onShowWidgetPreview: () -> Unit,
    onOpenIntelHub: () -> Unit,
    onVoiceAsk: () -> Unit,
) {
    val context = LocalContext.current
    val biometricReady = remember { BiometricAuthHelper.canAuthenticate(context) }
    val notificationsReady = CrypinNotificationHelper.hasNotificationPermission(context)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("wallet_adapter_screen"),
        contentPadding = PaddingValues(start = CrypinTheme.dimens.screenHorizontalPadding, end = CrypinTheme.dimens.screenHorizontalPadding, top = CrypinTheme.spacing.sm, bottom = CrypinTheme.dimens.mainBottomContentPadding + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Text(
                    text = stringResource(R.string.wallet_hub_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.wallet_hub_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Theme Mode Card (System / Dark / Light)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.theme_selector_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_mode_selector"),
                    ) {
                        val themeModes = ThemeMode.entries
                        themeModes.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.themeMode == mode,
                                onClick = { onSelectThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = themeModes.size),
                                modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                            ) {
                                Text(
                                    text = when (mode) {
                                        ThemeMode.SYSTEM -> stringResource(R.string.theme_mode_system)
                                        ThemeMode.DARK -> stringResource(R.string.theme_mode_dark)
                                        ThemeMode.LIGHT -> stringResource(R.string.theme_mode_light)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Home-Screen Widget & Device Security Controls
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.wallet_widget_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            glyphSize = CrypinTheme.iconSizes.glyphInline,
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = stringResource(R.string.widget_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onShowWidgetPreview,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("wallet_pin_widget_button"),
                        ) {
                            Text(stringResource(R.string.wallet_widget_pin_cta))
                        }
                        OutlinedButton(
                            onClick = onVoiceAsk,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = stringResource(R.string.wallet_voice_ask_cta), modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            glyphSize = CrypinTheme.iconSizes.glyphInline,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "${stringResource(R.string.wallet_biometric_title)}: ${if (biometricReady) "Ready (Strong / Credential)" else "Device lock fallback"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            glyphSize = CrypinTheme.iconSizes.glyphInline,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Guard & RWA Alerts: ${if (notificationsReady) "Notifications Enabled" else "Configure in Guard Hub"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenIntelHub,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("wallet_open_guard_hub"),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Open Holder Guard & Alerts Hub")
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.wallet_adapter_mode_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_mode_selector"),
                    ) {
                        val modes = WalletAdapterMode.entries
                        modes.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.adapterMode == mode,
                                onClick = { onSelectAdapterMode(mode) },
                                enabled = !state.isLoading,
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                modifier = Modifier.testTag(
                                    if (mode == WalletAdapterMode.FAKE) "mode_fake_wallet" else "mode_mwa_wallet"
                                ),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (mode == WalletAdapterMode.FAKE) {
                                            R.string.wallet_mode_fake
                                        } else {
                                            R.string.wallet_mode_mwa
                                        }
                                    )
                                )
                            }
                        }
                    }

                    val statusText = when (state.adapterMode) {
                        WalletAdapterMode.FAKE -> if (state.mwaAvailability == WalletAvailability.NONE) {
                            stringResource(R.string.wallet_status_fake_no_mwa)
                        } else {
                            stringResource(R.string.wallet_status_fake_override)
                        }
                        WalletAdapterMode.MWA -> when (state.mwaAvailability) {
                            WalletAvailability.CERTIFIED -> stringResource(R.string.wallet_status_mwa_certified)
                            WalletAvailability.OTHER -> stringResource(R.string.wallet_status_mwa_other)
                            WalletAvailability.NONE -> stringResource(R.string.wallet_status_mwa_none)
                        }
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.address == null) {
                        SeekerConnectButton(
                            onClick = onConnect,
                            enabled = !state.isLoading,
                            modifier = Modifier.testTag("connect_wallet_button"),
                        )
                        OutlinedButton(
                            onClick = onSignIn,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("sign_in_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_sign_in_siws),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    } else {
                        state.accountLabel?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = state.address,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onSignMessage,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("sign_message_button"),
                        ) {
                            Text(stringResource(R.string.action_sign_message))
                        }
                        OutlinedButton(
                            onClick = onDisconnect,
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("disconnect_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_disconnect),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }

                    state.message?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onReplayOnboarding,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                    .heightIn(min = 48.dp)
                    .testTag("replay_onboarding_button"),
            ) {
                Text(
                    text = stringResource(R.string.wallet_replay_onboarding),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatSwapOutput(value: Double): String {
    return when {
        value >= 1000.0 -> String.format(Locale.US, "%.2f", value)
        value >= 1.0 -> String.format(Locale.US, "%.4f", value)
        value > 0.0 -> String.format(Locale.US, "%.6f", value)
        else -> "0.0000"
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun SwapPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        SwapTabScreen(state = WalletUiState(), onRefreshSwapQuote = { _, _ -> }, onExecuteSwap = { _, _, _ -> })
    }
}

@Preview(name = "Swap · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun SwapPreviewContentPreview320() {
    SwapPreviewContent()
}

@Preview(name = "Swap · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun SwapPreviewContentPreview411() {
    SwapPreviewContent()
}

@Preview(name = "Swap · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun SwapPreviewContentPreview600() {
    SwapPreviewContent()
}

@Composable
private fun PortfolioPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        PortfolioTabScreen(state = WalletUiState(), onOpenToken = {}, onLaunchExitWizard = {}, onShowWidgetPreview = {}, onExportCsv = {})
    }
}

@Preview(name = "Portfolio · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun PortfolioPreviewContentPreview320() {
    PortfolioPreviewContent()
}

@Preview(name = "Portfolio · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun PortfolioPreviewContentPreview411() {
    PortfolioPreviewContent()
}

@Preview(name = "Portfolio · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun PortfolioPreviewContentPreview600() {
    PortfolioPreviewContent()
}

@Composable
private fun WalletPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        WalletAdapterTabScreen(state = WalletUiState(), onSelectThemeMode = {}, onSelectAdapterMode = {}, onConnect = {}, onSignIn = {}, onSignMessage = {}, onDisconnect = {}, onReplayOnboarding = {}, onShowWidgetPreview = {}, onOpenIntelHub = {}, onVoiceAsk = {})
    }
}

@Preview(name = "Wallet · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun WalletPreviewContentPreview320() {
    WalletPreviewContent()
}

@Preview(name = "Wallet · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun WalletPreviewContentPreview411() {
    WalletPreviewContent()
}

@Preview(name = "Wallet · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun WalletPreviewContentPreview600() {
    WalletPreviewContent()
}

// endregion
