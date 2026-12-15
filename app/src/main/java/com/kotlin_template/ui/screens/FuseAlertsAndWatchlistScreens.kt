package com.kotlin_template.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.kotlin_template.WalletUiState
import com.kotlin_template.data.TailBriefWatchlistEntry
import com.kotlin_template.model.AlertRuleType
import com.kotlin_template.model.HolderGuardSettings
import com.kotlin_template.model.MarketRepository
import com.kotlin_template.model.SolanaPayUriData
import com.kotlin_template.system.CrypinNfcPayHelper
import com.kotlin_template.system.CrypinNotificationHelper
import com.kotlin_template.system.NfcHardwareStatus
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import java.util.Locale
import kotlin.math.abs

@Composable
fun FuseAlertsScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onCheckNow: () -> Unit,
    onSendTestNotification: () -> Unit,
    onCreateAlert: (address: String, type: String, threshold: Double?, symbol: String, name: String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onToggleRwaAlert: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onUpdateWatchlistNote: (watchlistId: String, note: String) -> Unit,
    onOpenTokenDetails: (String) -> Unit,
    onOpenWidgetSheet: () -> Unit,
) {
    val context = LocalContext.current
    var notifGranted by remember { mutableStateOf(CrypinNotificationHelper.hasNotificationPermission(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifGranted = granted
        if (granted) {
            CrypinNotificationHelper.ensureChannel(context)
            onSendTestNotification()
        }
    }

    var showCreateAlertSheet by remember { mutableStateOf(false) }
    var prefillTokenIdForAlert by remember { mutableStateOf("solana") }
    var editingNoteEntry by remember { mutableStateOf<TailBriefWatchlistEntry?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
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
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("fuse_alerts_back_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Alerts & Watchlist",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${state.backendAlerts.count { it.enabled }} rules · ${state.watchlistEntries.size} watched",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !state.isEvaluatingAlerts, onClick = onCheckNow)
                                .testTag("fuse_alerts_refresh_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.isEvaluatingAlerts) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Check alerts now",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    prefillTokenIdForAlert = state.selectedTokenId
                                    showCreateAlertSheet = true
                                }
                                .testTag("fuse_alerts_add_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Create Alert",
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            // Native Notification Status Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (notifGranted) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (notifGranted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                            contentDescription = null,
                                            tint = if (notifGranted) Color(0xFF15803D) else Color(0xFFB45309),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (notifGranted) "Android Notifications Active" else "Notifications Disabled",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "Background 15m WorkManager + instant foreground checks",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("enable_notifications_button"),
                                ) {
                                    Text("Enable Notifications", color = Color.White, maxLines = 1)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onSendTestNotification,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("send_test_alert_button"),
                                ) {
                                    Text("Test Alert", maxLines = 1)
                                }
                            }

                            Button(
                                onClick = onCheckNow,
                                enabled = !state.isEvaluatingAlerts,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("evaluate_alerts_now_button"),
                            ) {
                                Text(
                                    text = if (state.isEvaluatingAlerts) "Checking..." else "Check Now",
                                    color = Color.White,
                                    maxLines = 1,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenWidgetSheet)
                                .testTag("alerts_pin_widget_cta"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Widgets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Pin Live Watchlist & Alert Widget to Home",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                                Text(
                                    text = "Pin →",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Armed Backend Alert Rules
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Armed Price & Safety Rules",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "+ New Rule",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    prefillTokenIdForAlert = state.selectedTokenId
                                    showCreateAlertSheet = true
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }

                    if (state.isAlertsLoading && state.backendAlerts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "Syncing alert rules...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else if (state.backendAlerts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "No price or safety rules armed yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Arm a price target, pool liquidity floor, or mint/freeze authority watcher for any Solana token.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = {
                                        prefillTokenIdForAlert = "solana"
                                        showCreateAlertSheet = true
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("Create First Alert")
                                }
                            }
                        }
                    } else {
                        state.backendAlerts.forEach { rule ->
                            val ruleMeta = AlertRuleType.fromApiType(rule.type)
                            val tokenId = MarketRepository.idForMint(rule.address) ?: rule.address
                            val thresholdText = when {
                                rule.threshold == null -> "Authority state monitor"
                                ruleMeta.unitSuffix == "$" -> String.format(Locale.US, "Target: $%.4f", rule.threshold)
                                ruleMeta.unitSuffix == "%" -> String.format(Locale.US, "Threshold: %.1f%%", rule.threshold)
                                else -> "Threshold: ${rule.threshold}"
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenTokenDetails(tokenId) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        TokenBadge(
                                            tokenId = tokenId,
                                            symbol = rule.symbol.ifBlank { "SOL" },
                                            size = 38.dp,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "${rule.symbol.ifBlank { rule.address.take(4) }} · ${ruleMeta.label}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Text(
                                                text = thresholdText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteAlert(rule.id) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete alert",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tokenized Stock Spread Alerts
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Tokenized Stock Spread Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    state.rwaItems.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenTokenDetails(item.symbol.lowercase(Locale.US)) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${item.symbol} (${item.name})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val spreadWord = if (item.isDiscount) "disc." else "prem."
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "Spread: %.2f%% %s · Trigger ≥ %.1f%%",
                                            abs(item.spreadPct),
                                            spreadWord,
                                            item.alertThresholdPct,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (item.isAlertTriggered) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = item.isAlertArmed,
                                    onCheckedChange = { onToggleRwaAlert(item.id) },
                                )
                            }
                        }
                    }
                }
            }

            // Enriched Watchlist Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Watchlist & Notes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    if (state.isWatchlistLoading && state.watchlistEntries.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "Enriching watchlist security...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else if (state.watchlistEntries.isEmpty()) {
                        val fallbackWatched = state.tokens.filter { it.isWatchlisted }
                        if (fallbackWatched.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Star any crypto or stock to track price, notes, and security here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            fallbackWatched.forEach { token ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenTokenDetails(token.id) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            TokenBadge(tokenId = token.id, symbol = token.symbol, size = 36.dp)
                                            Column {
                                                Text(
                                                    text = "${token.name} (${token.symbol})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                )
                                                Text(
                                                    text = formatUsd(token.priceUsd),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onToggleWatchlist(token.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "Remove from Watchlist",
                                                tint = Color(0xFFF59E0B),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        state.watchlistEntries.forEach { entry ->
                            val resolvedId = MarketRepository.idForMint(entry.address)
                                ?: state.tokens.firstOrNull { it.symbol.equals(entry.symbol, ignoreCase = true) }?.id
                                ?: entry.symbol.lowercase(Locale.US)
                            val scoreColor = when (entry.securityVerdict) {
                                "safe" -> Color(0xFF15803D)
                                "high_risk", "danger" -> Color(0xFFDC2626)
                                else -> Color(0xFFB45309)
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenTokenDetails(resolvedId) },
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            TokenBadge(
                                                tokenId = resolvedId,
                                                symbol = entry.symbol.ifBlank { "SOL" },
                                                size = 36.dp,
                                            )
                                            Column {
                                                Text(
                                                    text = "${entry.name.ifBlank { entry.symbol }} (${entry.symbol})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = buildString {
                                                        entry.priceUsd?.let { append(formatUsd(it)) }
                                                        entry.securityScore?.let {
                                                            if (isNotEmpty()) append(" · ")
                                                            append("Score ${it.toInt()}")
                                                        }
                                                        if (entry.alertsCount > 0) {
                                                            if (isNotEmpty()) append(" · ")
                                                            append("${entry.alertsCount} alerts")
                                                        }
                                                    }.ifBlank { "Watched on Tail Brief" },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = scoreColor,
                                                )
                                            }
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { editingNoteEntry = entry },
                                                modifier = Modifier.size(48.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit Note",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleWatchlist(resolvedId) },
                                                modifier = Modifier.size(48.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = "Remove from Watchlist",
                                                    tint = Color(0xFFF59E0B),
                                                )
                                            }
                                        }
                                    }

                                    if (!entry.note.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { editingNoteEntry = entry },
                                        ) {
                                            Text(
                                                text = "Note: ${entry.note}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            )
                                        }
                                    }

                                    if (!entry.securityOneLine.isNullOrBlank()) {
                                        Text(
                                            text = entry.securityOneLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Triggered Notifications Feed
            if (state.triggeredAlerts.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Triggered Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        state.triggeredAlerts.take(10).forEach { event ->
                            val resolvedId = MarketRepository.idForMint(event.address)
                                ?: event.symbol.lowercase(Locale.US)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenTokenDetails(resolvedId) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = event.triggeredAtLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = event.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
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
                        .navigationBarsPadding(),
                )
            }
        }
    }

    if (showCreateAlertSheet) {
        FuseCreateAlertSheet(
            state = state,
            initialTokenId = prefillTokenIdForAlert,
            onDismiss = { showCreateAlertSheet = false },
            onSubmit = { addr, type, threshold, sym, name ->
                onCreateAlert(addr, type, threshold, sym, name)
                showCreateAlertSheet = false
            },
        )
    }

    editingNoteEntry?.let { entry ->
        FuseWatchlistNoteSheet(
            symbol = entry.symbol,
            initialNote = entry.note.orEmpty(),
            onDismiss = { editingNoteEntry = null },
            onSave = { newNote ->
                onUpdateWatchlistNote(entry.watchlistId, newNote)
                editingNoteEntry = null
            },
        )
    }
}

@Composable
fun FuseSpendGuardScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onUpdateSettings: (HolderGuardSettings) -> Unit,
    onOpenTokenDetails: (String) -> Unit,
    onOpenAlerts: () -> Unit,
) {
    val settings = state.holderGuardSettings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 48.dp),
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("fuse_spend_guard_back_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Spend Guard",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Pre-trade authority & liquidity protection",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFDCFCE7),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Armed",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                            )
                        }
                    }
                }
            }

            // Guard Settings Switches Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Protection Thresholds",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mint & Freeze Authority Guard",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Flag swaps & fire alerts when authority is active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.watchMintFreezeAuthority,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(watchMintFreezeAuthority = it))
                                },
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Top-10 Concentration Monitor",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Warn before swapping tokens with >50% top-10 share",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.watchTop10Jump,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(watchTop10Jump = it))
                                },
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Biometric Confirm on Flagged Trades",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Require fingerprint/PIN before signing high-risk exits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.requireBiometricForFlaggedExit,
                                onCheckedChange = {
                                    onUpdateSettings(settings.copy(requireBiometricForFlaggedExit = it))
                                },
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Liquidity Drop Alert Sensitivity (${settings.liquidityDropThresholdPct}%)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(10, 20, 35, 50).forEach { pct ->
                                    val selected = settings.liquidityDropThresholdPct == pct
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 42.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                onUpdateSettings(settings.copy(liquidityDropThresholdPct = pct))
                                            },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Guard Findings
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Guard Status & Findings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Manage Alerts →",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenAlerts)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }

                    state.holderGuardAlerts.forEach { guardAlert ->
                        val isSafe = !guardAlert.mintOrFreezeChanged && guardAlert.liquidityDropPct == 0.0
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenTokenDetails(guardAlert.tokenId) },
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isSafe) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = if (isSafe) Color(0xFF16A34A) else Color(0xFFB45309),
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${guardAlert.symbol} · ${guardAlert.severityLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = guardAlert.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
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
                        .navigationBarsPadding(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseCreateAlertSheet(
    state: WalletUiState,
    initialTokenId: String,
    onDismiss: () -> Unit,
    onSubmit: (address: String, type: String, threshold: Double?, symbol: String, name: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableTokens = remember(state.tokens) {
        state.tokens.filter { !it.solanaMint.isNullOrBlank() || MarketRepository.knownSolanaMints().containsKey(it.id) }
            .ifEmpty { MarketRepository.initialTokens() }
    }
    var selectedTokenId by remember(initialTokenId) {
        mutableStateOf(
            availableTokens.firstOrNull {
                it.id.equals(initialTokenId, ignoreCase = true) ||
                    it.symbol.equals(initialTokenId, ignoreCase = true)
            }?.id ?: availableTokens.first().id
        )
    }
    val selectedToken = availableTokens.firstOrNull { it.id == selectedTokenId } ?: availableTokens.first()
    var selectedType by remember { mutableStateOf(AlertRuleType.PRICE_ABOVE) }
    var thresholdText by remember(selectedTokenId, selectedType) {
        val defaultVal = when (selectedType) {
            AlertRuleType.PRICE_ABOVE -> String.format(Locale.US, "%.4f", selectedToken.priceUsd * 1.05)
            AlertRuleType.PRICE_BELOW -> String.format(Locale.US, "%.4f", selectedToken.priceUsd * 0.95)
            AlertRuleType.LIQUIDITY_DROP_PCT -> "20"
            AlertRuleType.LIQUIDITY_BELOW_USD -> "100000"
            AlertRuleType.HOLDER_SHARE_ABOVE -> "50"
            AlertRuleType.MINT_AUTHORITY_CHANGE, AlertRuleType.FREEZE_AUTHORITY_CHANGE -> ""
        }
        mutableStateOf(defaultVal)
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
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Create Native Alert",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Token chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableTokens.take(8), key = { it.id }) { item ->
                    val active = item.id == selectedToken.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedTokenId = item.id },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TokenBadge(tokenId = item.id, symbol = item.symbol, size = 18.dp)
                            Text(
                                text = item.symbol,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            // Rule Type chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AlertRuleType.entries) { ruleType ->
                    val active = ruleType == selectedType
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedType = ruleType },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = ruleType.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }

            if (selectedType.requiresThreshold) {
                OutlinedTextField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it },
                    label = { Text("${selectedType.thresholdHint} (${selectedType.unitSuffix})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (selectedType == AlertRuleType.PRICE_ABOVE || selectedType == AlertRuleType.PRICE_BELOW) {
                    val multipliers = if (selectedType == AlertRuleType.PRICE_ABOVE) {
                        listOf("+2%" to 1.02, "+5%" to 1.05, "+10%" to 1.10, "+25%" to 1.25)
                    } else {
                        listOf("-2%" to 0.98, "-5%" to 0.95, "-10%" to 0.90, "-20%" to 0.80)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        multipliers.forEach { (label, factor) ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        thresholdText = String.format(Locale.US, "%.4f", selectedToken.priceUsd * factor)
                                    },
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Monitors Solana on-chain ${selectedType.label.lowercase(Locale.US)} events and triggers a high-priority Android notification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            val mint = selectedToken.solanaMint
                ?: MarketRepository.knownSolanaMints()[selectedToken.id]
                ?: selectedToken.id
            val parsedThreshold = if (selectedType.requiresThreshold) thresholdText.toDoubleOrNull() else null
            val validSubmit = !selectedType.requiresThreshold || (parsedThreshold != null && parsedThreshold > 0.0)

            Button(
                onClick = {
                    if (validSubmit) {
                        onSubmit(
                            mint,
                            selectedType.apiType,
                            parsedThreshold,
                            selectedToken.symbol,
                            selectedToken.name,
                        )
                    }
                },
                enabled = validSubmit,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("create_alert_submit_button"),
            ) {
                Text(
                    text = "Arm Alert for ${selectedToken.symbol}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseWatchlistNoteSheet(
    symbol: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteText by remember(initialNote) { mutableStateOf(initialNote) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Watchlist Note · $symbol",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Thesis, target exit, or guard reminder") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onSave(noteText) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text("Save Note", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseNfcPayModal(
    host: FragmentActivity,
    nfcError: String?,
    onDismiss: () -> Unit,
    onTagParsed: (SolanaPayUriData) -> Unit,
    onTagError: (String) -> Unit,
    onSwitchToQrScan: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hwStatus by remember { mutableStateOf(CrypinNfcPayHelper.getHardwareStatus(host)) }
    var manualNdefInput by remember { mutableStateOf("") }

    DisposableEffect(host, hwStatus) {
        if (hwStatus == NfcHardwareStatus.READY) {
            CrypinNfcPayHelper.enableReaderMode(
                activity = host,
                onTagParsed = onTagParsed,
                onUnrecognizedTag = onTagError,
            )
        }
        onDispose {
            CrypinNfcPayHelper.disableReaderMode(host)
        }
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
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NFC Tap to Pay",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close NFC Pay",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = when (hwStatus) {
                    NfcHardwareStatus.READY -> Color(0xFFDCFCE7)
                    NfcHardwareStatus.DISABLED -> Color(0xFFFEF3C7)
                    NfcHardwareStatus.UNSUPPORTED -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.size(84.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Nfc,
                        contentDescription = "NFC Reader",
                        tint = when (hwStatus) {
                            NfcHardwareStatus.READY -> Color(0xFF15803D)
                            NfcHardwareStatus.DISABLED -> Color(0xFFB45309)
                            NfcHardwareStatus.UNSUPPORTED -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(40.dp),
                    )
                }
            }

            Text(
                text = when (hwStatus) {
                    NfcHardwareStatus.READY -> "Hold an NFC Solana Pay tag or terminal near your phone"
                    NfcHardwareStatus.DISABLED -> "NFC is turned off on this device"
                    NfcHardwareStatus.UNSUPPORTED -> "NFC reader hardware is unavailable on this device"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Text(
                text = when (hwStatus) {
                    NfcHardwareStatus.READY -> "Reader active — NDEF Solana Pay URI or Base58 tags open straight into Send."
                    NfcHardwareStatus.DISABLED -> "Enable NFC in Android Settings, or scan a QR code instead."
                    NfcHardwareStatus.UNSUPPORTED -> "Use Scan QR or paste a Solana Pay URI below to pay."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (!nfcError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFEE2E2),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = nfcError,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDC2626),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (hwStatus == NfcHardwareStatus.DISABLED) {
                Button(
                    onClick = {
                        CrypinNfcPayHelper.openNfcSettings(host)
                        hwStatus = CrypinNfcPayHelper.getHardwareStatus(host)
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open NFC Settings", color = Color.White)
                }
            }

            OutlinedTextField(
                value = manualNdefInput,
                onValueChange = { manualNdefInput = it },
                label = { Text("Paste Solana address or solana: URI") },
                singleLine = true,
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val detected = SolanaAddressParser.inspectClipboard(host)
                            if (detected != null) {
                                manualNdefInput = detected.rawText
                            }
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = "Paste from clipboard",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSwitchToQrScan()
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan QR")
                }

                val parsedManual = SolanaAddressParser.parseInput(manualNdefInput)
                Button(
                    onClick = {
                        if (parsedManual != null) {
                            onTagParsed(parsedManual)
                        } else {
                            onTagError("Enter a valid Solana address or solana: payment URI")
                        }
                    },
                    enabled = manualNdefInput.isNotBlank(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text("Continue to Send", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
