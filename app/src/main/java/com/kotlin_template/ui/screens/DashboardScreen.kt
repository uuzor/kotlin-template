package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kotlin_template.R
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.IntelTab
import com.kotlin_template.model.MarketFilter
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.ui.components.AppIcon
import com.kotlin_template.ui.components.AutosizePriceText
import com.kotlin_template.ui.components.AutosizeText
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.CrypinStarburstLogo
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.EmptyState
import com.kotlin_template.ui.components.ShimmerRows
import com.kotlin_template.ui.components.SplitDecimalPrice
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import com.kotlin_template.wallet.WalletAdapterMode
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: WalletUiState,
    onToggleBalancePrivacy: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectFilter: (MarketFilter) -> Unit,
    onOpenToken: (String) -> Unit,
    onViewAllMarkets: () -> Unit,
    onViewAllPortfolio: () -> Unit,
    onOpenSwap: () -> Unit,
    onOpenWallet: () -> Unit,
    onConnectWallet: () -> Unit,
    onOpenBuyWizard: () -> Unit,
    onOpenReceiveQr: () -> Unit,
    onOpenIntelHub: (IntelTab) -> Unit,
    onOpenQrScanner: () -> Unit,
    onVoiceAsk: () -> Unit,
    onShowWidgetPreview: () -> Unit,
    onInspectClipboard: (String) -> Unit,
    onDismissClipboard: () -> Unit,
    onRefreshMarkets: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val holdings = state.tokens.filter { it.holdingsAmount > 0.0 }
        .sortedByDescending { it.holdingsValueUsd }
    val filteredMarkets = filterTokens(state.tokens, state.selectedMarketFilter)
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    PullToRefreshBox(
        isRefreshing = state.isRefreshingMarkets,
        onRefresh = onRefreshMarkets,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("dashboard_pull_to_refresh"),
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            start = dimens.screenHorizontalPadding,
            end = dimens.screenHorizontalPadding,
            top = spacing.sm,
            bottom = dimens.mainBottomContentPadding + navBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth)) {
                DashboardTopBar(
                    state = state,
                    onToggleTheme = onToggleTheme,
                    onOpenQrScanner = onOpenQrScanner,
                    onVoiceAsk = onVoiceAsk,
                    onProfileClick = onOpenWallet,
                )
            }
        }

        state.clipboardBanner?.let { clip ->
            if (!clip.dismissed) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth)) {
                        ClipboardAlertBanner(
                            addressOrMint = clip.addressOrMint,
                            isWrongNetwork = clip.isWrongNetworkAddress,
                            onCheck = { onInspectClipboard(clip.addressOrMint) },
                            onDismiss = onDismissClipboard,
                        )
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth)) {
                PortfolioHeroSection(
                    state = state,
                    holdings = holdings,
                    onTogglePrivacy = onToggleBalancePrivacy,
                    onBuy = onOpenBuyWizard,
                    onSwap = onOpenSwap,
                    onReceive = onOpenReceiveQr,
                    onShowMessage = onShowMessage,
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Holdings",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = stringResource(R.string.action_view_all_arrow),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(spacing.sm))
                            .clickable { onViewAllPortfolio() }
                            .padding(horizontal = spacing.xs, vertical = spacing.xs)
                            .testTag("dashboard_view_all_holdings"),
                    )
                }
            }
        }

        if (state.isLoading) {
            item {
                ShimmerRows(
                    count = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                )
            }
        } else if (holdings.isEmpty()) {
            item {
                EmptyState(
                    title = "No holdings yet",
                    message = "Buy or deposit a token to see it here.",
                    modifier = Modifier.widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                )
            }
        } else {
            items(holdings.take(3), key = { "holding_${it.id}" }) { token ->
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth)) {
                    HoldingRow(
                        token = token,
                        hideBalance = state.hideBalance,
                        onClick = { onOpenToken(token.id) },
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_markets),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.action_view_all_arrow),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onViewAllMarkets() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("dashboard_view_all_markets"),
                    )
                }

                MarketFilterStrip(
                    selected = state.selectedMarketFilter,
                    onSelect = onSelectFilter,
                )
            }
        }

        items(filteredMarkets.take(3), key = { it.id }) { token ->
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth)) {
                TokenMarketRow(
                    token = token,
                    onClick = { onOpenToken(token.id) },
                )
            }
        }

        item {
            DataAttributionFooter(
                modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
            )
        }
    }
    }
}

