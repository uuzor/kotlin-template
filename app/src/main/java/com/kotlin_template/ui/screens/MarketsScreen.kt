package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kotlin_template.R
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.MarketFilter
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.ui.components.AlertRuleSheet
import com.kotlin_template.ui.components.AppIcon
import com.kotlin_template.ui.components.AutosizePriceText
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.EmptyState
import com.kotlin_template.ui.components.SpreadBadge
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.EmeraldAccent
import com.kotlin_template.ui.theme.EmeraldGlowDeep
import com.kotlin_template.ui.theme.EmeraldGlowMid
import com.kotlin_template.ui.theme.ObsidianCard

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MarketsScreen(
    state: WalletUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (MarketFilter) -> Unit,
    onOpenToken: (String) -> Unit,
    onLoadMoreMarkets: () -> Unit,
    onRefreshMarkets: () -> Unit,
    onConnectWallet: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSafetyCheck: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onVoiceAsk: () -> Unit,
    onInspectClipboard: (String) -> Unit,
    onDismissClipboard: () -> Unit,
    onLoadAlerts: (String, String?, (List<TailBriefAlertRule>?, String?) -> Unit) -> Unit =
        { _, _, cb -> cb(emptyList(), null) },
    onCreateAlert: (String, String, Double?, String, String, (Boolean, String) -> Unit) -> Unit =
        { _, _, _, _, _, cb -> cb(false, "Alerts unavailable") },
    onDeleteAlert: (String, (Boolean, String) -> Unit) -> Unit =
        { _, cb -> cb(false, "Alerts unavailable") },
    onArmRwaAlert: (String) -> Unit = {},
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var rwaAlertTarget by remember { mutableStateOf<com.kotlin_template.model.RwaDivergenceItem?>(null) }
    val listState = rememberLazyListState()
    val query = state.marketSearchQuery.trim()
    val watchlistCards = state.tokens.filter { it.isWatchlisted }
    var searchExpanded by remember { mutableStateOf(state.marketSearchQuery.isNotEmpty()) }
    LaunchedEffect(state.marketSearchQuery) {
        if (state.marketSearchQuery.isNotEmpty()) {
            searchExpanded = true
        }
    }

    val displayedTokens = remember(
        state.tokens,
        state.searchResults,
        state.selectedMarketFilter,
        query,
    ) {
        if (query.isNotEmpty()) {
            val localMatches = state.tokens.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.symbol.contains(query, ignoreCase = true)
            }
            (state.searchResults + localMatches).distinctBy { it.id }
        } else {
            when (state.selectedMarketFilter) {
                MarketFilter.ALL -> state.tokens
                MarketFilter.WATCHLISTS -> state.tokens
                MarketFilter.TOP_GAINERS -> state.tokens.sortedByDescending { it.change24hPct }
                MarketFilter.TOP_LOSERS -> state.tokens.sortedBy { it.change24hPct }
                MarketFilter.RWA -> state.tokens
            }
        }
    }

    // Trigger backend pagination when scrolling near the end of the list
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 4
        }
    }

    LaunchedEffect(shouldLoadMore, query, state.isLoadingMoreMarkets, state.hasMoreMarkets) {
        if (shouldLoadMore && query.isEmpty() && state.hasMoreMarkets && !state.isLoadingMoreMarkets) {
            onLoadMoreMarkets()
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshingMarkets,
        onRefresh = onRefreshMarkets,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("markets_pull_to_refresh"),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("markets_screen"),
            contentPadding = PaddingValues(
                start = dimens.screenHorizontalPadding,
                end = dimens.screenHorizontalPadding,
                top = spacing.sm,
                bottom = dimens.mainBottomContentPadding + navBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                        .heightIn(max = CrypinTheme.dimens.headerHeight),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.sm),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(R.string.markets_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = stringResource(R.string.markets_live_count, state.tokens.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search markets",
                            containerSize = CrypinTheme.iconSizes.containerMedium,
                            backgroundColor = if (searchExpanded || query.isNotEmpty()) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            tint = if (searchExpanded || query.isNotEmpty()) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                            onClick = {
                                if (searchExpanded) {
                                    searchExpanded = false
                                    if (state.marketSearchQuery.isNotEmpty()) {
                                        onSearchQueryChange("")
                                    }
                                } else {
                                    searchExpanded = true
                                }
                            },
                            testTag = "markets_search_icon_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Ask voice assistant",
                            containerSize = CrypinTheme.iconSizes.containerMedium,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = onVoiceAsk,
                            testTag = "markets_voice_icon_button",
                        )
                    }
                }
            }
            item {
                AnimatedVisibility(visible = searchExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SearchIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Box(modifier = Modifier.weight(1f)) {
                                    if (state.marketSearchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.markets_search_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    BasicTextField(
                                        value = state.marketSearchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onBackground
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("markets_search_input"),
                                    )
                                }
                                if (state.marketSearchQuery.isNotEmpty()) {
                                    Text(
                                        text = "✕",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clickable { onSearchQueryChange("") }
                                            .padding(4.dp),
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val next = when (state.selectedMarketFilter) {
                                        MarketFilter.WATCHLISTS -> MarketFilter.TOP_GAINERS
                                        MarketFilter.TOP_GAINERS -> MarketFilter.TOP_LOSERS
                                        MarketFilter.TOP_LOSERS -> MarketFilter.RWA
                                        MarketFilter.RWA -> MarketFilter.ALL
                                        MarketFilter.ALL -> MarketFilter.WATCHLISTS
                                    }
                                    onSelectFilter(next)
                                }
                                .testTag("markets_cycle_filter_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FilterSlidersIcon(tint = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }
                }
            }

            state.clipboardBanner?.let { clip ->
                if (!clip.dismissed) {
                    item {
                        ClipboardAlertBanner(
                            addressOrMint = clip.addressOrMint,
                            isWrongNetwork = clip.isWrongNetworkAddress,
                            onCheck = { onInspectClipboard(clip.addressOrMint) },
                            onDismiss = onDismissClipboard,
                        )
                    }
                }
            }

        stickyHeader {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                    .padding(vertical = spacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                MarketFilterStrip(
                    selected = state.selectedMarketFilter,
                    onSelect = onSelectFilter,
                    modifier = Modifier.widthIn(max = dimens.contentMaxWidth),
                )
            }
        }

        if (query.isEmpty() && watchlistCards.isNotEmpty() && state.selectedMarketFilter != MarketFilter.RWA) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                ) {
                    items(watchlistCards, key = { "card_${it.id}" }) { token ->
                        WatchlistFeatureCard(
                            token = token,
                            onClick = { onOpenToken(token.id) },
                        )
                    }
                }
            }
        }

        if (state.selectedMarketFilter != MarketFilter.RWA) {
            item {
                VerifyMarketsBanner(
                    isConnected = state.address != null,
                    address = state.address,
                    onClick = {
                        if (state.address == null) onConnectWallet() else onOpenWallet()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (query.isNotEmpty()) {
                        stringResource(R.string.markets_search_results)
                    } else {
                        when (state.selectedMarketFilter) {
                            MarketFilter.WATCHLISTS -> stringResource(R.string.markets_all_assets)
                            MarketFilter.TOP_GAINERS -> stringResource(R.string.filter_top_gainers)
                            MarketFilter.TOP_LOSERS -> stringResource(R.string.filter_top_losers)
                            MarketFilter.ALL -> stringResource(R.string.markets_all_assets)
                            MarketFilter.RWA -> "RWA Assets"
                        }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.markets_top_gainers_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.isSearchingMarkets) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        if (state.selectedMarketFilter == MarketFilter.RWA && query.isEmpty()) {
            items(state.rwaItems, key = { "rwa_mkt_${it.id}" }) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                ) {
                    RwaMarketRow(
                        item = item,
                        onClick = { onOpenToken(item.coinGeckoId) },
                        onSpreadClick = { rwaAlertTarget = item },
                    )
                }
            }
        } else if (displayedTokens.isEmpty() && !state.isSearchingMarkets) {
            item {
                EmptyState(
                    title = stringResource(R.string.markets_no_matches),
                    message = "Try another search, filter or mint address.",
                    modifier = Modifier.widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                )
            }
        } else {
            items(displayedTokens, key = { "list_${it.id}" }) { token ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                ) {
                    TokenMarketRow(
                        token = token,
                        onClick = { onOpenToken(token.id) },
                    )
                }
            }
        }

        // Pagination footer (loads additional markets on scroll or tap)
        if (query.isEmpty() && state.selectedMarketFilter != MarketFilter.RWA) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        state.isLoadingMoreMarkets -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(
                                    text = stringResource(R.string.markets_loading_more),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        state.marketsError != null -> {
                            OutlinedButton(
                                onClick = onLoadMoreMarkets,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text("Retry loading markets (${state.marketsError})")
                            }
                        }
                        state.hasMoreMarkets -> {
                            OutlinedButton(
                                onClick = onLoadMoreMarkets,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("markets_load_more_button"),
                            ) {
                                Text(stringResource(R.string.markets_load_20_more))
                            }
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.markets_all_loaded, state.tokens.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
    rwaAlertTarget?.let { item ->
        val mint = com.kotlin_template.model.MarketRepository.knownSolanaMints()[item.coinGeckoId]
        AlertRuleSheet(
            title = "RWA spread alert",
            subtitle = "${item.symbol} • reference ${formatUsd(item.referencePriceUsd)}"
                + " • pool ${formatUsd(item.onchainPriceUsd)}"
                + " • spread ${String.format(java.util.Locale.US, "%+.2f%%", item.spreadPct)}",
            address = mint ?: item.coinGeckoId,
            symbol = item.symbol,
            initialType = if (item.spreadPct >= 0) "price_above" else "price_below",
            initialThreshold = String.format(
                java.util.Locale.US,
                "%.2f",
                item.referencePriceUsd * (
                    1.0 + (if (item.spreadPct >= 0) 1.0 else -1.0) * item.alertThresholdPct / 100.0
                    ),
            ),
            onDismiss = { rwaAlertTarget = null },
            onLoadExisting = { cb -> onLoadAlerts(mint ?: item.coinGeckoId, item.symbol, cb) },
            onCreate = { type, threshold, onDone ->
                if (mint != null) {
                    onCreateAlert(mint, type, threshold, item.symbol, item.name, onDone)
                } else {
                    if (!item.isAlertArmed) onArmRwaAlert(item.id)
                    onDone(true, "Spread alert armed for ${item.symbol}")
                }
            },
            onDelete = { id, cb -> onDeleteAlert(id, cb) },
        )
    }
}

@Composable
private fun WatchlistFeatureCard(
    token: TokenMarketInfo,
    onClick: () -> Unit,
) {
    val ext = CrypinTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ext.cardTranslucent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(CrypinTheme.dimens.scaled(172f))
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag("markets_feature_card_${token.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TokenBadge(
                tokenId = token.id,
                symbol = token.symbol,
                imageUrl = token.imageUrl,
                size = CrypinTheme.iconSizes.tokenBadge,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = token.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = token.symbol,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AutosizePriceText(
                    priceUsd = token.priceUsd,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                ChangeIndicatorText(changePct = token.change24hPct)
            }
        }
    }
}

@Composable
private fun VerifyMarketsBanner(
    isConnected: Boolean,
    address: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .heightIn(min = spacing.xl + spacing.lg)
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .testTag("markets_verify_banner"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                containerSize = CrypinTheme.iconSizes.containerSmall,
                glyphSize = CrypinTheme.iconSizes.glyphInline,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (isConnected && address != null) {
                    "Wallet verified • ${address.take(4)}…${address.takeLast(4)}"
                } else {
                    "Connect wallet to unlock all markets"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (isConnected) "Manage" else "Connect",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun RwaMarketRow(
    item: com.kotlin_template.model.RwaDivergenceItem,
    onClick: () -> Unit,
    onSpreadClick: () -> Unit,
) {
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    Surface(
        shape = RoundedCornerShape(dimens.cornerMedium),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.cornerMedium))
            .clickable { onClick() }
            .testTag("rwa_market_row_${item.id}"),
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
                tokenId = item.coinGeckoId,
                symbol = item.symbol,
                size = CrypinTheme.iconSizes.tokenBadge,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.widthIn(max = dimens.scaled(150f)),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AutosizePriceText(
                    priceUsd = item.onchainPriceUsd,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
                SpreadBadge(
                    spreadPct = item.spreadPct,
                    onClick = onSpreadClick,
                )
            }
        }
    }
}

@Composable
private fun SearchIcon(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        drawCircle(
            color = tint,
            radius = w * 0.34f,
            center = Offset(w * 0.42f, w * 0.42f),
            style = Stroke(width = 1.8.dp.toPx()),
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.66f, w * 0.66f),
            end = Offset(w * 0.90f, w * 0.90f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun FilterSlidersIcon(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()
        drawLine(tint, Offset(w * 0.15f, h * 0.30f), Offset(w * 0.85f, h * 0.30f), stroke, StrokeCap.Round)
        drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(w * 0.65f, h * 0.30f))
        drawLine(tint, Offset(w * 0.15f, h * 0.70f), Offset(w * 0.85f, h * 0.70f), stroke, StrokeCap.Round)
        drawCircle(tint, radius = 2.5.dp.toPx(), center = Offset(w * 0.35f, h * 0.70f))
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun MarketsPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        MarketsScreen(state = WalletUiState(), onSearchQueryChange = {}, onSelectFilter = {}, onOpenToken = {}, onLoadMoreMarkets = {}, onRefreshMarkets = {}, onConnectWallet = {}, onOpenWallet = {}, onOpenSafetyCheck = {}, onOpenQrScanner = {}, onVoiceAsk = {}, onInspectClipboard = {}, onDismissClipboard = {})
    }
}

@Preview(name = "Markets · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun MarketsPreviewContentPreview320() {
    MarketsPreviewContent()
}

@Preview(name = "Markets · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun MarketsPreviewContentPreview411() {
    MarketsPreviewContent()
}

@Preview(name = "Markets · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun MarketsPreviewContentPreview600() {
    MarketsPreviewContent()
}

// endregion
