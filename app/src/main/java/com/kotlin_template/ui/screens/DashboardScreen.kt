package com.kotlin_template.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kotlin_template.R
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.IntelTab
import com.kotlin_template.model.MarketFilter
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.CrypinStarburstLogo
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.SplitDecimalPrice
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.theme.BitcoinOrange
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.EthereumIndigo
import com.kotlin_template.ui.theme.GainGreen
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import com.kotlin_template.wallet.WalletAdapterMode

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
) {
    val holdings = state.tokens.filter { it.holdingsAmount > 0.0 }
    val filteredMarkets = filterTokens(state.tokens, state.selectedMarketFilter)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("dashboard_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                DashboardTopBar(
                    state = state,
                    onToggleTheme = onToggleTheme,
                    onOpenQrScanner = onOpenQrScanner,
                    onWalletPillClick = {
                        if (state.address == null) onConnectWallet() else onOpenWallet()
                    },
                    onAvatarClick = onOpenWallet,
                )
            }
        }

        state.clipboardBanner?.let { clip ->
            if (!clip.dismissed) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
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
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                PortfolioHeroSection(
                    state = state,
                    holdings = holdings,
                    onTogglePrivacy = onToggleBalancePrivacy,
                    onBuy = onOpenBuyWizard,
                    onSwap = onOpenSwap,
                    onReceive = onOpenReceiveQr,
                    onGuard = { onOpenIntelHub(IntelTab.HOLDER_GUARD) },
                    onOpenToken = onOpenToken,
                    onViewAllHoldings = onViewAllPortfolio,
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_markets),
                        style = MaterialTheme.typography.titleLarge,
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

        items(filteredMarkets.take(6), key = { it.id }) { token ->
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                TokenMarketRow(
                    token = token,
                    onClick = { onOpenToken(token.id) },
                )
            }
        }

        item {
            DataAttributionFooter(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            )
        }
    }
}

@Composable
private fun DashboardTopBar(
    state: WalletUiState,
    onToggleTheme: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onWalletPillClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
    val ext = CrypinTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CrypinStarburstLogo(size = 26.dp)
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    1.dp,
                    if (state.address != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onWalletPillClick() }
                    .testTag("dashboard_wallet_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.address != null) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                    )
                    Text(
                        text = if (state.address != null) {
                            "${state.address.take(4)}…${state.address.takeLast(4)}"
                        } else if (state.adapterMode == WalletAdapterMode.FAKE) {
                            stringResource(R.string.wallet_mode_fake)
                        } else {
                            stringResource(R.string.dashboard_connect)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = if (state.address != null) JetBrainsMonoFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // QR Scanner shortcut
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable { onOpenQrScanner() }
                    .testTag("dashboard_qr_scan_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = stringResource(R.string.qr_scanner_title),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            // Light / Dark theme switcher button
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable { onToggleTheme() }
                    .testTag("dashboard_theme_toggle"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (ext.isDark) "☀" else "☾",
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable { onAvatarClick() }
                    .testTag("dashboard_avatar_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.adapterMode == WalletAdapterMode.FAKE) "FW" else "SC",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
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
    onGuard: () -> Unit,
    onOpenToken: (String) -> Unit,
    onViewAllHoldings: () -> Unit,
) {
    val ext = CrypinTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(colors = ext.heroGradient))
                    .padding(22.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTogglePrivacy() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("toggle_balance_privacy"),
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_portfolio_value),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.heroTextSecondary,
                        )
                        Text(
                            text = if (state.hideBalance) "🙈" else "👁",
                            fontSize = 13.sp,
                        )
                    }

                    if (state.hideBalance) {
                        Text(
                            text = "••••••••",
                            style = MaterialTheme.typography.displayLarge,
                            color = ext.heroTextPrimary,
                        )
                    } else {
                        SplitDecimalPrice(
                            priceUsd = state.portfolioTotalUsd,
                            style = MaterialTheme.typography.displayLarge,
                            integerColor = ext.heroTextPrimary,
                            decimalColor = ext.heroTextSecondary,
                        )
                    }

                    Text(
                        text = "↗ +$214.67 (+1.74%)  ›",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = GainGreen,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HeroQuickAction(
                            label = stringResource(R.string.action_buy),
                            symbol = "+",
                            onClick = onBuy,
                            testTag = "hero_buy_button",
                        )
                        HeroQuickAction(
                            label = stringResource(R.string.action_swap),
                            symbol = "⇄",
                            onClick = onSwap,
                            testTag = "hero_swap_button",
                        )
                        HeroQuickAction(
                            label = stringResource(R.string.action_receive),
                            symbol = "↓",
                            onClick = onReceive,
                            testTag = "hero_receive_button",
                        )
                        HeroQuickAction(
                            label = stringResource(R.string.action_guard),
                            symbol = "🛡",
                            onClick = onGuard,
                            testTag = "hero_guard_button",
                        )
                    }
                }
            }
        }

        val firstPeek = holdings.getOrNull(0)
        val secondPeek = holdings.getOrNull(1)

        firstPeek?.let { token ->
            Surface(
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, BitcoinOrange.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clickable { onOpenToken(token.id) }
                    .testTag("peek_card_${token.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(ext.peekOneGradient))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TokenBadge(
                            tokenId = token.id,
                            symbol = token.symbol,
                            imageUrl = token.imageUrl,
                            size = 28.dp,
                        )
                        Text(
                            text = token.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    if (state.hideBalance) {
                        Text(text = "••••", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        SplitDecimalPrice(
                            priceUsd = token.holdingsValueUsd,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }

        secondPeek?.let { token ->
            Surface(
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, EthereumIndigo.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .clickable { onOpenToken(token.id) }
                    .testTag("peek_card_${token.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(ext.peekTwoGradient))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TokenBadge(
                            tokenId = token.id,
                            symbol = token.symbol,
                            imageUrl = token.imageUrl,
                            size = 26.dp,
                        )
                        Text(
                            text = token.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    if (state.hideBalance) {
                        Text(text = "••••", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        SplitDecimalPrice(
                            priceUsd = token.holdingsValueUsd,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .clickable { onViewAllHoldings() }
                .testTag("peek_view_all_button"),
        ) {
            Text(
                text = stringResource(R.string.action_view_all_arrow),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun HeroQuickAction(
    label: String,
    symbol: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val ext = CrypinTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.heroTextPrimary,
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.heroTextSecondary,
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
        MarketFilter.WATCHLISTS to stringResource(R.string.filter_watchlists),
        MarketFilter.TOP_GAINERS to stringResource(R.string.filter_top_gainers),
        MarketFilter.TOP_LOSERS to stringResource(R.string.filter_top_losers),
        MarketFilter.ALL to stringResource(R.string.filter_all),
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.cardTranslucent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("token_row_${token.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TokenBadge(
                tokenId = token.id,
                symbol = token.symbol,
                imageUrl = token.imageUrl,
                size = 42.dp,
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
            Column(horizontalAlignment = Alignment.End) {
                SplitDecimalPrice(
                    priceUsd = token.priceUsd,
                    style = MaterialTheme.typography.titleMedium,
                )
                ChangeIndicatorText(changePct = token.change24hPct)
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
    }
}
