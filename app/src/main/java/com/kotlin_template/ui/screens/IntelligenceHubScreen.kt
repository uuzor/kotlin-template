package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview
import com.kotlin_template.ui.components.AppIcon

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kotlin_template.R
import com.kotlin_template.WalletUiState
import com.kotlin_template.model.HolderGuardAlert
import com.kotlin_template.model.HolderGuardSettings
import com.kotlin_template.model.IntelTab
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.SmartMoneySignal
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.system.CrypinNotificationHelper
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun IntelligenceHubScreen(
    state: WalletUiState,
    onBack: () -> Unit,
    onSelectIntelTab: (IntelTab) -> Unit,
    onUpdateGuardSettings: (HolderGuardSettings) -> Unit,
    onTestHolderAlert: (HolderGuardAlert) -> Unit,
    onOneTapExit: (tokenId: String) -> Unit,
    onRunSafetyCheck: (addressOrId: String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onDismissClipboard: () -> Unit,
    onVoiceAsk: () -> Unit,
    onToggleRwaAlert: (String) -> Unit,
    onRefreshRwa: () -> Unit,
    onTestDivergenceAlert: (RwaDivergenceItem) -> Unit,
    onTradeRwaSpread: (RwaDivergenceItem) -> Unit,
    onTestSmartMoneyAlert: (SmartMoneySignal) -> Unit,
    onOpenToken: (String) -> Unit,
    onShowWidgetPreview: () -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var notifGranted by remember {
        mutableStateOf(CrypinNotificationHelper.hasNotificationPermission(context))
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifGranted = granted
    }

    CrypinBackdrop(modifier = Modifier.testTag("intelligence_hub_screen")) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = CrypinTheme.dimens.screenHorizontalPadding, end = CrypinTheme.dimens.screenHorizontalPadding, top = CrypinTheme.spacing.sm, bottom = CrypinTheme.spacing.xl + CrypinTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                        .heightIn(max = CrypinTheme.dimens.headerHeight),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        containerSize = CrypinTheme.iconSizes.containerSmall,
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tint = MaterialTheme.colorScheme.onBackground,
                        onClick = onBack,
                        testTag = "intel_back_button",
                    )
                    Text(
                        text = stringResource(R.string.intel_hub_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = CrypinTheme.spacing.sm),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(CrypinTheme.spacing.xs)) {
                        AppIcon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice Assistant",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onVoiceAsk,
                            testTag = "intel_voice_button",
                        )
                        AppIcon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "Scan QR",
                            containerSize = CrypinTheme.iconSizes.containerSmall,
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tint = MaterialTheme.colorScheme.onBackground,
                            onClick = onOpenQrScanner,
                            testTag = "intel_qr_button",
                        )
                    }
                }
            }

            // Clean underline tab strip (no pill chips)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IntelTab.entries.forEach { tab ->
                            val selected = tab == state.selectedIntelTab
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectIntelTab(tab) }
                                    .padding(horizontal = 4.dp, vertical = 8.dp)
                                    .testTag("intel_tab_${tab.name.lowercase()}"),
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
                                        .width(36.dp)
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

            // Clipboard Inline Detection Alert
            state.clipboardBanner?.let { clip ->
                if (!clip.dismissed) {
                    item {
                        ClipboardAlertBanner(
                            addressOrMint = clip.addressOrMint,
                            isWrongNetwork = clip.isWrongNetworkAddress,
                            onCheck = { onRunSafetyCheck(clip.addressOrMint) },
                            onDismiss = onDismissClipboard,
                        )
                    }
                }
            }

            // Notification Permission inline prompt
            if (!notifGranted && (state.selectedIntelTab == IntelTab.HOLDER_GUARD || state.selectedIntelTab == IntelTab.RWA_DIVERGENCE)) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Enable Push Alerts",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "Required for Holder Guard rug alarms & RWA divergence alerts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Button(
                                onClick = {
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        notifGranted = true
                                    }
                                },
                                shape = RoundedCornerShape(50),
                            ) {
                                Text("Allow")
                            }
                        }
                    }
                }
            }

            when (state.selectedIntelTab) {
                IntelTab.HOLDER_GUARD -> {
                    holderGuardTabItems(
                        state = state,
                        onUpdateSettings = onUpdateGuardSettings,
                        onTestAlert = onTestHolderAlert,
                        onOneTapExit = onOneTapExit,
                    )
                }
                IntelTab.EXIT_PLANNER -> {
                    exitPlannerTabItems(
                        state = state,
                        onLaunchExitWizard = onOneTapExit,
                        onShowWidgetPreview = onShowWidgetPreview,
                    )
                }
                IntelTab.RWA_DIVERGENCE -> {
                    rwaDivergenceTabItems(
                        state = state,
                        onRefreshRwa = onRefreshRwa,
                        onToggleRwaAlert = onToggleRwaAlert,
                        onTestDivergenceAlert = onTestDivergenceAlert,
                        onTradeRwaSpread = onTradeRwaSpread,
                        onShowWidgetPreview = onShowWidgetPreview,
                    )
                }
                IntelTab.SMART_MONEY -> {
                    smartMoneyTabItems(
                        state = state,
                        onTestSmartMoneyAlert = onTestSmartMoneyAlert,
                        onOpenToken = onOpenToken,
                    )
                }
                IntelTab.SAFETY_CHECK -> {
                    safetyCheckTabItems(
                        state = state,
                        onRunSafetyCheck = onRunSafetyCheck,
                        onOpenQrScanner = onOpenQrScanner,
                        onOneTapExit = onOneTapExit,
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
    }
}

@Composable
fun ClipboardAlertBanner(
    addressOrMint: String,
    isWrongNetwork: Boolean,
    onCheck: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = CrypinTheme.colors
    val tint = if (isWrongNetwork) ext.loss else MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
            .testTag("clipboard_alert_banner"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (isWrongNetwork) Icons.Rounded.Warning else Icons.Rounded.ContentPaste,
                contentDescription = null,
                tint = tint,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isWrongNetwork) {
                        "Wrong-Network (0x EVM) Address Copied"
                    } else {
                        "Solana Address Detected on Clipboard"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = tint,
                )
                Text(
                    text = "${addressOrMint.take(8)}…${addressOrMint.takeLast(6)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            if (!isWrongNetwork) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCheck() }
                        .testTag("clipboard_run_check_button"),
                ) {
                    Text(
                        text = "Inspect",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
            Text(
                text = "✕",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clickable { onDismiss() }
                    .padding(4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun androidx.compose.foundation.lazy.LazyListScope.holderGuardTabItems(
    state: WalletUiState,
    onUpdateSettings: (HolderGuardSettings) -> Unit,
    onTestAlert: (HolderGuardAlert) -> Unit,
    onOneTapExit: (String) -> Unit,
) {
    item {
        val settings = state.holderGuardSettings
        var thresholdExpanded by remember { mutableStateOf(false) }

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
                    text = "Holder Guard Rules",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Monitors held tokens via live on-chain security, top-10 concentration, and pool liquidity.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mint / Freeze authority changes", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.watchMintFreezeAuthority,
                        onCheckedChange = { onUpdateSettings(settings.copy(watchMintFreezeAuthority = it)) },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Top-10 holder concentration jump", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.watchTop10Jump,
                        onCheckedChange = { onUpdateSettings(settings.copy(watchTop10Jump = it)) },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Biometric gate for flagged exits", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.requireBiometricForFlaggedExit,
                        onCheckedChange = { onUpdateSettings(settings.copy(requireBiometricForFlaggedExit = it)) },
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = thresholdExpanded,
                    onExpandedChange = { thresholdExpanded = !thresholdExpanded },
                ) {
                    OutlinedTextField(
                        value = "Drop > ${settings.liquidityDropThresholdPct}% triggers rug alarm",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Liquidity Drop Threshold") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = thresholdExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = thresholdExpanded,
                        onDismissRequest = { thresholdExpanded = false },
                    ) {
                        listOf(10, 20, 35, 50).forEach { pct ->
                            DropdownMenuItem(
                                text = { Text("Drop > $pct%") },
                                onClick = {
                                    onUpdateSettings(settings.copy(liquidityDropThresholdPct = pct))
                                    thresholdExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    items(state.holderGuardAlerts, key = { it.id }) { alert ->
        val ext = CrypinTheme.colors
        val isWarning = alert.liquidityDropPct >= 10.0 || alert.mintOrFreezeChanged
        val accent = if (isWarning) ext.loss else ext.gain
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = accent,
                        )
                        Text(
                            text = "${alert.symbol} • ${alert.severityLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = alert.detectedAtLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = alert.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onTestAlert(alert) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("guard_test_push_${alert.id}"),
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Push Alert")
                    }
                    Button(
                        onClick = { onOneTapExit(alert.tokenId) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isWarning) ext.loss else MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("guard_exit_${alert.id}"),
                    ) {
                        Text("One-Tap Exit")
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.safetyCheckTabItems(
    state: WalletUiState,
    onRunSafetyCheck: (String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onOneTapExit: (String) -> Unit,
) {
    item {
        val context = LocalContext.current
        val ext = CrypinTheme.colors
        var addressInput by remember(state.safetyCheckQuery) { mutableStateOf(state.safetyCheckQuery) }
        var showFlagsAccordion by remember { mutableStateOf(true) }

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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Token Address Safety Check",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        placeholder = { Text("Paste Solana mint or token ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("safety_address_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onRunSafetyCheck(addressInput) },
                            enabled = addressInput.isNotBlank() && !state.isSafetyLoading,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("safety_run_button"),
                        ) {
                            if (state.isSafetyLoading) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text("Run Audit")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenQrScanner,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan QR")
                        }
                    }
                }
            }

            state.activeSecurityReport?.let { report: TokenSecurityReport ->
                val badgeColor = if (report.isFlagged) ext.loss else ext.gain
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safety_report_card"),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${report.name} (${report.symbol})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = "${report.sourceLabel} • ${formatUsd(report.priceUsd)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badgeColor.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "GT ${report.gtScore.toInt()}/100",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (report.gtScore / 100.0).toFloat().coerceIn(0f, 1f) },
                            color = badgeColor,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        SafetyStatRow("Mint Authority", if (report.mintAuthorityEnabled) "ENABLED (Risk)" else "Revoked", report.mintAuthorityEnabled)
                        SafetyStatRow("Freeze Authority", if (report.freezeAuthorityEnabled) "ENABLED (Risk)" else "Revoked", report.freezeAuthorityEnabled)
                        SafetyStatRow(
                            "Top-10 Holders",
                            String.format(Locale.US, "%.1f%%", report.top10HoldersPct),
                            report.top10HoldersPct > 35.0,
                        )
                        SafetyStatRow(
                            "Pool Liquidity",
                            formatCompactUsd(report.poolLiquidityUsd),
                            report.poolLiquidityUsd < 50_000.0,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFlagsAccordion = !showFlagsAccordion }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Security Risk Notes (${report.riskFlags.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Icon(
                                imageVector = if (showFlagsAccordion) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                            )
                        }

                        AnimatedVisibility(visible = showFlagsAccordion) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (report.riskFlags.isEmpty()) {
                                    Text(
                                        text = "No critical authority or concentration risks flagged.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.gain,
                                    )
                                } else {
                                    report.riskFlags.forEach { flag ->
                                        Text(
                                            text = "• $flag",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.loss,
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { CrypinShareHelper.shareSafetyReport(context, report) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Share Report")
                            }
                            if (report.tokenId != null) {
                                Button(
                                    onClick = { onOneTapExit(report.tokenId) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (report.isFlagged) ext.loss else MaterialTheme.colorScheme.primary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                ) {
                                    Text(if (report.isFlagged) "Exit Token" else "Trade")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyStatRow(label: String, value: String, isRisky: Boolean) {
    val ext = CrypinTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            color = if (isRisky) ext.loss else ext.gain,
        )
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun IntelligencePreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        IntelligenceHubScreen(state = WalletUiState(), onBack = {}, onSelectIntelTab = {}, onUpdateGuardSettings = {}, onTestHolderAlert = {}, onOneTapExit = {}, onRunSafetyCheck = {}, onOpenQrScanner = {}, onDismissClipboard = {}, onVoiceAsk = {}, onToggleRwaAlert = {}, onRefreshRwa = {}, onTestDivergenceAlert = {}, onTradeRwaSpread = {}, onTestSmartMoneyAlert = {}, onOpenToken = {}, onShowWidgetPreview = {})
    }
}

@Preview(name = "Guard hub · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun IntelligencePreviewContentPreview320() {
    IntelligencePreviewContent()
}

@Preview(name = "Guard hub · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun IntelligencePreviewContentPreview411() {
    IntelligencePreviewContent()
}

@Preview(name = "Guard hub · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun IntelligencePreviewContentPreview600() {
    IntelligencePreviewContent()
}

// endregion