@Composable
private fun DashboardTopBar(
    state: WalletUiState,
    onToggleTheme: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onVoiceAsk: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val ext = CrypinTheme.colors
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val sizes = CrypinTheme.iconSizes
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = dimens.headerHeight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.weight(1f),
        ) {
            CrypinStarburstLogo(size = dimens.scaled(30f))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            AppIcon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Ask Crypin voice assistant",
                containerSize = sizes.containerSmall,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tint = MaterialTheme.colorScheme.onBackground,
                onClick = onVoiceAsk,
                testTag = "dashboard_voice_button",
            )
            AppIcon(
                imageVector = Icons.Rounded.QrCodeScanner,
                contentDescription = stringResource(R.string.qr_scanner_title),
                containerSize = sizes.containerSmall,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tint = MaterialTheme.colorScheme.onBackground,
                onClick = onOpenQrScanner,
                testTag = "dashboard_qr_scan_button",
            )
            AppIcon(
                imageVector = if (ext.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Switch theme",
                containerSize = sizes.containerSmall,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tint = MaterialTheme.colorScheme.onBackground,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleTheme()
                },
                testTag = "dashboard_theme_toggle",
            )
            AppIcon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Wallet and profile",
                containerSize = sizes.containerSmall,
                backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                tint = MaterialTheme.colorScheme.primary,
                onClick = onProfileClick,
                testTag = "dashboard_avatar_button",
            )
        }
    }
}

