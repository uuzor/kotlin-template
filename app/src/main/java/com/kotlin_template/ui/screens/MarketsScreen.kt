package com.kotlin_template.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.SplitDecimalPrice
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.EmeraldAccent
import com.kotlin_template.ui.theme.EmeraldGlowDeep
import com.kotlin_template.ui.theme.EmeraldGlowMid
import com.kotlin_template.ui.theme.ObsidianCard

@OptIn(ExperimentalMaterial3Api::class)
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
) {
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.markets_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.markets_live_count, state.tokens.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MarketsHeaderActionIcon(
                            icon = Icons.Rounded.Shield,
                            contentDescription = "Safety Audit",
                            active = false,
                            onClick = onOpenSafetyCheck,
                            testTag = "markets_audit_icon_button",
                        )
                        MarketsHeaderActionIcon(
                            icon = Icons.Rounded.QrCodeScanner,
                            contentDescription = "Scan QR",
                            active = false,
                            onClick = onOpenQrScanner,
                            testTag = "markets_scan_icon_button",
                        )
                        MarketsHeaderActionIcon(
                            icon = Icons.Rounded.Search,
                            contentDescription = "Search Markets",
                            active = searchExpanded || query.isNotEmpty(),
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
                        MarketsHeaderActionIcon(
                            icon = Icons.Rounded.Mic,
                            contentDescription = "Ask Voice",
                            active = false,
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
                            .widthIn(max = 560.dp),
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
                                        MarketFilter.TOP_LOSERS -> MarketFilter.ALL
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

        item {
            MarketFilterStrip(
                selected = state.selectedMarketFilter,
                onSelect = onSelectFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            )
        }

        if (query.isEmpty() && watchlistCards.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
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

        item {
            VerifyMarketsBanner(
                isConnected = state.address != null,
                address = state.address,
                onClick = {
                    if (state.address == null) onConnectWallet() else onOpenWallet()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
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
                        }
                    },
                    style = MaterialTheme.typography.titleLarge,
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
                        .widthIn(max = 560.dp)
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

        if (displayedTokens.isEmpty() && !state.isSearchingMarkets) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                ) {
                    Text(
                        text = stringResource(R.string.markets_no_matches),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(displayedTokens, key = { "list_${it.id}" }) { token ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                ) {
                    TokenMarketRow(
                        token = token,
                        onClick = { onOpenToken(token.id) },
                    )
                }
            }
        }

        // Pagination footer (loads additional markets on scroll or tap)
        if (query.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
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
                    .widthIn(max = 560.dp),
            )
        }
    }
    }
}

@Composable
private fun MarketsHeaderActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag),
    ) {
        Surface(
            shape = CircleShape,
            color = if (active) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            border = BorderStroke(
                1.dp,
                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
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
            .width(172.dp)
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
                size = 34.dp,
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
                SplitDecimalPrice(
                    priceUsd = token.priceUsd,
                    style = MaterialTheme.typography.titleLarge,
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
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.25f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("markets_verify_banner"),
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            ObsidianCard,
                            EmeraldGlowDeep,
                            EmeraldGlowMid.copy(alpha = 0.78f),
                        )
                    )
                )
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (isConnected) {
                        stringResource(R.string.markets_banner_connected_title)
                    } else {
                        stringResource(R.string.markets_banner_verify_title)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = if (isConnected && address != null) {
                        "${address.take(4)}…${address.takeLast(4)}  •  " + stringResource(R.string.markets_banner_manage)
                    } else {
                        stringResource(R.string.markets_banner_verify_cta)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldAccent,
                )
            }

            Canvas(modifier = Modifier.size(72.dp)) {
                val w = size.width
                val h = size.height
                val shieldPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.88f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.56f)
                    cubicTo(w * 0.80f, h * 0.78f, w * 0.58f, h * 0.90f, w * 0.50f, h * 0.94f)
                    cubicTo(w * 0.42f, h * 0.90f, w * 0.20f, h * 0.78f, w * 0.16f, h * 0.56f)
                    lineTo(w * 0.12f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = shieldPath,
                    brush = Brush.linearGradient(listOf(Color(0xFF1F9D63), Color(0xFF0E5336))),
                )
                drawPath(
                    path = shieldPath,
                    color = EmeraldAccent.copy(alpha = 0.65f),
                    style = Stroke(width = 2.dp.toPx()),
                )
                val checkPath = Path().apply {
                    moveTo(w * 0.34f, h * 0.50f)
                    lineTo(w * 0.46f, h * 0.62f)
                    lineTo(w * 0.68f, h * 0.38f)
                }
                drawPath(
                    path = checkPath,
                    color = Color(0xFFBDFCE0),
                    style = Stroke(
                        width = 6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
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
