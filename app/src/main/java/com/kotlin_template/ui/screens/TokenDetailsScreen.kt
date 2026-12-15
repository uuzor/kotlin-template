package com.kotlin_template.ui.screens

import com.kotlin_template.WalletUiState
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kotlin_template.R
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.data.TechnicalAnalyzer
import com.kotlin_template.model.ChartStyle
import com.kotlin_template.model.HolderGuardSettings
import com.kotlin_template.model.PricePoint
import com.kotlin_template.model.TechnicalSignal
import com.kotlin_template.model.Timeframe
import com.kotlin_template.model.TokenDetailTab
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.ui.components.AlertRuleSheet
import com.kotlin_template.ui.components.AppIcon
import com.kotlin_template.ui.components.AutosizeText
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.ExitPlannerSheet
import com.kotlin_template.ui.components.HolderGuardSheet
import com.kotlin_template.ui.components.SplitDecimalPrice
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatCompactSupply
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val COACH_MARK_KEY = "token_detail_coach_seen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenDetailsScreen(
    token: TokenMarketInfo,
    selectedTimeframe: Timeframe,
    isLoading: Boolean,
    isDetailLoading: Boolean,
    isChartLoading: Boolean,
    detailError: String?,
    securityReport: TokenSecurityReport?,
    onBack: () -> Unit,
    onSelectTimeframe: (Timeframe) -> Unit,
    onRetryLoad: () -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onOpenTradeWizard: (isBuy: Boolean, tokenId: String) -> Unit,
    onOpenSafetyCheck: (String) -> Unit,
    onLoadAlerts: (String, String?, (List<TailBriefAlertRule>?, String?) -> Unit) -> Unit =
        { _, _, cb -> cb(emptyList(), null) },
    onCreateAlert: (String, String, Double?, String, String, (Boolean, String) -> Unit) -> Unit =
        { _, _, _, _, _, cb -> cb(false, "Alerts unavailable") },
    onDeleteAlert: (String, (Boolean, String) -> Unit) -> Unit =
        { _, cb -> cb(false, "Alerts unavailable") },
    onSaveGuardSettings: (HolderGuardSettings) -> Unit = {},
    holderGuardSettings: HolderGuardSettings = HolderGuardSettings(),
    onOpenSwapWizard: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val ext = CrypinTheme.colors
    var chartStyle by remember { mutableStateOf(ChartStyle.LINE) }
    var selectedTab by remember { mutableStateOf(TokenDetailTab.OVERVIEW) }
    var scrubbedIndex by remember(token.id, selectedTimeframe, chartStyle) { mutableStateOf<Int?>(null) }
    var expandDescription by remember(token.id) { mutableStateOf(false) }
    val dimens = CrypinTheme.dimens
    val spacing = CrypinTheme.spacing
    val haptic = LocalHapticFeedback.current
    val prefs = remember(context) {
        context.getSharedPreferences("crypin_ui_hints", Context.MODE_PRIVATE)
    }
    var showCoachMark by remember(token.id) {
        mutableStateOf(!prefs.getBoolean(COACH_MARK_KEY, false))
    }
    var showAlertSheet by remember(token.id) { mutableStateOf(false) }
    var showGuardSheet by remember(token.id) { mutableStateOf(false) }
    var showExitSheet by remember(token.id) { mutableStateOf(false) }

    val linePoints = token.chartData[selectedTimeframe].orEmpty()
    val candlePoints = token.ohlcData[selectedTimeframe].orEmpty().ifEmpty { linePoints }
    val activePoints = if (chartStyle == ChartStyle.CANDLE) candlePoints else linePoints
    val displayPrice = scrubbedIndex?.let { activePoints.getOrNull(it)?.close } ?: token.priceUsd
    val displayChange = token.changeFor(selectedTimeframe)

    CrypinBackdrop(modifier = Modifier.testTag("token_details_screen")) {
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isDetailLoading || isChartLoading,
                onRefresh = onRetryLoad,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .testTag("token_pull_to_refresh"),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = dimens.screenHorizontalPadding,
                        end = dimens.screenHorizontalPadding,
                        top = spacing.sm,
                        bottom = dimens.tokenDetailBottomPadding
                            + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                            .heightIn(max = CrypinTheme.dimens.headerHeight),
                        horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = onBack,
                            testTag = "token_back_button",
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        AppIcon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Create alert for ${token.symbol}",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = { showAlertSheet = true },
                            testTag = "token_alert_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = if (token.isWatchlisted) {
                                "Remove ${token.symbol} from watchlist"
                            } else {
                                "Add ${token.symbol} to watchlist"
                            },
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = if (token.isWatchlisted) {
                                Color(0xFFFFC107).copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            tint = if (token.isWatchlisted) {
                                Color(0xFFFFC107)
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleWatchlist(token.id)
                            },
                            testTag = "token_watchlist_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.token_share_safety),
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = {
                                val activeReport = securityReport?.takeIf {
                                    it.tokenId == token.id || it.symbol.equals(token.symbol, ignoreCase = true)
                                }
                                if (activeReport != null) {
                                    CrypinShareHelper.shareSafetyReport(context, activeReport)
                                } else {
                                    CrypinShareHelper.shareText(
                                        context,
                                        "Crypin Market Snapshot: ${token.symbol}",
                                        "${token.name} (${token.symbol}) • ${formatUsd(token.priceUsd)} (${String.format(Locale.US, "%+.2f%%", token.change24hPct)} 24h)",
                                    )
                                }
                            },
                            testTag = "token_share_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Holder Guard for ${token.symbol}",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = { showGuardSheet = true },
                            testTag = "token_guard_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.Timeline,
                            contentDescription = "Exit planner for ${token.symbol}",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = { showExitSheet = true },
                            testTag = "token_exit_planner_button",
                        )
                    }
                }

                if (showCoachMark) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(CrypinTheme.dimens.cornerMedium),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = CrypinTheme.spacing.lg,
                                    vertical = CrypinTheme.spacing.sm,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.sm),
                            ) {
                                Text(
                                    text = "New: tap the shield for Holder Guard and the chart icon for the Exit Planner.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 2,
                                    modifier = Modifier.weight(1f),
                                )
                                AppIcon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss hint",
                                    containerSize = CrypinTheme.iconSizes.containerSmall,
                                    glyphSize = CrypinTheme.iconSizes.glyphInline,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    onClick = {
                                        prefs.edit().putBoolean(COACH_MARK_KEY, true).apply()
                                        showCoachMark = false
                                    },
                                )
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TokenBadge(
                                tokenId = token.id,
                                symbol = token.symbol,
                                imageUrl = token.imageUrl,
                                size = CrypinTheme.iconSizes.tokenBadge,
                            )
                            Text(
                                text = token.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = token.symbol,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                            token.marketCapRank?.let { rank ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "#$rank",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                AutosizeText(
                                    text = formatUsd(displayPrice),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                )
                            }
                            Box(modifier = Modifier.padding(bottom = 6.dp)) {
                                ChangeIndicatorText(changePct = displayChange)
                            }
                        }

                        if (isDetailLoading || isChartLoading) {
                            LinearProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }

                        detailError?.let { err ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.loss.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, ext.loss.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRetryLoad() },
                            ) {
                                Text(
                                    text = "Market sync notice: $err • Tap to retry",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.loss,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }

                        scrubbedIndex?.let { idx ->
                            activePoints.getOrNull(idx)?.let { pt ->
                                Text(
                                    text = "${pt.timeLabel} • O ${formatUsd(pt.open)}  H ${formatUsd(pt.high)}  L ${formatUsd(pt.low)}  C ${formatUsd(pt.close)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Timeframe.entries.forEach { tf ->
                                val selected = tf == selectedTimeframe
                                Surface(
                                    shape = RoundedCornerShape(CrypinTheme.dimens.cornerSmall),
                                    color = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(CrypinTheme.dimens.cornerSmall))
                                        .clickable { onSelectTimeframe(tf) }
                                        .testTag("timeframe_${tf.name.lowercase()}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = tf.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onBackground
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(
                                                horizontal = CrypinTheme.spacing.xs,
                                                vertical = CrypinTheme.spacing.sm,
                                            ),
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(CrypinTheme.dimens.cornerSmall),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(modifier = Modifier.padding(CrypinTheme.spacing.xs)) {
                                ChartStyle.entries.forEach { style ->
                                    val active = style == chartStyle
                                    Surface(
                                        shape = RoundedCornerShape(CrypinTheme.dimens.cornerSmall),
                                        color = if (active) MaterialTheme.colorScheme.outline else Color.Transparent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(CrypinTheme.dimens.cornerSmall))
                                            .clickable { chartStyle = style }
                                            .testTag("chart_style_${style.name.lowercase()}"),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(
                                                horizontal = CrypinTheme.spacing.sm,
                                                vertical = CrypinTheme.spacing.xs,
                                            ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (style == ChartStyle.LINE) {
                                                    Icons.Rounded.ShowChart
                                                } else {
                                                    Icons.Rounded.BarChart
                                                },
                                                contentDescription = if (style == ChartStyle.LINE) {
                                                    "Line chart"
                                                } else {
                                                    "Candle chart"
                                                },
                                                tint = if (active) {
                                                    MaterialTheme.colorScheme.onBackground
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    ) {
                        if (activePoints.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.token_chart_loading),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        } else {
                            PriceVolumeChart(
                                points = activePoints,
                                chartStyle = chartStyle,
                                scrubbedIndex = scrubbedIndex,
                                onScrub = { scrubbedIndex = it },
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TokenDetailTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedTab = tab }
                                        .padding(vertical = 8.dp)
                                        .testTag("detail_tab_${tab.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onBackground
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .height(2.5.dp)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                RoundedCornerShape(2.dp),
                                            ),
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    ) {
                        when (selectedTab) {
                            TokenDetailTab.OVERVIEW -> OverviewTabContent(
                                token = token,
                                securityReport = securityReport?.takeIf {
                                    it.tokenId == token.id || it.symbol.equals(token.symbol, ignoreCase = true)
                                },
                                expanded = expandDescription,
                                onToggleExpand = { expandDescription = !expandDescription },
                                onOpenSafetyCheck = { onOpenSafetyCheck(token.solanaMint ?: token.id) },
                            )
                            TokenDetailTab.HOLDINGS -> HoldingsTabContent(token = token)
                            TokenDetailTab.ORDERS -> OrdersTabContent(token = token)
                            TokenDetailTab.TECHNICALS -> TechnicalsTabContent(
                                token = token,
                                points = linePoints.ifEmpty { activePoints },
                                timeframe = selectedTimeframe,
                            )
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

            // Pinned Bottom Sell / Buy Bar routing to Progressive Disclosure Trade Wizard
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(
                                horizontal = CrypinTheme.spacing.lg,
                                vertical = CrypinTheme.spacing.sm,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh market data",
                            containerSize = CrypinTheme.iconSizes.containerMedium,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRetryLoad()
                            },
                            testTag = "token_refresh_button",
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = CrypinTheme.dimens.buySellBarHeight)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenSwapWizard(token.id)
                                }
                                .testTag("token_swap_button"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = CrypinTheme.spacing.md),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.xs),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Swap",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(CrypinTheme.iconSizes.glyphInline),
                                    )
                                    Text(
                                        text = "Swap",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenTradeWizard(false, token.id)
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onBackground,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = CrypinTheme.dimens.buySellBarHeight)
                                .testTag("token_sell_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.token_sell_action),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenTradeWizard(true, token.id)
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.buyButtonContainer,
                                contentColor = ext.buyButtonContent,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = CrypinTheme.dimens.buySellBarHeight)
                                .testTag("token_buy_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.token_buy_action),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAlertSheet) {
        AlertRuleSheet(
            title = "Price & liquidity alerts",
            subtitle = "${token.name} (${token.symbol}) • ${formatUsd(token.priceUsd)}",
            address = token.solanaMint ?: token.id,
            symbol = token.symbol,
            onDismiss = { showAlertSheet = false },
            onLoadExisting = { cb ->
                onLoadAlerts(token.solanaMint ?: token.id, token.symbol, cb)
            },
            onCreate = { type, threshold, cb ->
                onCreateAlert(token.solanaMint ?: token.id, type, threshold, token.symbol, token.name) { ok, msg ->
                    onShowMessage(msg)
                    cb(ok, msg)
                }
            },
            onDelete = { id, cb ->
                onDeleteAlert(id) { ok, msg ->
                    onShowMessage(msg)
                    cb(ok, msg)
                }
            },
        )
    }
    if (showGuardSheet) {
        HolderGuardSheet(
            token = token,
            settings = holderGuardSettings,
            securityReport = securityReport?.takeIf {
                it.tokenId == token.id || it.symbol.equals(token.symbol, ignoreCase = true)
            },
            onDismiss = { showGuardSheet = false },
            onSave = { settings ->
                onSaveGuardSettings(settings)
                showGuardSheet = false
            },
        )
    }
    if (showExitSheet) {
        ExitPlannerSheet(
            token = token,
            securityReport = securityReport?.takeIf {
                it.tokenId == token.id || it.symbol.equals(token.symbol, ignoreCase = true)
            },
            onDismiss = { showExitSheet = false },
            onOpenSafetyCheck = {
                showExitSheet = false
                onOpenSafetyCheck(token.solanaMint ?: token.id)
            },
        )
    }
}

@Composable
private fun PriceVolumeChart(
    points: List<PricePoint>,
    chartStyle: ChartStyle,
    scrubbedIndex: Int?,
    onScrub: (Int?) -> Unit,
) {
    if (points.isEmpty()) return

    val ext = CrypinTheme.colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val textTertiary = ext.textTertiary

    val minLow = points.minOf { it.low }
    val maxHigh = points.maxOf { it.high }
    val range = max(0.000001, maxHigh - minLow)
    val paddedMin = minLow - range * 0.12
    val paddedMax = maxHigh + range * 0.12
    val totalRange = max(0.000001, paddedMax - paddedMin)

    val activeIdx = scrubbedIndex?.coerceIn(0, points.lastIndex) ?: points.lastIndex
    val activePrice = points[activeIdx].close

    val yLabels = listOf(
        formatAxisPrice(paddedMax),
        formatAxisPrice(paddedMin + totalRange * 0.66),
        formatAxisPrice(paddedMin + totalRange * 0.33),
        formatAxisPrice(paddedMin),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .pointerInput(points) {
                        detectTapGestures(
                            onTap = { offset ->
                                val idx = ((offset.x / size.width) * (points.size - 1).coerceAtLeast(1))
                                    .roundToInt()
                                    .coerceIn(0, points.lastIndex)
                                onScrub(if (scrubbedIndex == idx) null else idx)
                            }
                        )
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures(
                            onDragEnd = { onScrub(null) },
                            onDragCancel = { onScrub(null) },
                            onHorizontalDrag = { change, _ ->
                                val idx = ((change.position.x / size.width) * (points.size - 1).coerceAtLeast(1))
                                    .roundToInt()
                                    .coerceIn(0, points.lastIndex)
                                onScrub(idx)
                            },
                        )
                    }
                    .testTag("token_price_chart"),
            ) {
                val w = size.width
                val priceChartH = size.height * 0.78f
                val volumeTop = size.height * 0.82f
                val volumeH = size.height * 0.18f
                val stepX = if (points.size > 1) w / (points.size - 1) else w

                fun yFor(price: Double): Float {
                    val norm = ((price - paddedMin) / totalRange).toFloat().coerceIn(0f, 1f)
                    return priceChartH * (1f - norm)
                }

                // Dashed reference line at active price
                val refY = yFor(activePrice)
                drawLine(
                    color = onSurfaceVariant.copy(alpha = 0.45f),
                    start = Offset(0f, refY),
                    end = Offset(w, refY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                )

                // Volume bars at bottom
                val barW = max(2.dp.toPx(), (w / points.size) * 0.45f)
                points.forEachIndexed { idx, pt ->
                    val x = idx * stepX
                    val barH = volumeH * pt.volume
                    drawRect(
                        color = outlineColor.copy(alpha = 0.75f),
                        topLeft = Offset(x - barW / 2f, volumeTop + (volumeH - barH)),
                        size = Size(barW, barH),
                    )
                }

                if (chartStyle == ChartStyle.LINE) {
                    val linePath = Path()
                    val areaPath = Path()

                    points.forEachIndexed { idx, pt ->
                        val x = idx * stepX
                        val y = yFor(pt.close)
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            areaPath.moveTo(x, priceChartH)
                            areaPath.lineTo(x, y)
                        } else {
                            val prevX = (idx - 1) * stepX
                            val prevY = yFor(points[idx - 1].close)
                            val midX = (prevX + x) / 2f
                            linePath.cubicTo(midX, prevY, midX, y, x, y)
                            areaPath.cubicTo(midX, prevY, midX, y, x, y)
                        }
                    }
                    areaPath.lineTo((points.size - 1) * stepX, priceChartH)
                    areaPath.close()

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ext.chartLine.copy(alpha = 0.20f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = priceChartH,
                        ),
                    )
                    drawPath(
                        path = linePath,
                        color = ext.chartLine,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    val dotX = activeIdx * stepX
                    val dotY = yFor(activePrice)
                    if (scrubbedIndex != null) {
                        drawLine(
                            color = primaryColor.copy(alpha = 0.55f),
                            start = Offset(dotX, 0f),
                            end = Offset(dotX, priceChartH),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    drawCircle(
                        color = if (scrubbedIndex != null) primaryColor else ext.chartLine,
                        radius = 4.5.dp.toPx(),
                        center = Offset(dotX, dotY),
                    )
                } else {
                    val candleW = max(3.dp.toPx(), (w / points.size) * 0.55f)
                    points.forEachIndexed { idx, pt ->
                        val x = idx * stepX
                        val isBull = pt.close >= pt.open
                        val color = if (isBull) ext.gain else ext.loss
                        drawLine(
                            color = color,
                            start = Offset(x, yFor(pt.high)),
                            end = Offset(x, yFor(pt.low)),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                        val topY = yFor(max(pt.open, pt.close))
                        val botY = yFor(min(pt.open, pt.close))
                        drawRect(
                            color = color,
                            topLeft = Offset(x - candleW / 2f, topY),
                            size = Size(candleW, max(2.dp.toPx(), botY - topY)),
                        )
                    }
                    if (scrubbedIndex != null) {
                        val dotX = activeIdx * stepX
                        drawLine(
                            color = primaryColor.copy(alpha = 0.6f),
                            start = Offset(dotX, 0f),
                            end = Offset(dotX, priceChartH),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .width(60.dp)
                    .fillMaxSize()
                    .padding(start = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                yLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = textTertiary,
                    )
                }
            }
        }

        val timeTicks = listOf(0, points.size / 4, points.size / 2, (points.size * 3) / 4, points.lastIndex)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 60.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            timeTicks.forEach { idx ->
                Text(
                    text = points.getOrNull(idx)?.timeLabel.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = textTertiary,
                )
            }
        }
    }
}

@Composable
private fun OverviewTabContent(
    token: TokenMarketInfo,
    securityReport: TokenSecurityReport?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenSafetyCheck: () -> Unit,
) {
    val ext = CrypinTheme.colors
    var safetyExpanded by remember(token.id) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Expandable On-Chain Safety & Exit Liquidity Accordion
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                1.dp,
                if (securityReport?.isFlagged == true) ext.loss.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { safetyExpanded = !safetyExpanded }
                        .testTag("token_safety_accordion_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppIcon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            glyphSize = CrypinTheme.iconSizes.glyphInline,
                            tint = if (securityReport?.isFlagged == true) ext.loss else MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = if (securityReport != null) {
                                "On-Chain Safety • GT ${securityReport.gtScore.toInt()}/100"
                            } else {
                                "On-Chain Safety & Exit Liquidity"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    AppIcon(
                        imageVector = if (safetyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle Safety Details",
                        containerSize = CrypinTheme.iconSizes.containerSmall,
                        glyphSize = CrypinTheme.iconSizes.glyphInline,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AnimatedVisibility(visible = safetyExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (securityReport != null) {
                            val bestPool = securityReport.pools.firstOrNull { it.isRecommended }
                                ?: securityReport.pools.firstOrNull()
                            Text(
                                text = "Mint Auth: ${if (securityReport.mintAuthorityEnabled) "Enabled" else "Revoked"} • Freeze Auth: ${if (securityReport.freezeAuthorityEnabled) "Enabled" else "Revoked"} • Top-10: ${String.format(Locale.US, "%.1f%%", securityReport.top10HoldersPct)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            bestPool?.let { pool ->
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Best Exit Pool: %s (%.2f%% slip • ~%.1f min)",
                                        pool.dexName,
                                        pool.estimatedSlippagePct,
                                        pool.estimatedExitMinutes,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            Text(
                                text = "Run a live on-chain audit for mint/freeze authorities, holder concentration, and DEX exit pools.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenSafetyCheck,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 42.dp),
                        ) {
                            Text("Open Full Holder Guard & Exit Audit")
                        }
                    }
                }
            }
        }

        if (token.description.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = token.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (expanded) 16 else 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(if (expanded) R.string.token_see_less else R.string.token_see_more),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { onToggleExpand() }
                        .padding(vertical = 4.dp),
                )
            }
        }

        // 24h Range progress card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val low = min(token.low24hUsd, token.priceUsd)
            val high = max(token.high24hUsd, token.priceUsd)
            val span = max(0.000001, high - low)
            val fraction = ((token.priceUsd - low) / span).toFloat().coerceIn(0f, 1f)

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.metric_range_24h),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = String.format(Locale.US, "%.0f%% of range", fraction * 100f),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                val trackBg = MaterialTheme.colorScheme.surfaceContainerHigh
                val trackAccent = MaterialTheme.colorScheme.primary
                val spotColor = MaterialTheme.colorScheme.onBackground
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                ) {
                    val barH = 6.dp.toPx()
                    val yCenter = size.height / 2f
                    drawRoundRect(
                        color = trackBg,
                        topLeft = Offset(0f, yCenter - barH / 2f),
                        size = Size(size.width, barH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barH, barH),
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(ext.loss, trackAccent)),
                        topLeft = Offset(0f, yCenter - barH / 2f),
                        size = Size(max(barH, size.width * fraction), barH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barH, barH),
                    )
                    drawCircle(
                        color = spotColor,
                        radius = 5.5.dp.toPx(),
                        center = Offset((size.width * fraction).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx()), yCenter),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "L ${formatUsd(token.low24hUsd)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "H ${formatUsd(token.high24hUsd)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.metric_market_cap),
                value = formatCompactUsd(token.marketCapUsd),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.metric_volume_24h),
                value = formatCompactUsd(token.volume24hUsd),
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.metric_supply),
                value = formatCompactSupply(token.circulatingSupply, token.symbol),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.metric_max_supply),
                value = formatCompactSupply(token.maxSupply ?: token.totalSupply, token.symbol),
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.metric_fdv),
                value = formatCompactUsd(token.fdvUsd ?: 0.0),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.metric_ath),
                value = if (token.athUsd > 0) formatUsd(token.athUsd) else "—",
                subValue = if (token.athUsd > 0) String.format(Locale.US, "%.1f%% from ATH", token.athChangePct) else null,
                subColor = if (token.athChangePct >= 0) ext.gain else ext.loss,
                modifier = Modifier.weight(1f),
            )
        }

        if (token.atlUsd > 0.0) {
            MetricTile(
                label = stringResource(R.string.metric_atl),
                value = formatUsd(token.atlUsd),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HoldingsTabContent(token: TokenMarketInfo) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TokenBadge(
                    tokenId = token.id,
                    symbol = token.symbol,
                    imageUrl = token.imageUrl,
                    size = 38.dp,
                )
                Column {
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

@Composable
private fun OrdersTabContent(token: TokenMarketInfo) {
    val ext = CrypinTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.orders_recent_header, token.symbol),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Buy Limit • ${token.symbol}/USDC", style = MaterialTheme.typography.bodyMedium, color = ext.gain)
                Text(
                    formatUsd(token.priceUsd * 0.96),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Take Profit • ${token.symbol}/USDC", style = MaterialTheme.typography.bodyMedium, color = ext.loss)
                Text(
                    formatUsd(token.priceUsd * 1.08),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun TechnicalsTabContent(
    token: TokenMarketInfo,
    points: List<PricePoint>,
    timeframe: Timeframe,
) {
    val ext = CrypinTheme.colors
    val summary = remember(points, token.priceUsd) {
        TechnicalAnalyzer.analyze(points, token.priceUsd)
    }

    val neutralColor = MaterialTheme.colorScheme.onSurfaceVariant
    fun signalColor(signal: TechnicalSignal): Color = when (signal) {
        TechnicalSignal.STRONG_BUY, TechnicalSignal.BUY -> ext.gain
        TechnicalSignal.NEUTRAL -> neutralColor
        TechnicalSignal.SELL, TechnicalSignal.STRONG_SELL -> ext.loss
    }

    val overallColor = signalColor(summary.overallSignal)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Summary Card with Sentiment Gauge & Support/Resistance
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.technicals_summary_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${timeframe.label} • Computed from live market feed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = overallColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, overallColor.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = summary.overallSignal.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = overallColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                // Buy / Neutral / Sell distribution bar
                val total = (summary.buyCount + summary.neutralCount + summary.sellCount).coerceAtLeast(1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (summary.sellCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.sellCount.toFloat() / total)
                                .fillMaxSize()
                                .background(ext.loss),
                        )
                    }
                    if (summary.neutralCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.neutralCount.toFloat() / total)
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.outline),
                        )
                    }
                    if (summary.buyCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.buyCount.toFloat() / total)
                                .fillMaxSize()
                                .background(ext.gain),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Sell: ${summary.sellCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.loss,
                    )
                    Text(
                        text = "Neutral: ${summary.neutralCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Buy: ${summary.buyCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.gain,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricTile(
                label = stringResource(R.string.technicals_support),
                value = formatUsd(summary.supportLevel),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.technicals_resistance),
                value = formatUsd(summary.resistanceLevel),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = stringResource(R.string.technicals_volatility),
                value = String.format(Locale.US, "%.2f%%", summary.volatilityPct),
                modifier = Modifier.weight(1f),
            )
        }

        // Structured Technical Indicators Table
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("technicals_table"),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.technicals_table_indicator),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1.1f),
                    )
                    Text(
                        text = stringResource(R.string.technicals_table_value),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.2f),
                    )
                    Text(
                        text = stringResource(R.string.technicals_table_signal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.8f),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                summary.rows.forEachIndexed { idx, row ->
                    val sigColor = signalColor(row.signal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text(
                                text = row.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Period ${row.period}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = row.value,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1.2f)
                                .padding(end = 8.dp),
                        )
                        Box(
                            modifier = Modifier.weight(0.8f),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = sigColor.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = row.signal.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = sigColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    if (idx < summary.rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subValue: String? = null,
    subColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subValue?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}



private fun formatAxisPrice(value: Double): String {
    return when {
        value >= 1000.0 -> String.format(Locale.US, "%.0fk", value / 1000.0)
        value >= 10.0 -> String.format(Locale.US, "%.0f", value)
        value >= 1.0 -> String.format(Locale.US, "%.2f", value)
        value >= 0.01 -> String.format(Locale.US, "%.3f", abs(value))
        else -> String.format(Locale.US, "%.5f", abs(value))
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun TokenDetailsPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        TokenDetailsScreen(token = WalletUiState().tokens.first { it.id == "solana" }, selectedTimeframe = Timeframe.D1, isLoading = false, isDetailLoading = false, isChartLoading = false, detailError = null, securityReport = null, onBack = {}, onSelectTimeframe = {}, onRetryLoad = {}, onToggleWatchlist = {}, onOpenTradeWizard = { _, _ -> }, onOpenSafetyCheck = {})
    }
}

@Preview(name = "Token detail · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun TokenDetailsPreviewContentPreview320() {
    TokenDetailsPreviewContent()
}

@Preview(name = "Token detail · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun TokenDetailsPreviewContentPreview411() {
    TokenDetailsPreviewContent()
}

@Preview(name = "Token detail · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun TokenDetailsPreviewContentPreview600() {
    TokenDetailsPreviewContent()
}

// endregion