@Composable
private fun PortfolioHeroSection(
    state: WalletUiState,
    holdings: List<TokenMarketInfo>,
    onTogglePrivacy: () -> Unit,
    onBuy: () -> Unit,
    onSwap: () -> Unit,
    onReceive: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val ext = CrypinTheme.colors
    val spacing = CrypinTheme.spacing
    val dimens = CrypinTheme.dimens
    val sizes = CrypinTheme.iconSizes
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    val totalHoldingsUsd = holdings.sumOf { it.holdingsValueUsd }
    val weightedChangeUsd = holdings.sumOf { it.holdingsValueUsd * (it.change24hPct / 100.0) }
    val weightedChangePct = if (totalHoldingsUsd > 0.0) {
        weightedChangeUsd / totalHoldingsUsd * 100.0
    } else {
        0.0
    }
    val isGain = weightedChangePct >= 0.0
    val changeLabel = String.format(
        Locale.US,
        "%s %+.2f (%+.2f%%)",
        if (isGain) "↗" else "↘",
        if (isGain) weightedChangeUsd else -weightedChangeUsd,
        weightedChangePct,
    )

    Surface(
        shape = RoundedCornerShape(dimens.cornerLarge),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = ext.heroGradient))
                .padding(spacing.xl),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                // Wallet address with copy affordance (haptic + "Copied" feedback).
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = state.address?.let { "${it.take(4)}…${it.takeLast(4)}" }
                            ?: "No wallet connected",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                        ),
                        color = ext.heroTextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.address != null) {
                        AppIcon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy wallet address",
                            containerSize = sizes.containerSmall,
                            glyphSize = sizes.glyphInline,
                            tint = ext.heroTextSecondary,
                            onClick = {
                                state.address?.let { address ->
                                    clipboard.setText(AnnotatedString(address))
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onShowMessage("Copied")
                                }
                            },
                            testTag = "portfolio_copy_address_button",
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    modifier = Modifier
                        .clip(RoundedCornerShape(spacing.md))
                        .clickable { onTogglePrivacy() }
                        .padding(horizontal = spacing.xs, vertical = spacing.xs)
                        .testTag("toggle_balance_privacy"),
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_portfolio_value),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.heroTextSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                    AppIcon(
                        imageVector = if (state.hideBalance) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = if (state.hideBalance) {
                            "Show balance"
                        } else {
                            "Hide balance"
                        },
                        containerSize = sizes.containerSmall,
                        glyphSize = sizes.glyphInline,
                        tint = ext.heroTextSecondary,
                    )
                }

                if (state.hideBalance) {
                    Text(
                        text = "••••••••",
                        style = MaterialTheme.typography.displayLarge,
                        color = ext.heroTextPrimary,
                        maxLines = 1,
                        softWrap = false,
                    )
                } else {
                    AutosizeText(
                        text = formatUsd(state.portfolioTotalUsd),
                        style = MaterialTheme.typography.displayLarge,
                        color = ext.heroTextPrimary,
                        maxLines = 1,
                    )
                }

                Text(
                    text = if (holdings.isEmpty()) "No holdings yet" else changeLabel,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (isGain) ext.gain else ext.loss,
                    maxLines = 1,
                    softWrap = false,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    HeroQuickAction(
                        label = stringResource(R.string.action_buy),
                        icon = Icons.Rounded.Add,
                        onClick = onBuy,
                        testTag = "hero_buy_button",
                        modifier = Modifier.weight(1f),
                    )
                    HeroQuickAction(
                        label = stringResource(R.string.action_swap),
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = onSwap,
                        testTag = "hero_swap_button",
                        modifier = Modifier.weight(1f),
                    )
                    HeroQuickAction(
                        label = stringResource(R.string.action_receive),
                        icon = Icons.Rounded.Download,
                        onClick = onReceive,
                        testTag = "hero_receive_button",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingRow(
    token: TokenMarketInfo,
    hideBalance: Boolean,
    onClick: () -> Unit,
) {
    val ext = CrypinTheme.colors
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val sizes = CrypinTheme.iconSizes
    Surface(
        shape = RoundedCornerShape(dimens.cornerMedium),
        color = ext.cardTranslucent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.cornerMedium))
            .clickable { onClick() }
            .testTag("holding_row_${token.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.tokenRowMinHeight)
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            TokenBadge(
                tokenId = token.id,
                symbol = token.symbol,
                imageUrl = token.imageUrl,
                size = sizes.tokenBadge,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = token.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${token.symbol} • ${String.format(Locale.US, "%,.4f", token.holdingsAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.widthIn(max = dimens.scaled(150f)),
            ) {
                if (hideBalance) {
                    Text(
                        text = "••••",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                } else {
                    AutosizePriceText(
                        priceUsd = token.holdingsValueUsd,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        textAlign = TextAlign.End,
                    )
                }
                ChangeIndicatorText(
                    changePct = token.change24hPct,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun HeroQuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val ext = CrypinTheme.colors
    val spacing = CrypinTheme.spacing
    val sizes = CrypinTheme.iconSizes
    val haptic = LocalHapticFeedback.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        modifier = modifier
            .clip(RoundedCornerShape(CrypinTheme.dimens.cornerSmall))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(vertical = spacing.xs)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(sizes.touchTarget)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ext.heroTextPrimary,
                modifier = Modifier.size(sizes.glyph),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.heroTextSecondary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun MarketFilterStrip(
    selected: MarketFilter,
    onSelect: (MarketFilter) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val filters = listOf(
        MarketFilter.ALL to "All",
        MarketFilter.WATCHLISTS to "Watchlist",
        MarketFilter.TOP_GAINERS to "Gainers",
        MarketFilter.TOP_LOSERS to "Losers",
        MarketFilter.RWA to "RWA",
    )
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        items(filters) { (filter, label) ->
            val isSelected = filter == selected
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelect(filter) }
                    .testTag("filter_${filter.name.lowercase()}"),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
fun TokenMarketRow(
    token: TokenMarketInfo,
    onClick: () -> Unit,
) {
    val ext = CrypinTheme.colors
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    Surface(
        shape = RoundedCornerShape(dimens.cornerMedium),
        color = ext.cardTranslucent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.cornerMedium))
            .clickable { onClick() }
            .testTag("token_row_${token.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.tokenRowMinHeight)
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    token.marketCapRank?.let { rank ->
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = token.symbol,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.widthIn(max = dimens.scaled(150f)),
            ) {
                SplitDecimalPrice(
                    priceUsd = token.priceUsd,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                ChangeIndicatorText(
                    changePct = token.change24hPct,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

fun filterTokens(tokens: List<TokenMarketInfo>, filter: MarketFilter): List<TokenMarketInfo> {
    return when (filter) {
        MarketFilter.WATCHLISTS -> tokens.filter { it.isWatchlisted }
        MarketFilter.TOP_GAINERS -> tokens.sortedByDescending { it.change24hPct }
        MarketFilter.TOP_LOSERS -> tokens.sortedBy { it.change24hPct }
        MarketFilter.ALL -> tokens
        MarketFilter.RWA -> emptyList()
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun DashboardPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        DashboardScreen(state = WalletUiState(), onToggleBalancePrivacy = {}, onToggleTheme = {}, onSelectFilter = {}, onOpenToken = {}, onViewAllMarkets = {}, onViewAllPortfolio = {}, onOpenSwap = {}, onOpenWallet = {}, onConnectWallet = {}, onOpenBuyWizard = {}, onOpenReceiveQr = {}, onOpenIntelHub = {}, onOpenQrScanner = {}, onVoiceAsk = {}, onShowWidgetPreview = {}, onInspectClipboard = {}, onDismissClipboard = {})
    }
}

@Preview(name = "Home · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun DashboardPreviewContentPreview320() {
    DashboardPreviewContent()
}

@Preview(name = "Home · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun DashboardPreviewContentPreview411() {
    DashboardPreviewContent()
}

@Preview(name = "Home · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun DashboardPreviewContentPreview600() {
    DashboardPreviewContent()
}

// endregion
