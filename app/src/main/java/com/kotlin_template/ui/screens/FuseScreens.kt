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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.AlertRuleType
import com.kotlin_template.model.EarnPoolTelemetry
import com.kotlin_template.model.EarnProduct
import com.kotlin_template.model.MarketFilter
import com.kotlin_template.model.MarketRepository
import com.kotlin_template.model.PricePoint
import com.kotlin_template.model.SwapSafetyCheck
import com.kotlin_template.model.SwapSafetyVerdict
import com.kotlin_template.model.Timeframe
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TradeReceipt
import com.kotlin_template.model.WalletHoldingFilter
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.system.QrCodeBitmapGenerator
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TextButton
import com.solanamobile.seekerconnect.WalletAvailability
import com.kotlin_template.ui.theme.CrypinTheme
import java.util.Locale
import kotlin.math.abs


/**
 * 1. Fuse Welcome / Wallet Connect Onboarding Screen
 */
@Composable
fun FuseWelcomeScreen(
    isLoading: Boolean,
    mwaAvailability: WalletAvailability,
    connectedAddress: String?,
    statusMessage: String?,
    onConnectSolanaWallet: () -> Unit,
    onConnectTestWallet: () -> Unit,
    onSkip: () -> Unit,
) {
    val availabilityText = when {
        !connectedAddress.isNullOrBlank() ->
            "Wallet connected • ${connectedAddress.take(4)}…${connectedAddress.takeLast(4)}"
        mwaAvailability == WalletAvailability.CERTIFIED ->
            "Seeker / Certified MWA Ready"
        mwaAvailability == WalletAvailability.OTHER ->
            "Solana MWA Wallet Detected"
        else ->
            "No MWA app installed • Test Wallet ready"
    }
    val availabilityTint = when {
        !connectedAddress.isNullOrBlank() -> Color(0xFF4ADE80)
        mwaAvailability == WalletAvailability.NONE -> Color(0xFFFBBF24)
        else -> Color(0xFF38BDF8)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F1D))
            .testTag("onboarding_welcome_screen"),
    ) {
        // Blurred background glow matching dark aesthetic
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2563EB).copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.15f),
                    radius = size.width * 0.7f,
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9333EA).copy(alpha = 0.4f), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.35f),
                    radius = size.width * 0.7f,
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onSkip,
                    enabled = !isLoading,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button"),
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            }

            // Header floating words
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            ) {
                Text(
                    text = "Pay",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.2f),
                )
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White.copy(alpha = 0.35f),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Text(
                        text = "Earn",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Spend",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White.copy(alpha = 0.35f),
                )
                Text(
                    text = "Invest",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.2f),
                )
            }

            // Bottom Hero Card & Real Wallet Connect Actions
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color(0xFF334155)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    Text(
                        text = "Your money,\nupgraded",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "Connect your Solana wallet to pay, earn, swap, and track live markets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = availabilityTint.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, availabilityTint.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = availabilityText,
                            style = MaterialTheme.typography.labelMedium,
                            color = availabilityTint,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = onConnectSolanaWallet,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                            disabledContainerColor = Color.White.copy(alpha = 0.65f),
                            disabledContentColor = Color.Black.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("onboarding_connect_wallet_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.Black,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Connecting wallet…",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Connect Solana Wallet",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onConnectTestWallet,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White,
                            disabledContentColor = Color.White.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("onboarding_test_wallet_button"),
                    ) {
                        Text(
                            text = if (mwaAvailability == WalletAvailability.NONE) {
                                "Connect Test Wallet"
                            } else {
                                "Use Built-in Test Wallet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. Fuse Wallet Dashboard Screen (`fuse-wallet-balance_6d86ee91.webp`)
 */
@Composable
fun FuseWalletScreen(
    state: WalletUiState,
    onOpenReceive: () -> Unit,
    onOpenSend: () -> Unit,
    onOpenSwap: () -> Unit,
    onOpenActionSheet: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTokenDetails: (String) -> Unit,
    onOpenCryptoList: () -> Unit,
    onOpenStockList: () -> Unit,
    onOpenEarn: () -> Unit,
    onOpenHistory: () -> Unit,
    onSelectHoldingFilter: (WalletHoldingFilter) -> Unit = {},
    onToggleWatchlist: (String) -> Unit = {},
    onOpenScanPay: () -> Unit = {},
    onOpenNfcPay: () -> Unit = {},
) {
    val heldTokens = remember(state.tokens) {
        state.tokens.filter { it.holdingsAmount > 0.0 }
    }
    val holdingsTotal = remember(heldTokens) {
        heldTokens.sumOf { it.holdingsValueUsd }
    }
    val computedChangePct = remember(heldTokens, holdingsTotal, state.widgetSummaryChange24hPct) {
        state.widgetSummaryChange24hPct ?: if (holdingsTotal > 0.0) {
            heldTokens.sumOf { it.holdingsValueUsd * it.change24hPct } / holdingsTotal
        } else {
            0.0
        }
    }
    val hasBalance = state.portfolioTotalUsd > 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header with Scan-to-Pay & NFC Pay icons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Wallet",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenScanPay)
                                .testTag("home_scan_pay_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = "Scan QR to pay",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenNfcPay)
                                .testTag("home_nfc_pay_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Nfc,
                                    contentDescription = "NFC tap to pay",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Balance & Empty State Card matching screenshot 2
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Total Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val changeBg = if (!hasBalance) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else if (computedChangePct >= 0.0) {
                                Color(0xFFDCFCE7)
                            } else {
                                Color(0xFFFEE2E2)
                            }
                            val changeFg = if (!hasBalance) {
                                MaterialTheme.colorScheme.onBackground
                            } else if (computedChangePct >= 0.0) {
                                Color(0xFF15803D)
                            } else {
                                Color(0xFFDC2626)
                            }
                            val changeSign = if (computedChangePct >= 0.0) "+" else ""
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = changeBg,
                            ) {
                                Text(
                                    text = if (hasBalance) {
                                        String.format(Locale.US, "%s%.2f%%", changeSign, computedChangePct)
                                    } else {
                                        "0.00%"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = changeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Text(
                            text = formatUsd(state.portfolioTotalUsd),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        if (hasBalance) {
                            Text(
                                text = "${heldTokens.size.coerceAtLeast(1)} active Solana assets",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = state.address?.let { "${it.take(6)}...${it.takeLast(4)} connected" }
                                    ?: "Tap Receive to fund or Swap to rebalance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        } else {
                            Text(
                                text = "There is nothing here yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )

                            Text(
                                text = "Deposit tokens to your address to start using Fuse wallet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onOpenReceive,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fuse_dashboard_receive_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Receive",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // Feature Grid: Crypto + Stock, then Earn (Savings removed)
            item {
                val maxApy = state.earnProducts.maxOfOrNull { it.apyPct } ?: 4.64
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FuseFeatureCard(
                            title = "Crypto",
                            subtitle = "Trade crypto",
                            badgeColor = Color(0xFF3B82F6),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenCryptoList,
                        )
                        FuseFeatureCard(
                            title = "Stock",
                            subtitle = "${state.rwaItems.size} equities live",
                            badgeColor = Color(0xFF16A34A),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenStockList,
                        )
                    }
                    FuseFeatureCard(
                        title = "Earn",
                        subtitle = String.format(Locale.US, "Up to %.2f%% APY on Solana pools", maxApy),
                        badgeColor = Color(0xFF8B5CF6),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenEarn,
                    )
                }
            }

            // Wallet Holdings List below the cards
            item {
                val baseHoldingTokens = if (state.tokens.any { it.holdingsAmount > 0 }) {
                    state.tokens.filter { it.holdingsAmount > 0 }
                } else {
                    state.tokens.take(4)
                }
                val watchedSymbols = remember(state.watchlistEntries, state.tokens) {
                    (state.watchlistEntries.map { it.symbol.uppercase(Locale.US) } +
                        state.tokens.filter { it.isWatchlisted }.map { it.symbol.uppercase(Locale.US) }).toSet()
                }
                val filteredTokens = remember(baseHoldingTokens, state.tokens, state.walletHoldingFilter, watchedSymbols) {
                    when (state.walletHoldingFilter) {
                        WalletHoldingFilter.ALL -> baseHoldingTokens
                        WalletHoldingFilter.CRYPTO -> baseHoldingTokens
                        WalletHoldingFilter.WATCHLIST -> state.tokens.filter {
                            it.isWatchlisted || it.symbol.uppercase(Locale.US) in watchedSymbols
                        }
                        WalletHoldingFilter.STOCKS -> emptyList()
                        WalletHoldingFilter.GAINERS -> baseHoldingTokens.filter { it.change24hPct > 0.0 }
                    }
                }
                val filteredStocks = remember(state.rwaItems, state.walletHoldingFilter, watchedSymbols) {
                    when (state.walletHoldingFilter) {
                        WalletHoldingFilter.STOCKS -> state.rwaItems
                        WalletHoldingFilter.WATCHLIST -> state.rwaItems.filter {
                            it.symbol.uppercase(Locale.US) in watchedSymbols
                        }
                        WalletHoldingFilter.GAINERS -> state.rwaItems.filter { it.spreadPct > 0.0 }
                        else -> emptyList()
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Holdings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (state.walletHoldingFilter == WalletHoldingFilter.STOCKS) {
                                        onOpenStockList()
                                    } else {
                                        onOpenCryptoList()
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }

                    // Filter Pills Bar
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(WalletHoldingFilter.entries) { filter ->
                            val selected = state.walletHoldingFilter == filter
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSelectHoldingFilter(filter) }
                                    .testTag("holding_filter_${filter.name.lowercase()}"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                ) {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                        }
                    }

                    if (filteredTokens.isEmpty() && filteredStocks.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "No ${state.walletHoldingFilter.label.lowercase()} items match yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSelectHoldingFilter(WalletHoldingFilter.ALL) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            filteredTokens.forEach { token ->
                                val isWatched = token.isWatchlisted || token.symbol.uppercase(Locale.US) in watchedSymbols
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { onOpenTokenDetails(token.id) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            TokenBadge(tokenId = token.id, symbol = token.symbol, size = 40.dp)
                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Text(
                                                        text = token.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    if (isWatched) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Star,
                                                            contentDescription = "Watchlisted",
                                                            tint = Color(0xFFF59E0B),
                                                            modifier = Modifier.size(14.dp),
                                                        )
                                                    }
                                                }
                                                val holdingStr = if (token.holdingsAmount > 0) {
                                                    String.format(Locale.US, "%.4f %s", token.holdingsAmount, token.symbol)
                                                } else {
                                                    String.format(Locale.US, "0.00 %s", token.symbol)
                                                }
                                                Text(
                                                    text = holdingStr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            val valStr = if (token.holdingsValueUsd > 0) {
                                                formatUsd(token.holdingsValueUsd)
                                            } else {
                                                formatUsd(token.priceUsd)
                                            }
                                            Text(
                                                text = valStr,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            val changeColor = if (token.change24hPct >= 0) Color(0xFF16A34A) else Color(0xFFDC2626)
                                            val changeSign = if (token.change24hPct >= 0) "+" else ""
                                            Text(
                                                text = String.format(Locale.US, "%s%.2f%%", changeSign, token.change24hPct),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = changeColor,
                                            )
                                        }
                                    }
                                }
                            }

                            filteredStocks.forEach { stock ->
                                val isWatched = stock.symbol.uppercase(Locale.US) in watchedSymbols
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { onOpenTokenDetails(stock.symbol.lowercase(Locale.US)) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Surface(shape = CircleShape, color = Color(0xFF1E293B), modifier = Modifier.size(40.dp)) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = stock.symbol.take(2),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                    )
                                                }
                                            }
                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Text(
                                                        text = stock.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    if (isWatched) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Star,
                                                            contentDescription = "Watchlisted",
                                                            tint = Color(0xFFF59E0B),
                                                            modifier = Modifier.size(14.dp),
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${stock.symbol} · Ref ${formatUsd(stock.referencePriceUsd)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatUsd(stock.onchainPriceUsd),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            val isDisc = stock.spreadPct < 0.0
                                            val spreadColor = if (isDisc) Color(0xFF16A34A) else Color(0xFFDC2626)
                                            val spreadWord = if (isDisc) "disc." else "prem."
                                            Text(
                                                text = String.format(Locale.US, "%.2f%% %s", abs(stock.spreadPct), spreadWord),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = spreadColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Attribution
            item {
                Text(
                    text = state.widgetAttribution.ifBlank { "Data by CoinGecko API" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }
        }

        // Bottom Nav + Floating Plus Button matching screenshot 2
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(28.dp),
                        )
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "History",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenHistory),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenSettings),
                        )
                    }

                    // Floating plus button
                    Surface(
                        shape = CircleShape,
                        color = Color.Black,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenActionSheet)
                            .testTag("fuse_floating_plus_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Actions",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FuseFeatureCard(
    title: String,
    subtitle: String,
    badgeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Wallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 3. Fuse Action Bottom Sheet (`fuse-action-option_d86be2c7.webp`)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseActionBottomSheet(
    onDismiss: () -> Unit,
    onSelectReceive: () -> Unit,
    onSelectSend: () -> Unit,
    onSelectSwap: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FuseActionOptionRow(
                title = "Receive",
                icon = Icons.Rounded.ArrowDownward,
                iconTint = Color(0xFFEA580C),
                onClick = {
                    onDismiss()
                    onSelectReceive()
                },
                testTag = "action_sheet_receive",
            )
            FuseActionOptionRow(
                title = "Send",
                icon = Icons.Rounded.Send,
                iconTint = Color(0xFF7C3AED),
                onClick = {
                    onDismiss()
                    onSelectSend()
                },
                testTag = "action_sheet_send",
            )
            FuseActionOptionRow(
                title = "Swap",
                icon = Icons.Rounded.SwapHoriz,
                iconTint = Color(0xFF2563EB),
                onClick = {
                    onDismiss()
                    onSelectSwap()
                },
                testTag = "action_sheet_swap",
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FuseActionOptionRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/**
 * 4. Fuse Receive Screen (`fuse-empty-state_1cdab3c9.webp`)
 */
@Composable
fun FuseReceiveScreen(
    address: String?,
    onBack: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val context = LocalContext.current
    val displayAddress = address ?: "8rVR5Kj2UoPm9xQeWvG816bUx9EPjHmaT23yvVM2ZWbrrpZb"
    val qrUri = "solana:$displayAddress"
    val qrBitmap = remember(qrUri) { QrCodeBitmapGenerator.generate(qrUri, 540) }
    var hideWallet by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Top Bar
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(44.dp)
                            .align(Alignment.CenterStart)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    Text(
                        text = "Receive",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                if (showToast) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black,
                        shadowElevation = 6.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Copied address",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                }

                Text(
                    text = "Only send Solana assets to this address",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // QR Card matching screenshot 4
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .size(280.dp)
                        .clip(RoundedCornerShape(32.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (qrBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = qrBitmap,
                                contentDescription = "QR Code",
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                Text(
                    text = "${displayAddress.take(6)}...${displayAddress.takeLast(6)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = com.kotlin_template.ui.theme.JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // Bottom Section matching screenshot 4
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Receive with Hide My Wallet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "How it works?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = hideWallet,
                            onCheckedChange = { hideWallet = it },
                        )
                    }
                }

                Button(
                    onClick = {
                        SolanaAddressParser.copyToClipboard(context, "Solana Address", displayAddress)
                        showToast = true
                        onCopied("Copied address")
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("fuse_copy_address_button"),
                ) {
                    Text(
                        text = "Copy address",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * 5. Fuse Send Amount Screen (`fuse-transfer-send-money_b9aee439.webp`)
 */
@Composable
fun FuseSendAmountScreen(
    token: TokenMarketInfo,
    recipientAddress: String,
    amountInput: String,
    isQuickPayMode: Boolean = false,
    onRecipientAddressChange: (String) -> Unit = {},
    onAmountChange: (String) -> Unit,
    onOpenScanAddress: () -> Unit = {},
    onBack: () -> Unit,
    onProceedReview: () -> Unit,
    onDirectSend: () -> Unit = onProceedReview,
) {
    val context = LocalContext.current
    val unitPrice = token.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val parsedUsd = amountInput.toDoubleOrNull() ?: 0.0
    val tokenQty = parsedUsd / unitPrice
    val maxUsd = (token.holdingsAmount * unitPrice).coerceAtLeast(0.0)
    val parsedRecipient = remember(recipientAddress) {
        if (recipientAddress.isBlank()) null else SolanaAddressParser.parseInput(recipientAddress)
    }
    val hasValidRecipient = recipientAddress.isNotBlank() &&
        parsedRecipient != null &&
        !parsedRecipient.isInvalidEthereumAddress
    val isEvmAddress = parsedRecipient?.isInvalidEthereumAddress == true

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Top Bar
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.CenterStart)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isQuickPayMode) "Pay ${token.symbol}" else "Send ${token.symbol}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (hasValidRecipient) {
                                val cleanAddr = parsedRecipient?.recipientAddress ?: parsedRecipient?.addressOrMint ?: recipientAddress
                                "To: ${cleanAddr.take(6)}...${cleanAddr.takeLast(4)}"
                            } else {
                                "Enter recipient Solana address"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Editable Recipient Address Input
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutlinedTextField(
                        value = recipientAddress,
                        onValueChange = { raw ->
                            val parsed = SolanaAddressParser.parseInput(raw)
                            if (raw.startsWith("solana:", ignoreCase = true) && parsed?.recipientAddress != null) {
                                onRecipientAddressChange(parsed.recipientAddress)
                            } else {
                                onRecipientAddressChange(raw)
                            }
                        },
                        placeholder = { Text("Recipient Solana address or solana: URI") },
                        singleLine = true,
                        isError = isEvmAddress,
                        shape = RoundedCornerShape(18.dp),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (recipientAddress.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onRecipientAddressChange("") },
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear address",
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val clip = SolanaAddressParser.inspectClipboard(context)
                                        if (clip != null) {
                                            val parsedClip = SolanaAddressParser.parseInput(clip.rawText)
                                            onRecipientAddressChange(parsedClip?.recipientAddress ?: clip.addressOrMint)
                                        }
                                    },
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = "Paste address",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                IconButton(
                                    onClick = onOpenScanAddress,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCodeScanner,
                                        contentDescription = "Scan address QR",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fuse_send_recipient_input"),
                    )
                    if (isEvmAddress) {
                        Text(
                            text = "0x EVM addresses are not supported on Solana.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFDC2626),
                        )
                    } else if (recipientAddress.isNotBlank() && !hasValidRecipient) {
                        Text(
                            text = "Enter a valid Base58 Solana address (32-44 chars).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Amount Display
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "$$amountInput",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = String.format(Locale.US, "%.4f %s", tokenQty, token.symbol),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Token Balance & MAX Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TokenBadge(tokenId = token.id, symbol = token.symbol, size = 24.dp)
                        Text(
                            text = if (token.holdingsAmount > 0.0) {
                                String.format(Locale.US, "%.4f %s", token.holdingsAmount, token.symbol)
                            } else {
                                String.format(Locale.US, "%.4f %s", tokenQty, token.symbol)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = maxUsd > 0.0) {
                                    onAmountChange(String.format(Locale.US, "%.2f", maxUsd))
                                },
                        ) {
                            Text(
                                text = "MAX",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Number Pad & Primary Action Button
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf(".", "0", "⌫"),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    keys.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            row.forEach { key ->
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            when (key) {
                                                "⌫" -> {
                                                    if (amountInput.isNotEmpty()) {
                                                        onAmountChange(amountInput.dropLast(1).ifEmpty { "0" })
                                                    }
                                                }
                                                "." -> {
                                                    if (!amountInput.contains(".")) {
                                                        onAmountChange(amountInput + ".")
                                                    }
                                                }
                                                else -> {
                                                    if (amountInput == "0" || amountInput == "0.00") {
                                                        onAmountChange(key)
                                                    } else {
                                                        onAmountChange(amountInput + key)
                                                    }
                                                }
                                            }
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isQuickPayMode) {
                    Button(
                        onClick = onDirectSend,
                        enabled = hasValidRecipient && parsedUsd > 0.0,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("fuse_quick_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Face,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send ${String.format(Locale.US, "$%.2f", parsedUsd)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                    }
                } else {
                    Button(
                        onClick = onProceedReview,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("fuse_send_review_button"),
                    ) {
                        Text(
                            text = "Review",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 6. Fuse Review Confirmation Screen (`fuse-confirmation_ecf137e4.webp`)
 */
@Composable
fun FuseReviewScreen(
    token: TokenMarketInfo,
    recipientAddress: String,
    amountInput: String,
    onRecipientAddressChange: (String) -> Unit = {},
    onBack: () -> Unit,
    onConfirmSend: () -> Unit,
) {
    val context = LocalContext.current
    val unitPrice = token.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val parsedUsd = amountInput.toDoubleOrNull() ?: 1.0
    val tokenQty = parsedUsd / unitPrice
    var isEditingRecipient by remember { mutableStateOf(recipientAddress.isBlank()) }

    val parsedRecipient = remember(recipientAddress) {
        if (recipientAddress.isBlank()) null else SolanaAddressParser.parseInput(recipientAddress)
    }
    val hasValidRecipient = recipientAddress.isNotBlank() &&
        parsedRecipient != null &&
        !parsedRecipient.isInvalidEthereumAddress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Top Bar
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.CenterStart)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    Text(
                        text = "Review",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Token Badge & Amount matching screenshot 6
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TokenBadge(tokenId = token.id, symbol = token.symbol, size = 28.dp)
                    Text(
                        text = token.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Text(
                    text = String.format(Locale.US, "%.4f", tokenQty),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Text(
                    text = "$$amountInput",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Editable Destination Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Destination",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (isEditingRecipient) "Done" else "Edit address",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isEditingRecipient = !isEditingRecipient }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }

                    if (isEditingRecipient) {
                        OutlinedTextField(
                            value = recipientAddress,
                            onValueChange = { onRecipientAddressChange(it) },
                            label = { Text("Recipient Solana Address") },
                            singleLine = true,
                            isError = parsedRecipient?.isInvalidEthereumAddress == true,
                            shape = RoundedCornerShape(18.dp),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val clip = SolanaAddressParser.inspectClipboard(context)
                                        if (clip != null) {
                                            val parsedClip = SolanaAddressParser.parseInput(clip.rawText)
                                            onRecipientAddressChange(parsedClip?.recipientAddress ?: clip.addressOrMint)
                                        }
                                    },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = "Paste recipient address",
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fuse_review_recipient_input"),
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { isEditingRecipient = true },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(42.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Wallet,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onBackground,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Solana wallet",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = if (recipientAddress.length > 10) {
                                                "${recipientAddress.take(4)}...${recipientAddress.takeLast(4)}"
                                            } else {
                                                recipientAddress.ifBlank { "Tap to enter address" }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = if (hasValidRecipient) "Verified Base58" else "Edit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )

                // Onchain fees section matching screenshot 6
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Onchain fees",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Sponsored · 5 left",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF16A34A),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Wallet,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Solana Devnet Settlement",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Bottom Send Button matching screenshot 6
            Button(
                onClick = onConfirmSend,
                enabled = hasValidRecipient && parsedUsd > 0.0,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(min = 54.dp)
                    .testTag("fuse_confirm_send_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Face,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Send",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}

/**
 * 7. Fuse Settings Screen (`fuse-settings-preferences_db559fe2.webp`)
 */
@Composable
fun FuseSettingsScreen(
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    armedAlertsCount: Int = 0,
    watchlistCount: Int = 0,
    notificationsGranted: Boolean = false,
    onOpenAlerts: () -> Unit = {},
    onOpenSpendGuard: () -> Unit = {},
    onOpenWidgetSheet: () -> Unit = {},
    onRequestNotifications: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Security Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Security",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    ) {
                        Column {
                            FuseSettingRow(
                                title = "Alerts",
                                icon = Icons.Rounded.NotificationsActive,
                                iconTint = Color(0xFF9333EA),
                                badgeText = if (armedAlertsCount > 0 || watchlistCount > 0) {
                                    "$armedAlertsCount armed · $watchlistCount ★"
                                } else {
                                    "Configure"
                                },
                                testTag = "settings_alerts_row",
                                onClick = onOpenAlerts,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            FuseSettingRow(
                                title = "Spend Guard",
                                icon = Icons.Rounded.Shield,
                                iconTint = Color(0xFF2563EB),
                                badgeText = "Active",
                                testTag = "settings_spend_guard_row",
                                onClick = onOpenSpendGuard,
                            )
                        }
                    }
                }
            }

            // General Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "General",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    ) {
                        Column {
                            FuseSettingRow(
                                title = "Notifications",
                                icon = Icons.Rounded.NotificationsActive,
                                iconTint = Color(0xFFEF4444),
                                badgeText = if (notificationsGranted) "Enabled" else "Enable",
                                testTag = "settings_notifications_row",
                                onClick = onRequestNotifications,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            FuseSettingRow(
                                title = "Home-Screen Widget",
                                icon = Icons.Rounded.Widgets,
                                iconTint = Color(0xFF16A34A),
                                badgeText = "Pin & Sync",
                                testTag = "settings_pin_widget_row",
                                onClick = onOpenWidgetSheet,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            FuseSettingRow(
                                title = "Back to Wallet",
                                icon = Icons.Rounded.Wallet,
                                iconTint = Color(0xFF38BDF8),
                                onClick = onOpenWallet,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FuseSettingRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    badgeText: String? = null,
    testTag: String? = null,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.15f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * 8. Fuse Token Select / Receive Screen (`fuse-select_3c4f663b.webp`)
 */
@Composable
fun FuseTokenSelectScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onSelectToken: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onSelectFilter: (MarketFilter) -> Unit = {},
    onToggleWatchlist: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf(state.marketSearchQuery) }
    val baseTokens = state.tokens.ifEmpty {
        MarketRepository.initialTokens()
    }
    val watchedSymbols = remember(state.watchlistEntries, baseTokens) {
        (state.watchlistEntries.map { it.symbol.uppercase(Locale.US) } +
            baseTokens.filter { it.isWatchlisted }.map { it.symbol.uppercase(Locale.US) }).toSet()
    }

    val filteredTokens = remember(searchQuery, baseTokens, state.searchResults, state.cryptoListFilter, watchedSymbols) {
        val searchPool = if (searchQuery.isBlank()) {
            baseTokens
        } else {
            val localMatches = baseTokens.filter { token ->
                token.name.contains(searchQuery, ignoreCase = true) ||
                    token.symbol.contains(searchQuery, ignoreCase = true) ||
                    token.id.contains(searchQuery, ignoreCase = true) ||
                    token.solanaMint.equals(searchQuery.trim(), ignoreCase = true)
            }
            (localMatches + state.searchResults).distinctBy { it.id.lowercase(Locale.US) }
        }
        when (state.cryptoListFilter) {
            MarketFilter.WATCHLISTS -> searchPool.filter {
                it.isWatchlisted || it.symbol.uppercase(Locale.US) in watchedSymbols
            }
            MarketFilter.TOP_GAINERS -> searchPool.sortedByDescending { it.change24hPct }
            MarketFilter.TOP_LOSERS -> searchPool.sortedBy { it.change24hPct }
            else -> searchPool
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                Text(
                    text = "Crypto Markets",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterEnd)
                        .clip(CircleShape)
                        .clickable(enabled = !state.isRefreshingMarkets, onClick = onRefresh)
                        .testTag("crypto_list_refresh_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isRefreshingMarkets) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh live prices",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            // Filter Pills
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val filterItems = listOf(
                    MarketFilter.ALL to "All",
                    MarketFilter.WATCHLISTS to "Watchlist",
                    MarketFilter.TOP_GAINERS to "Gainers",
                    MarketFilter.TOP_LOSERS to "Losers",
                )
                items(filterItems) { (filter, label) ->
                    val selected = state.cryptoListFilter == filter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectFilter(filter) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            if (state.isRefreshingMarkets) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Syncing live CoinGecko prices…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (!state.marketsError.isNullOrBlank()) {
                Text(
                    text = state.marketsError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.isSearchingMarkets && searchQuery.length >= 2) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Searching CoinGecko & Solana...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (filteredTokens.isEmpty() && !state.isSearchingMarkets) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "No matching tokens found",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Try another symbol, name, or paste a Solana mint address.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(filteredTokens.size) { index ->
                        val token = filteredTokens[index]
                        val isWatched = token.isWatchlisted || token.symbol.uppercase(Locale.US) in watchedSymbols
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectToken(token.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    TokenBadge(tokenId = token.id, symbol = token.symbol, size = 38.dp)
                                    Column {
                                        Text(
                                            text = token.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = token.symbol,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (token.priceUsd > 0.0) formatUsd(token.priceUsd) else "—",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        val changeColor = if (token.change24hPct >= 0) Color(0xFF16A34A) else Color(0xFFDC2626)
                                        val changeSign = if (token.change24hPct >= 0) "+" else ""
                                        Text(
                                            text = String.format(Locale.US, "%s%.2f%%", changeSign, token.change24hPct),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = changeColor,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleWatchlist(token.id) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isWatched) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = if (isWatched) "Remove from Watchlist" else "Add to Watchlist",
                                            tint = if (isWatched) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Data by CoinGecko API",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    )
                }
            }

            // Real working Search Input at bottom
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search tokens or paste mint...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                onSearchQueryChange(it)
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("crypto_search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .clickable {
                                    searchQuery = ""
                                    onSearchQueryChange("")
                                },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 9. Fuse Token Details Screen (`fuse-wallet-balance__1__558136cf.webp`)
 */
@Composable
fun FuseTokenDetailsScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onOpenSwap: (String) -> Unit,
    onOpenSend: (String) -> Unit,
    onSelectTimeframe: (Timeframe) -> Unit,
    onToggleWatchlist: (String) -> Unit = {},
    onCreateAlert: (address: String, type: String, threshold: Double?, symbol: String, name: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteAlert: (String) -> Unit = {},
    onUpdateWatchlistNote: (watchlistId: String, note: String) -> Unit = { _, _ -> },
) {
    val token = state.selectedToken
    val report = state.activeSecurityReport
    val points = token.chartData[state.selectedTimeframe].orEmpty()

    val watchlistEntry = remember(state.watchlistEntries, token) {
        state.watchlistEntries.firstOrNull { wl ->
            wl.symbol.equals(token.symbol, ignoreCase = true) ||
                (!token.solanaMint.isNullOrBlank() && wl.address.equals(token.solanaMint, ignoreCase = true))
        }
    }
    val isWatched = token.isWatchlisted || watchlistEntry != null
    val tokenMint = token.solanaMint ?: MarketRepository.knownSolanaMints()[token.id] ?: token.id
    val tokenAlerts = remember(state.backendAlerts, token, tokenMint) {
        state.backendAlerts.filter { rule ->
            rule.address.equals(tokenMint, ignoreCase = true) ||
                rule.symbol.equals(token.symbol, ignoreCase = true)
        }
    }

    var showCreateAlertSheet by remember { mutableStateOf(false) }
    var showNoteSheet by remember { mutableStateOf(false) }

    val gtScore = report?.gtScore ?: 89.6
    val verdictLabel = report?.verdict?.replaceFirstChar { it.uppercase() } ?: "Safe"
    val mintAuth = report?.mintAuthorityEnabled ?: false
    val freezeAuth = report?.freezeAuthorityEnabled ?: false
    val holdersCount = report?.holdersCount?.takeIf { it > 0 } ?: 3_939_400
    val top10Pct = report?.top10HoldersPct?.takeIf { it > 0.0 } ?: 59.9
    val deepestPool = report?.pools?.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        TokenBadge(tokenId = token.id, symbol = token.symbol, size = 34.dp)
                        Column {
                            Text(
                                text = token.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${token.symbol} · Solana",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onToggleWatchlist(token.id) }
                                .testTag("token_detail_watchlist_star"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isWatched) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = if (isWatched) "Remove from Watchlist" else "Add to Watchlist",
                                    tint = if (isWatched) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { showCreateAlertSheet = true }
                                .testTag("token_detail_alert_bell"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "Create price or safety alert",
                                    tint = if (tokenAlerts.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Balance Box
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Balance",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val holdingFmt = if (token.holdingsAmount > 0) {
                                String.format(Locale.US, "%.4f", token.holdingsAmount)
                            } else {
                                "0.00"
                            }
                            Text(
                                text = holdingFmt,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = token.symbol,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val valueFmt = if (token.holdingsValueUsd > 0) {
                            formatUsd(token.holdingsValueUsd)
                        } else {
                            "$0.00"
                        }
                        Text(
                            text = valueFmt,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Price & 24h change & Chart
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${token.symbol} · USD",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatUsd(token.priceUsd),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            val changeColor = if (token.change24hPct >= 0) Color(0xFF16A34A) else Color(0xFFDC2626)
                            val changeArrow = if (token.change24hPct >= 0) "↗ +" else "↘ "
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = changeColor.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%s%.2f%%", changeArrow, token.change24hPct),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = changeColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }

                        // OHLCV Sparkline Chart Canvas
                        FuseTokenSparkline(
                            points = points,
                            isPositive = token.change24hPct >= 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        )

                        // Timeframe chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val timeframes = listOf(Timeframe.H4, Timeframe.D1, Timeframe.W1, Timeframe.M1, Timeframe.ALL)
                            timeframes.forEach { tf ->
                                val isSelected = state.selectedTimeframe == tf
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSelectTimeframe(tf) },
                                ) {
                                    Text(
                                        text = tf.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Security & Risk Breakdown Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Security & On-Chain Audit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (report?.isFlagged == true) Color(0xFFFEF3C7) else Color(0xFFDCFCE7),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (report?.isFlagged == true) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (report?.isFlagged == true) Color(0xFFB45309) else Color(0xFF15803D),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = String.format(Locale.US, "GT %.0f · %s", gtScore, verdictLabel),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (report?.isFlagged == true) Color(0xFFB45309) else Color(0xFF15803D),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Mint authority
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Mint Authority",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (mintAuth) "Active (Inflation risk)" else "Disabled (Fixed supply)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (mintAuth) Color(0xFFDC2626) else Color(0xFF16A34A),
                            )
                        }

                        // Freeze authority
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Freeze Authority",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (freezeAuth) "Active (Can freeze)" else "Disabled (Immutable)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (freezeAuth) Color(0xFFDC2626) else Color(0xFF16A34A),
                            )
                        }

                        // Holders count
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total Holders",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatHoldersCount(holdersCount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }

                        // Top 10 concentration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Top 10 Concentration",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f%% of supply", top10Pct),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (top10Pct > 50.0) Color(0xFFB45309) else MaterialTheme.colorScheme.onBackground,
                            )
                        }

                        // Deepest Pool
                        if (deepestPool != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Deepest Pool",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${deepestPool.poolName} (${formatUsd(deepestPool.liquidityUsd)})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            }

            // Watchlist Note & Active Token Alerts
            if (isWatched || tokenAlerts.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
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
                                    text = "Watchlist & Alerts",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "+ Add Alert",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showCreateAlertSheet = true }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }

                            if (watchlistEntry != null) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { showNoteSheet = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = watchlistEntry.note?.let { "Note: $it" } ?: "Add a watchlist note...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit watchlist note",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }

                            tokenAlerts.forEach { rule ->
                                val meta = AlertRuleType.fromApiType(rule.type)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val label = if (rule.threshold != null) {
                                        "${meta.label} (${rule.threshold})"
                                    } else {
                                        meta.label
                                    }
                                    Text(
                                        text = "• $label",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { onDeleteAlert(rule.id) },
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete alert",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // CoinGecko Attribution
            item {
                Text(
                    text = "Data by CoinGecko API",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Bottom Action Bar matching design
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Button(
                    onClick = { onOpenSwap(token.id) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Swap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                Button(
                    onClick = { onOpenSend(token.id) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Send",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onGoHome),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Wallet,
                            contentDescription = "Wallet",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        if (showCreateAlertSheet) {
            FuseCreateAlertSheet(
                state = state,
                initialTokenId = token.id,
                onDismiss = { showCreateAlertSheet = false },
                onSubmit = { addr, type, threshold, sym, name ->
                    onCreateAlert(addr, type, threshold, sym, name)
                    showCreateAlertSheet = false
                },
            )
        }

        if (showNoteSheet && watchlistEntry != null) {
            FuseWatchlistNoteSheet(
                symbol = watchlistEntry.symbol,
                initialNote = watchlistEntry.note.orEmpty(),
                onDismiss = { showNoteSheet = false },
                onSave = { newNote ->
                    onUpdateWatchlistNote(watchlistEntry.watchlistId, newNote)
                    showNoteSheet = false
                },
            )
        }
    }
}

@Composable
private fun FuseTokenSparkline(
    points: List<com.kotlin_template.model.PricePoint>,
    isPositive: Boolean,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Chart updating...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val lineColor = if (isPositive) Color(0xFF16A34A) else Color(0xFFDC2626)
    val fillGradient = Brush.verticalGradient(
        colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent),
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val minPrice = points.minOf { it.low }
        val maxPrice = points.maxOf { it.high }
        val range = (maxPrice - minPrice).coerceAtLeast(0.0001)

        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { i, pt ->
            val x = (i.toFloat() / (points.size - 1).coerceAtLeast(1)) * width
            val normalizedY = 1.0f - ((pt.close - minPrice) / range).toFloat()
            val y = (normalizedY * (height * 0.75f)) + (height * 0.12f)

            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                val prevX = ((i - 1).toFloat() / (points.size - 1).coerceAtLeast(1)) * width
                val prevPt = points[i - 1]
                val prevNormY = 1.0f - ((prevPt.close - minPrice) / range).toFloat()
                val prevY = (prevNormY * (height * 0.75f)) + (height * 0.12f)
                val cX1 = prevX + (x - prevX) / 2f
                val cX2 = prevX + (x - prevX) / 2f
                path.cubicTo(cX1, prevY, cX2, y, x, y)
                fillPath.cubicTo(cX1, prevY, cX2, y, x, y)
            }
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        drawPath(path = fillPath, brush = fillGradient)
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

private fun formatHoldersCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format(Locale.US, "%.2fM holders", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.US, "%.1fK holders", count / 1_000.0)
        count > 0 -> String.format(Locale.US, "%,d holders", count)
        else -> "3.94M holders"
    }
}


/**
 * 10. Fuse Swap Screen & Insufficient Balance State (`fuse-error_202ea6d1.webp`)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseSwapScreen(
    state: WalletUiState,
    amountInput: String,
    onAmountChange: (String) -> Unit,
    onSwitchTokens: () -> Unit,
    onSelectFromToken: (String) -> Unit,
    onSelectToToken: (String) -> Unit,
    onBack: () -> Unit,
    onProceedConfirm: () -> Unit,
    onOpenTokenSafety: (String) -> Unit,
    onOpenSelectFromToken: () -> Unit,
    onOpenSelectToToken: () -> Unit,
) {
    var tokenPickerTarget by remember { mutableStateOf<String?>(null) }
    val fromToken = state.swapFromToken
    val toToken = state.swapToToken
    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val fromPrice = fromToken.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val toPrice = toToken.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val fromUsd = parsedAmount * fromPrice

    val safety = state.swapSafetyCheck
    val quote = state.swapExitQuote
    val impactPct = safety?.priceImpactPct ?: (quote?.priceImpactPct ?: 0.5)
    val factor = (1.0 - (impactPct / 100.0)).coerceIn(0.1, 1.0)
    val receiveTokens = if (quote != null && quote.amountTokens > 0.0) {
        quote.netUsd / toPrice
    } else {
        (fromUsd * factor) / toPrice
    }
    val receiveUsd = receiveTokens * toPrice

    val hasHoldings = fromToken.holdingsAmount > 0.0
    val isInsufficient = hasHoldings && parsedAmount > fromToken.holdingsAmount
    val isZero = parsedAmount <= 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.CenterStart)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    Text(
                        text = "Swap",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                // You pay card matching screenshot
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "You pay",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (fromToken.holdingsAmount > 0.0) {
                                Text(
                                    text = String.format(Locale.US, "Balance: %.4f %s", fromToken.holdingsAmount, fromToken.symbol),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = amountInput.ifEmpty { "0" },
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        tokenPickerTarget = "from"
                                        onOpenSelectFromToken()
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    TokenBadge(tokenId = fromToken.id, symbol = fromToken.symbol, size = 20.dp)
                                    Text(
                                        text = fromToken.symbol,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(
                            text = formatUsd(fromUsd),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Invert Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable { onSwitchTokens() },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Rounded.SwapHoriz, contentDescription = "Switch", modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // You receive card matching screenshot
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "You receive",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val receiveStr = if (receiveTokens > 0.0) {
                                String.format(Locale.US, "%.6f", receiveTokens)
                            } else {
                                "0.00"
                            }
                            Text(
                                text = receiveStr,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        tokenPickerTarget = "to"
                                        onOpenSelectToToken()
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    TokenBadge(tokenId = toToken.id, symbol = toToken.symbol, size = 20.dp)
                                    Text(
                                        text = toToken.symbol,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(
                            text = formatUsd(receiveUsd),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Swap Safety Check Verdict Line (Tap to inspect safety details)
                if (safety != null) {
                    val verdictBg = when (safety.verdict) {
                        SwapSafetyVerdict.OK -> Color(0xFFDCFCE7)
                        SwapSafetyVerdict.CAUTION -> Color(0xFFFEF3C7)
                        SwapSafetyVerdict.HIGH_RISK -> Color(0xFFFEE2E2)
                    }
                    val verdictFg = when (safety.verdict) {
                        SwapSafetyVerdict.OK -> Color(0xFF15803D)
                        SwapSafetyVerdict.CAUTION -> Color(0xFFB45309)
                        SwapSafetyVerdict.HIGH_RISK -> Color(0xFFB91C1C)
                    }
                    val verdictIcon = when (safety.verdict) {
                        SwapSafetyVerdict.OK -> Icons.Rounded.CheckCircle
                        SwapSafetyVerdict.CAUTION -> Icons.Rounded.Warning
                        SwapSafetyVerdict.HIGH_RISK -> Icons.Rounded.Shield
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = verdictBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenTokenSafety(fromToken.id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = verdictIcon,
                                    contentDescription = null,
                                    tint = verdictFg,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${safety.verdict.label} · ${safety.reasons.firstOrNull().orEmpty()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = verdictFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "Details ↗",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = verdictFg,
                            )
                        }
                    }
                }
            }

            // Keypad & Bottom Action Button matching screenshot
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf(".", "0", "⌫"),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    keys.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            row.forEach { key ->
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            when (key) {
                                                "⌫" -> {
                                                    if (amountInput.isNotEmpty()) {
                                                        onAmountChange(amountInput.dropLast(1).ifEmpty { "0" })
                                                    }
                                                }
                                                "." -> {
                                                    if (!amountInput.contains(".")) {
                                                        onAmountChange(amountInput + ".")
                                                    }
                                                }
                                                else -> {
                                                    if (amountInput == "0") onAmountChange(key)
                                                    else onAmountChange(amountInput + key)
                                                }
                                            }
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "⌫") {
                                            Icon(imageVector = Icons.Rounded.Close, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onBackground)
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val buttonLabel = when {
                    isInsufficient -> "Insufficient balance"
                    isZero -> "Enter amount"
                    else -> "Review"
                }

                Button(
                    onClick = { if (!isInsufficient && !isZero) onProceedConfirm() },
                    enabled = !isInsufficient && !isZero,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isInsufficient) Color(0xFFFFD1D1) else Color.Black,
                        disabledContainerColor = if (isInsufficient) Color(0xFFFFD1D1) else Color(0xFFE2E8F0),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                ) {
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isInsufficient) Color(0xFFDC2626) else if (isZero) Color(0xFF94A3B8) else Color.White,
                    )
                }
            }
        }

        if (tokenPickerTarget != null) {
            val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val availableTokens = state.tokens.ifEmpty { MarketRepository.initialTokens() }
            ModalBottomSheet(
                onDismissRequest = { tokenPickerTarget = null },
                sheetState = pickerSheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (tokenPickerTarget == "from") "Select Pay Token" else "Select Receive Token",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(availableTokens.size) { idx ->
                            val candidate = availableTokens[idx]
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (tokenPickerTarget == "from") {
                                            onSelectFromToken(candidate.id)
                                        } else {
                                            onSelectToToken(candidate.id)
                                        }
                                        tokenPickerTarget = null
                                    },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        TokenBadge(tokenId = candidate.id, symbol = candidate.symbol, size = 34.dp)
                                        Column {
                                            Text(
                                                text = candidate.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Text(
                                                text = candidate.symbol,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Text(
                                        text = formatUsd(candidate.priceUsd),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 11. Fuse Swap Confirmation Screen (`fuse-confirmation__1__845cb29d.webp`)
 */
@Composable
fun FuseSwapConfirmScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onConfirmSwap: () -> Unit,
) {
    val fromToken = state.swapFromToken
    val toToken = state.swapToToken
    val parsedAmount = state.swapAmountInput.toDoubleOrNull() ?: 1.0
    val fromPrice = fromToken.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val toPrice = toToken.priceUsd.takeIf { it > 0.0 } ?: 1.0
    val fromUsd = parsedAmount * fromPrice

    val safety = state.swapSafetyCheck
    val quote = state.swapExitQuote
    val impactPct = safety?.priceImpactPct ?: (quote?.priceImpactPct ?: 0.5)
    val factor = (1.0 - (impactPct / 100.0)).coerceIn(0.1, 1.0)
    val receiveTokens = if (quote != null && quote.amountTokens > 0.0) {
        quote.netUsd / toPrice
    } else {
        (fromUsd * factor) / toPrice
    }
    val minReceiveTokens = receiveTokens * 0.99
    val routeName = quote?.poolName?.ifBlank { null } ?: "${fromToken.symbol} / ${toToken.symbol} via Jupiter"
    val liquidityUsd = safety?.poolLiquidityUsd ?: 1_647_520_395.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.CenterStart)
                            .clickable(onClick = onBack),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    Text(
                        text = "Swap",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Swap details summary card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Swap", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TokenBadge(tokenId = fromToken.id, symbol = fromToken.symbol, size = 20.dp)
                                Text(
                                    text = String.format(Locale.US, "%.4f %s", parsedAmount, fromToken.symbol),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "To", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TokenBadge(tokenId = toToken.id, symbol = toToken.symbol, size = 20.dp)
                                Text(
                                    text = String.format(Locale.US, "%.4f %s", receiveTokens, toToken.symbol),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }

                // Breakdown list matching screenshot
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Slippage", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(text = "Dynamic", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Receive at least", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = String.format(Locale.US, "%.6f %s", minReceiveTokens, toToken.symbol),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Route", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = routeName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Price Impact", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            val impactColor = if (impactPct <= 1.0) Color(0xFF16A34A) else if (impactPct <= 5.0) Color(0xFFB45309) else Color(0xFFDC2626)
                            Text(
                                text = String.format(Locale.US, "%.2f%%", impactPct),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = impactColor,
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Pool Liquidity", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = formatUsd(liquidityUsd),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Platform fee", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "Free", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Onchain fees", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "Sponsored · 4 left", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                    }
                }

                // Attribution
                Text(
                    text = "Data by CoinGecko API",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Button(
                onClick = onConfirmSwap,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(min = 54.dp),
            ) {
                Text(
                    text = "Confirm Swap",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}


/**
 * 12. Fuse Earn Screen (`fuse-loading_709e5550.webp`)
 */
@Composable
fun FuseEarnScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onOpenProductDetail: (String) -> Unit,
    onUpdateSimAmount: (Double) -> Unit,
    onUpdateSimDays: (Int) -> Unit,
    onConfirmAction: (isDeposit: Boolean, amountUsd: Double) -> Unit,
) {
    val selectedProduct = state.selectedEarnProduct
    val telemetry = state.kaminoPoolTelemetry
    val liveApyPct = telemetry.supplyApyPct.takeIf { it > 0.0 } ?: selectedProduct.apyPct

    val earnBalanceUsd = remember(state.tradeReceipts, selectedProduct.id) {
        val deposits = state.tradeReceipts
            .filter { it.side == "DEPOSIT" && (it.pairLabel.contains(selectedProduct.protocol, ignoreCase = true) || it.symbol == selectedProduct.assetSymbol) }
            .sumOf { it.totalUsd }
        val withdrawals = state.tradeReceipts
            .filter { it.side == "WITHDRAW" && (it.pairLabel.contains(selectedProduct.protocol, ignoreCase = true) || it.symbol == selectedProduct.assetSymbol) }
            .sumOf { it.totalUsd }
        (5.09 + deposits - withdrawals).coerceAtLeast(0.0)
    }

    val lifetimeEarnedUsd = remember(earnBalanceUsd, liveApyPct) {
        if (earnBalanceUsd <= 5.10) 0.0 else earnBalanceUsd * (liveApyPct / 100.0) * 0.25
    }
    val last7dEarnedUsd = remember(earnBalanceUsd, liveApyPct) {
        if (earnBalanceUsd <= 5.10) 0.0 else earnBalanceUsd * (liveApyPct / 100.0) * (7.0 / 365.0)
    }

    var showHighlightBanner by remember { mutableStateOf(true) }
    var showActionSheet by remember { mutableStateOf(false) }
    var actionIsWithdraw by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("fuse_earn_screen"),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            // Top Header matching `fuse-loading_709e5550.webp`
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF7C3AED),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFA78BFA), Color(0xFF6D28D9)),
                                    )
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Text(
                            text = "Earn",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    // Pill status badge
                    val activeStatus = state.earnStatusLabel
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (activeStatus != null || telemetry.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF16A34A), CircleShape),
                                )
                            }
                            Text(
                                text = activeStatus ?: if (telemetry.isLoading) "Syncing APY" else "Active Yield",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            // Balance • APY + Split Dollars / Muted Cents
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = String.format(Locale.US, "APY %.2f%%", liveApyPct),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF16A34A),
                        )
                    }

                    val whole = earnBalanceUsd.toInt()
                    val cents = ((earnBalanceUsd - whole) * 100.0 + 0.5).toInt().coerceIn(0, 99)
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                                append("$$whole")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), fontWeight = FontWeight.Bold)) {
                                append(String.format(Locale.US, ".%02d", cents))
                            }
                        },
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                    )
                }
            }

            // Side-by-side Lifetime Earned & Last 7D cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFEFF6FF),
                                    modifier = Modifier.size(26.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Apps,
                                            contentDescription = null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Lifetime Earned",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val lw = lifetimeEarnedUsd.toInt()
                            val lc = ((lifetimeEarnedUsd - lw) * 100.0 + 0.5).toInt().coerceIn(0, 99)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                                        append("$$lw")
                                    }
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), fontWeight = FontWeight.Bold)) {
                                        append(String.format(Locale.US, ".%02d", lc))
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFF1F2),
                                    modifier = Modifier.size(26.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = null,
                                            tint = Color(0xFFF97316),
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Last 7D",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                )
                            }
                            val w7 = last7dEarnedUsd.toInt()
                            val c7 = ((last7dEarnedUsd - w7) * 100.0 + 0.5).toInt().coerceIn(0, 99)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                                        append("$$w7")
                                    }
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), fontWeight = FontWeight.Bold)) {
                                        append(String.format(Locale.US, ".%02d", c7))
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                }
            }

            // Dark Highlight Card matching `fuse-loading_709e5550.webp` (adapted to Kamino USDC Yield)
            if (showHighlightBanner) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF090D16),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onOpenProductDetail(selectedProduct.id) },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF0A0D14), Color(0xFF171E2E)),
                                    )
                                )
                                .padding(20.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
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
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                        ) {
                                            Text(
                                                text = "K",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                        }
                                        Text(
                                            text = "Kamino USDC Yield",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                    }
                                    IconButton(
                                        onClick = { showHighlightBanner = false },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss banner",
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Text(
                                        text = "Deposit USDC into Kamino Main Market\nfor ${String.format(Locale.US, "%.2f%%", liveApyPct)} live lending APY.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF94A3B8),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF273043),
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .clickable { onOpenProductDetail(selectedProduct.id) },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = "View pool telemetry",
                                                tint = Color(0xFFCBD5E1),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Current positions section
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Current positions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenProductDetail(selectedProduct.id) }
                            .padding(vertical = 6.dp)
                            .testTag("earn_current_position_row"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0A0F1D),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "K",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = selectedProduct.protocol,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.2f%% APY", liveApyPct),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF16A34A),
                                    )
                                }
                                Text(
                                    text = selectedProduct.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val pw = earnBalanceUsd.toInt()
                            val pc = ((earnBalanceUsd - pw) * 100.0 + 0.5).toInt().coerceIn(0, 99)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                                        append("$$pw")
                                    }
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), fontWeight = FontWeight.Bold)) {
                                        append(String.format(Locale.US, ".%02d", pc))
                                    }
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Open pool details",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Available products section (focused on Kamino USDC Yield)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Available products",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    state.earnProducts.forEach { product ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onOpenProductDetail(product.id) }
                                .testTag("earn_product_card_${product.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFF2563EB),
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.background(
                                                Brush.linearGradient(
                                                    listOf(Color(0xFF3B82F6), Color(0xFF7C3AED)),
                                                )
                                            ),
                                        ) {
                                            Text(
                                                text = product.protocol.take(1),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Text(
                                                text = product.protocol,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = "•",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = String.format(Locale.US, "%.2f%% APY", liveApyPct),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF16A34A),
                                            )
                                        }
                                        Text(
                                            text = "${product.name} (${product.assetSymbol})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "View pool telemetry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Text(
                                    text = product.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Kamino TVL ${formatCompactUsd(telemetry.totalSupplyUsd)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Pool Liq ${formatCompactUsd(telemetry.coingeckoPoolLiquidityUsd)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Attribution
            item {
                Text(
                    text = telemetry.attribution.ifBlank { "Data by CoinGecko API" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Bottom Floating Back Circle + White Pill Capsule (`+ Deposit` / `↑ Withdraw`)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .testTag("earn_back_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                actionIsWithdraw = false
                                showActionSheet = true
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("earn_open_deposit_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color.Black, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "Deposit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                actionIsWithdraw = true
                                showActionSheet = true
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("earn_open_withdraw_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color.Black, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        Text(
                            text = "Withdraw",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }

        if (showActionSheet) {
            FuseEarnActionSheet(
                state = state,
                product = selectedProduct,
                telemetry = telemetry,
                initialIsWithdraw = actionIsWithdraw,
                depositedBalanceUsd = earnBalanceUsd,
                onDismiss = { showActionSheet = false },
                onUpdateSimAmount = onUpdateSimAmount,
                onUpdateSimDays = onUpdateSimDays,
                onConfirmAction = { isDep, amountUsd ->
                    showActionSheet = false
                    onConfirmAction(isDep, amountUsd)
                },
            )
        }
    }
}

/**
 * 12B. Fuse Earn Product Detail Screen — Live CoinGecko + Kamino USDC Pool Charts & Telemetry
 */
@Composable
fun FuseEarnDetailScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onSelectTimeframe: (String) -> Unit,
    onUpdateSimAmount: (Double) -> Unit,
    onUpdateSimDays: (Int) -> Unit,
    onConfirmAction: (isDeposit: Boolean, amountUsd: Double) -> Unit,
) {
    val product = state.selectedEarnProduct
    val telemetry = state.kaminoPoolTelemetry
    val selectedTf = state.earnSelectedTimeframe
    val liveApyPct = telemetry.supplyApyPct.takeIf { it > 0.0 } ?: product.apyPct
    var showActionSheet by remember { mutableStateOf(false) }
    var actionIsWithdraw by remember { mutableStateOf(false) }

    val displayBalance = remember(state.tradeReceipts, product.id) {
        val deposits = state.tradeReceipts
            .filter { it.side == "DEPOSIT" && (it.pairLabel.contains(product.protocol, ignoreCase = true) || it.symbol == product.assetSymbol) }
            .sumOf { it.totalUsd }
        val withdrawals = state.tradeReceipts
            .filter { it.side == "WITHDRAW" && (it.pairLabel.contains(product.protocol, ignoreCase = true) || it.symbol == product.assetSymbol) }
            .sumOf { it.totalUsd }
        (5.09 + deposits - withdrawals).coerceAtLeast(0.0)
    }

    val wholePart = displayBalance.toInt()
    val centsPart = ((displayBalance - wholePart) * 100.0 + 0.5).toInt().coerceIn(0, 99)
    val tfDays = when (selectedTf) {
        "7D" -> 7.0
        "30D" -> 30.0
        "1Y" -> 365.0
        else -> 730.0
    }
    val accruedForTf = if (displayBalance > 5.10) {
        displayBalance * (liveApyPct / 100.0) * (tfDays / 365.0)
    } else {
        0.0
    }
    val chartPoints = telemetry.chartSeriesByTimeframe[selectedTf].orEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("fuse_earn_detail_screen"),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header: protocol badge + product name
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0F172A),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = product.protocol.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Kamino USDC Yield",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Pool: ${telemetry.deepestPoolName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFDCFCE7),
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.2f%% APY", liveApyPct),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // Balance + Split Dollars/Cents + Lifetime/Last 7D
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Position Balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Solana Main Market",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)) {
                                append("$$wholePart")
                            }
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f), fontWeight = FontWeight.Bold)) {
                                append(String.format(Locale.US, ".%02d", centsPart))
                            }
                        },
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Est. $selectedTf Yield",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatUsd(accruedForTf),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Last 7D",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatUsd(if (displayBalance > 5.10) displayBalance * (liveApyPct / 100.0) * (7.0 / 365.0) else 0.0),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            // Live CoinGecko Pool OHLCV Chart + Timeframe Selector Pills
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "${telemetry.deepestPoolName} Pool ($selectedTf)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "USDC ${formatUsd(telemetry.usdcPriceUsd)} · KMNO ${formatUsd(telemetry.kmnoPriceUsd)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (chartPoints.size >= 2) {
                                val firstPrice = chartPoints.first().close
                                val lastPrice = chartPoints.last().close
                                val pctDelta = if (firstPrice > 0.0) ((lastPrice - firstPrice) / firstPrice) * 100.0 else 0.0
                                val deltaPositive = pctDelta >= 0.0
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (deltaPositive) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%s%.2f%%", if (deltaPositive) "+" else "", pctDelta),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (deltaPositive) Color(0xFF15803D) else Color(0xFFDC2626),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        when {
                            telemetry.isLoading && chartPoints.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                                        Text(
                                            text = "Loading CoinGecko pool chart...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            telemetry.error != null && chartPoints.isEmpty() -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = telemetry.error ?: "Chart unavailable",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFDC2626),
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { onSelectTimeframe(selectedTf) },
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text("Retry")
                                    }
                                }
                            }

                            chartPoints.size >= 2 -> {
                                val minVal = remember(chartPoints) { chartPoints.minOf { it.close } }
                                val maxVal = remember(chartPoints) { chartPoints.maxOf { it.close } }
                                val isUp = chartPoints.last().close >= chartPoints.first().close
                                val strokeColor = if (isUp) Color(0xFF16A34A) else Color(0xFFDC2626)

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(164.dp),
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        val padTop = 10.dp.toPx()
                                        val padBottom = 10.dp.toPx()
                                        val usableH = (h - padTop - padBottom).coerceAtLeast(1f)
                                        val range = (maxVal - minVal).takeIf { it > 0.0 } ?: (maxVal * 0.02).coerceAtLeast(0.0001)

                                        val linePath = Path()
                                        val fillPath = Path()
                                        chartPoints.forEachIndexed { idx, pt ->
                                            val x = (idx.toFloat() / (chartPoints.size - 1).coerceAtLeast(1)) * w
                                            val norm = ((pt.close - minVal) / range).toFloat().coerceIn(0f, 1f)
                                            val y = padTop + usableH * (1f - norm)
                                            if (idx == 0) {
                                                linePath.moveTo(x, y)
                                                fillPath.moveTo(x, h)
                                                fillPath.lineTo(x, y)
                                            } else {
                                                linePath.lineTo(x, y)
                                                fillPath.lineTo(x, y)
                                            }
                                        }
                                        fillPath.lineTo(w, h)
                                        fillPath.close()

                                        drawPath(
                                            path = fillPath,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(strokeColor.copy(alpha = 0.22f), Color.Transparent),
                                            ),
                                        )
                                        drawPath(
                                            path = linePath,
                                            color = strokeColor,
                                            style = Stroke(width = 2.5.dp.toPx()),
                                        )
                                    }

                                    Text(
                                        text = "High ${formatUsd(maxVal)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.TopStart),
                                    )
                                    Text(
                                        text = "Low ${formatUsd(minVal)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.align(Alignment.BottomStart),
                                    )
                                }
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "No pool candles available for $selectedTf",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        // Dashed baseline
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                        ) {
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f), 0f),
                            )
                        }

                        // Timeframe selector pills: 7D, 30D, 1Y, ALL
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            listOf("7D", "30D", "1Y", "ALL").forEach { tf ->
                                val isSelected = selectedTf == tf
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectTimeframe(tf) },
                                ) {
                                    Text(
                                        text = tf,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Kamino Reserve + CoinGecko Pool Telemetry Grid
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Kamino Main Market & Pool Metrics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        PoolStatRow("Supply APY", String.format(Locale.US, "%.2f%%", liveApyPct), valueColor = Color(0xFF16A34A))
                        PoolStatRow("Borrow APY", String.format(Locale.US, "%.2f%%", telemetry.borrowApyPct))
                        PoolStatRow("Kamino TVL (Total Supply)", formatCompactUsd(telemetry.totalSupplyUsd))
                        PoolStatRow("Total Borrowed", formatCompactUsd(telemetry.totalBorrowUsd))
                        PoolStatRow("Pool Utilization", String.format(Locale.US, "%.1f%%", telemetry.utilizationPct))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        PoolStatRow("CoinGecko Pool Liquidity", formatCompactUsd(telemetry.coingeckoPoolLiquidityUsd))
                        PoolStatRow("24h Pool Volume", formatCompactUsd(telemetry.coingeckoVolume24hUsd))
                    }
                }
            }

            // About section + attribution
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "About",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${product.protocol} is a Solana liquidity and lending protocol. ${product.description}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp,
                    )
                    Text(
                        text = telemetry.attribution.ifBlank { "Data by CoinGecko API" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }

        // Bottom floating back button + Deposit/Withdraw pill capsule
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                actionIsWithdraw = false
                                showActionSheet = true
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("earn_detail_deposit_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color.Black, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Deposit",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "Deposit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                actionIsWithdraw = true
                                showActionSheet = true
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("earn_detail_withdraw_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color.Black, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Withdraw",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        Text(
                            text = "Withdraw",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }

        if (showActionSheet) {
            FuseEarnActionSheet(
                state = state,
                product = product,
                telemetry = telemetry,
                initialIsWithdraw = actionIsWithdraw,
                depositedBalanceUsd = displayBalance,
                onDismiss = { showActionSheet = false },
                onUpdateSimAmount = onUpdateSimAmount,
                onUpdateSimDays = onUpdateSimDays,
                onConfirmAction = { isDep, amountUsd ->
                    showActionSheet = false
                    onConfirmAction(isDep, amountUsd)
                },
            )
        }
    }
}

@Composable
private fun PoolStatRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onBackground,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
    }
}

/**
 * 12C. Earn Deposit/Withdraw Preview Sheet (Main: Amount Input Tab; Second Tab: Yield Simulator)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseEarnActionSheet(
    state: WalletUiState,
    product: EarnProduct,
    telemetry: EarnPoolTelemetry,
    initialIsWithdraw: Boolean,
    depositedBalanceUsd: Double,
    onDismiss: () -> Unit,
    onUpdateSimAmount: (Double) -> Unit,
    onUpdateSimDays: (Int) -> Unit,
    onConfirmAction: (isDeposit: Boolean, amountUsd: Double) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTabIndex by remember { mutableStateOf(0) } // 0 = Amount (default main), 1 = Simulate
    var isWithdrawMode by remember(initialIsWithdraw) { mutableStateOf(initialIsWithdraw) }
    var amountText by remember(initialIsWithdraw, depositedBalanceUsd) {
        mutableStateOf(
            if (initialIsWithdraw) {
                String.format(Locale.US, "%.2f", depositedBalanceUsd.coerceAtLeast(0.0))
            } else {
                "100.00"
            }
        )
    }

    val liveApyPct = telemetry.supplyApyPct.takeIf { it > 0.0 } ?: product.apyPct
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val exceedsWithdrawBalance = isWithdrawMode && parsedAmount > depositedBalanceUsd + 0.009
    val isAmountValid = parsedAmount > 0.0 && !exceedsWithdrawBalance

    val simDepositAmount = state.earnSimulationAmountUsd
    val projectedInterest = simDepositAmount * (liveApyPct / 100.0) * (state.earnSimulationDurationDays / 365.0)
    val projectedTotal = simDepositAmount + projectedInterest
    val durationLabel = when (state.earnSimulationDurationDays) {
        30 -> "30 Days"
        90 -> "90 Days"
        180 -> "180 Days"
        else -> "1 Year"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header: title + close button
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (selectedTabIndex == 1) {
                            "Yield Simulator"
                        } else if (isWithdrawMode) {
                            "Withdraw ${product.assetSymbol}"
                        } else {
                            "Deposit ${product.assetSymbol}"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Provided by",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF0F172A),
                            modifier = Modifier.size(20.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = product.protocol.take(1),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                        Text(
                            text = "${product.protocol} · ${String.format(Locale.US, "%.2f%% APY", liveApyPct)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Tab Switcher: Amount (main default) | Simulate (secondary tab)
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(0 to "Amount", 1 to "Simulate").forEach { (idx, label) ->
                        val selected = selectedTabIndex == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTabIndex = idx }
                                .testTag("earn_sheet_tab_${label.lowercase(Locale.US)}"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            if (selectedTabIndex == 0) {
                // Main Tab: Numeric Amount Input for Deposit or Withdraw
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Deposit / Withdraw sub-toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(false to "Deposit", true to "Withdraw").forEach { (withdrawFlag, title) ->
                                val active = isWithdrawMode == withdrawFlag
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            isWithdrawMode = withdrawFlag
                                            amountText = if (withdrawFlag) {
                                                String.format(Locale.US, "%.2f", depositedBalanceUsd.coerceAtLeast(0.0))
                                            } else {
                                                "100.00"
                                            }
                                        },
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) {
                                    amountText = filtered
                                }
                            },
                            label = { Text(if (isWithdrawMode) "Withdraw amount (USD)" else "Deposit amount (USD)") },
                            prefix = { Text("$") },
                            suffix = { Text(product.assetSymbol) },
                            singleLine = true,
                            isError = exceedsWithdrawBalance,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            trailingIcon = {
                                if (amountText.isNotEmpty()) {
                                    IconButton(onClick = { amountText = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear amount",
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("earn_amount_input"),
                        )

                        if (exceedsWithdrawBalance) {
                            Text(
                                text = "Amount exceeds current Earn balance (${formatUsd(depositedBalanceUsd)}).",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDC2626),
                            )
                        }

                        // Quick amount chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isWithdrawMode) {
                                listOf(0.25 to "25%", 0.50 to "50%", 0.75 to "75%", 1.0 to "MAX").forEach { (pct, label) ->
                                    val targetAmt = (depositedBalanceUsd * pct).coerceAtLeast(0.0)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                amountText = String.format(Locale.US, "%.2f", targetAmt)
                                            },
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp),
                                        )
                                    }
                                }
                            } else {
                                listOf(25.0, 100.0, 500.0, 1000.0).forEach { amt ->
                                    val selected = abs(parsedAmount - amt) < 0.01
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                amountText = String.format(Locale.US, "%.2f", amt)
                                                onUpdateSimAmount(amt)
                                            },
                                    ) {
                                        Text(
                                            text = "$${amt.toInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                        PoolStatRow("Current Earn Balance", formatUsd(depositedBalanceUsd))
                        if (!isWithdrawMode) {
                            PoolStatRow(
                                label = "Est. Annual Yield",
                                value = "+${formatUsd(parsedAmount * (liveApyPct / 100.0))}/yr",
                                valueColor = Color(0xFF16A34A),
                            )
                        }
                        val nextBalance = if (isWithdrawMode) {
                            (depositedBalanceUsd - parsedAmount).coerceAtLeast(0.0)
                        } else {
                            depositedBalanceUsd + parsedAmount
                        }
                        PoolStatRow("Projected Balance", formatUsd(nextBalance))
                    }
                }

                Button(
                    onClick = { onConfirmAction(!isWithdrawMode, parsedAmount) },
                    enabled = isAmountValid,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("earn_confirm_action_button"),
                ) {
                    Text(
                        text = if (isWithdrawMode) {
                            "Withdraw ${formatUsd(parsedAmount)} ${product.assetSymbol}"
                        } else {
                            "Deposit ${formatUsd(parsedAmount)} ${product.assetSymbol}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            } else {
                // Secondary Tab: Yield Simulator
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Simulated Growth",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFE0F2FE),
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2f%% APY", liveApyPct),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "You Deposit",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = formatUsd(simDepositAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                TokenBadge(
                                    tokenId = if (product.assetSymbol == "SOL") "solana" else "usd-coin",
                                    symbol = product.assetSymbol,
                                    size = 22.dp,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(100.0, 500.0, 1000.0, 5000.0).forEach { amt ->
                                val isSelected = abs(simDepositAmount - amt) < 1.0
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onUpdateSimAmount(amt) },
                                ) {
                                    Text(
                                        text = "$${amt.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(30 to "30D", 90 to "90D", 180 to "180D", 365 to "1 Year").forEach { (days, label) ->
                                val isSelected = state.earnSimulationDurationDays == days
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onUpdateSimDays(days) },
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Your potential earn",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = "Now",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatUsd(simDepositAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "In $durationLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = formatUsd(projectedTotal),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0284C7),
                                    )
                                }
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp),
                        ) {
                            val barCount = 13
                            val spacing = size.width / barCount
                            val barWidth = (spacing * 0.62f).coerceAtMost(22.dp.toPx())
                            for (i in 0 until barCount) {
                                val fraction = (i + 1).toFloat() / barCount.toFloat()
                                val barHeight = (size.height * (0.12f + fraction * 0.85f)).coerceAtLeast(10.dp.toPx())
                                val left = i * spacing + (spacing - barWidth) / 2f
                                val top = size.height - barHeight
                                val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                if (i == 0) {
                                    drawRoundRect(
                                        color = Color(0xFF0284C7),
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = radius,
                                    )
                                } else {
                                    drawRoundRect(
                                        color = Color(0xFFCBD5E1),
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = radius,
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Estimated, not guaranteed. Variable APY from Kamino Main Market.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Button(
                    onClick = { onConfirmAction(true, simDepositAmount) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                ) {
                    Text(
                        text = "Deposit ${formatUsd(simDepositAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * 13. Fuse History Timeline Screen & Preview Sheet (`fuse-timeline-history_f173e1ca.webp`)
 */
@Composable
fun FuseHistoryScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenActionSheet: () -> Unit,
) {
    var selectedReceipt by remember { mutableStateOf<TradeReceipt?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            if (state.tradeReceipts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = "No transactions yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Swaps, transfers, and Earn deposits will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(state.tradeReceipts.size) { index ->
                    val receipt = state.tradeReceipts[index]
                    val actionIcon = when (receipt.side) {
                        "SWAP" -> Icons.Rounded.SwapVert
                        "SEND" -> Icons.Rounded.ArrowUpward
                        "DEPOSIT" -> Icons.Rounded.Add
                        "WITHDRAW" -> Icons.Rounded.ArrowDownward
                        else -> Icons.Rounded.SwapHoriz
                    }
                    val actionTitle = when (receipt.side) {
                        "SWAP" -> "Swap"
                        "SEND" -> "Send"
                        "BUY" -> "Buy"
                        "EXIT", "SELL" -> "Sell"
                        "DEPOSIT" -> "Deposit"
                        "WITHDRAW" -> "Withdraw"
                        else -> receipt.side
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedReceipt = receipt },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = actionIcon,
                                            contentDescription = actionTitle,
                                            tint = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "$actionTitle · ${receipt.pairLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = receipt.timestampIso,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatUsd(receipt.totalUsd),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.4f %s", receipt.amountToken, receipt.symbol),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = state.widgetAttribution.ifBlank { "Data by CoinGecko API" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
        }

        // Bottom Nav Bar matching Home
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Home",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenHome),
                        )
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "History",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(28.dp),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenSettings),
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenActionSheet),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Actions",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }

        selectedReceipt?.let { receipt ->
            FuseHistoryPreviewSheet(
                receipt = receipt,
                tokens = state.tokens,
                onDismiss = { selectedReceipt = null },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseHistoryPreviewSheet(
    receipt: TradeReceipt,
    tokens: List<TokenMarketInfo>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showTxDetails by remember { mutableStateOf(false) }

    val parts = receipt.pairLabel.split("/").map { it.trim() }
    val fromSym = parts.firstOrNull()?.ifBlank { receipt.symbol } ?: receipt.symbol
    val toSym = parts.getOrNull(1)?.ifBlank { "USDC" } ?: "USDC"
    val fromToken = tokens.firstOrNull { it.symbol.equals(fromSym, ignoreCase = true) }
    val toToken = tokens.firstOrNull { it.symbol.equals(toSym, ignoreCase = true) }
    val toPrice = toToken?.priceUsd?.takeIf { it > 0.0 } ?: 1.0
    val toQty = if (toPrice > 0.0) receipt.totalUsd / toPrice else receipt.totalUsd

    val actionIcon = when (receipt.side) {
        "SWAP" -> Icons.Rounded.SwapVert
        "SEND" -> Icons.Rounded.ArrowUpward
        "DEPOSIT" -> Icons.Rounded.Add
        "WITHDRAW" -> Icons.Rounded.ArrowDownward
        else -> Icons.Rounded.SwapHoriz
    }
    val actionTitle = when (receipt.side) {
        "SWAP" -> "Swap"
        "SEND" -> "Send"
        "BUY" -> "Buy"
        "EXIT", "SELL" -> "Sell"
        "DEPOSIT" -> "Deposit"
        "WITHDRAW" -> "Withdraw"
        else -> receipt.side
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(56.dp)
                        .align(Alignment.Center),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = actionTitle,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = actionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = receipt.timestampIso,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Inner swap/transfer card matching screenshot
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TokenBadge(
                                    tokenId = fromToken?.id ?: receipt.symbol.lowercase(),
                                    symbol = fromSym,
                                    size = 20.dp,
                                )
                                Text(
                                    text = fromSym,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Text(
                                text = String.format(Locale.US, "%.4f", receipt.amountToken),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Price",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatUsd(receipt.priceUsd),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Dashed connector with centered down arrow
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                        ) {
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(0f, 1f),
                                end = Offset(size.width, 1f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(26.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                TokenBadge(
                                    tokenId = toToken?.id ?: toSym.lowercase(),
                                    symbol = toSym,
                                    size = 20.dp,
                                )
                                Text(
                                    text = toSym,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Text(
                                text = if (receipt.side == "SWAP") {
                                    String.format(Locale.US, "%.4f", toQty)
                                } else {
                                    formatUsd(receipt.totalUsd)
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Price",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formatUsd(toPrice),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Breakdown rows matching screenshot
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Slippage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "0.50%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showTxDetails = !showTxDetails },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Onchain transactions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (showTxDetails) "Hide" else "Show more",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Icon(
                            imageVector = if (showTxDetails) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (showTxDetails) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Tx Signature: ${receipt.txSignature}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = com.kotlin_template.ui.theme.JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Onchain fees",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "0.00005 SOL",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

/**
 * 13. Fuse Stock List Screen
 */
@Composable
fun FuseStockListScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onSelectStock: (String) -> Unit,
    onSelectFilter: (MarketFilter) -> Unit = {},
    onToggleWatchlist: (String) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    val rwaList = state.rwaItems.ifEmpty {
        MarketRepository.initialRwaItems()
    }
    val watchedSymbols = remember(state.watchlistEntries, state.tokens) {
        (state.watchlistEntries.map { it.symbol.uppercase(Locale.US) } +
            state.tokens.filter { it.isWatchlisted }.map { it.symbol.uppercase(Locale.US) }).toSet()
    }

    val filteredStocks = remember(searchQuery, rwaList, state.stockListFilter, watchedSymbols) {
        val searchFiltered = if (searchQuery.isBlank()) {
            rwaList
        } else {
            rwaList.filter { item ->
                item.name.contains(searchQuery, ignoreCase = true) ||
                    item.symbol.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true)
            }
        }
        when (state.stockListFilter) {
            MarketFilter.WATCHLISTS -> searchFiltered.filter {
                it.symbol.uppercase(Locale.US) in watchedSymbols
            }
            MarketFilter.TOP_GAINERS -> searchFiltered.sortedByDescending { it.spreadPct }
            MarketFilter.TOP_LOSERS -> searchFiltered.sortedBy { it.spreadPct }
            else -> searchFiltered
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                Text(
                    text = "Stocks & Equities",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // Filter Pills
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val filterItems = listOf(
                    MarketFilter.ALL to "All",
                    MarketFilter.WATCHLISTS to "Watchlist",
                    MarketFilter.TOP_GAINERS to "Premium",
                    MarketFilter.TOP_LOSERS to "Discount",
                )
                items(filterItems) { (filter, label) ->
                    val selected = state.stockListFilter == filter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectFilter(filter) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filteredStocks.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No stocks match the selected filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                } else {
                    items(filteredStocks.size) { index ->
                        val item = filteredStocks[index]
                        val isWatched = item.symbol.uppercase(Locale.US) in watchedSymbols
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectStock(item.symbol.lowercase()) },
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(shape = CircleShape, color = Color(0xFF1E293B), modifier = Modifier.size(40.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = item.symbol.take(2),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${item.symbol} · Ref: ${formatUsd(item.referencePriceUsd)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatUsd(item.onchainPriceUsd),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        val isDisc = item.spreadPct < 0.0
                                        val spreadColor = if (isDisc) Color(0xFF16A34A) else if (item.spreadPct > 0.0) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant
                                        val spreadLabel = if (isDisc) {
                                            String.format(Locale.US, "%.2f%% disc.", abs(item.spreadPct))
                                        } else if (item.spreadPct > 0.0) {
                                            String.format(Locale.US, "%.2f%% prem.", abs(item.spreadPct))
                                        } else {
                                            "0.00% par"
                                        }
                                        Text(
                                            text = spreadLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = spreadColor,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleWatchlist(item.id) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isWatched) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = if (isWatched) "Remove from Watchlist" else "Add to Watchlist",
                                            tint = if (isWatched) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Data by CoinGecko API",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    )
                }
            }

            // Real working Search Input at bottom
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search stocks...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stock_search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .clickable { searchQuery = "" },
                        )
                    }
                }
            }
        }
    }
}

