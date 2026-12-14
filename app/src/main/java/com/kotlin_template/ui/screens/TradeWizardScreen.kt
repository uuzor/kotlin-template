package com.kotlin_template.ui.screens
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview
import com.kotlin_template.ui.components.AppIcon

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kotlin_template.WalletUiState
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.model.LiquidityPoolQuote
import com.kotlin_template.model.TradeReceipt
import com.kotlin_template.model.TradeWizardMode
import com.kotlin_template.model.TradeWizardStep
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.ui.components.ChangeIndicatorText
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeWizardScreen(
    state: WalletUiState,
    initialMode: TradeWizardMode,
    initialTokenId: String,
    initialStep: TradeWizardStep,
    latestReceipt: TradeReceipt?,
    onBack: () -> Unit,
    onExecuteConfirmedTrade: (
        mode: TradeWizardMode,
        fromTokenId: String,
        toTokenId: String,
        amountOrUsd: Double,
        requireBiometrics: Boolean,
        isFlagged: Boolean,
        onSigned: () -> Unit,
    ) -> Unit,
    onExportCsv: () -> Unit,
) {
    val context = LocalContext.current
    val ext = CrypinTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var currentStep by remember(initialStep) { mutableStateOf(initialStep) }
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedTokenId by remember(initialTokenId) { mutableStateOf(initialTokenId) }
    var swapToTokenId by remember {
        mutableStateOf(if (initialTokenId == "usd-coin") "solana" else "usd-coin")
    }
    var tokenSearch by remember { mutableStateOf("") }
    var filterHeldOnly by remember { mutableStateOf(initialMode == TradeWizardMode.SELL) }
    var amountInput by remember { mutableStateOf(if (initialMode == TradeWizardMode.BUY) "250" else "1.0") }

    val primaryToken = state.tokens.firstOrNull { it.id == selectedTokenId } ?: state.tokens.first()
    val counterToken = state.tokens.firstOrNull { it.id == swapToTokenId && it.id != primaryToken.id }
        ?: state.tokens.firstOrNull { it.id != primaryToken.id }
        ?: state.tokens.last()

    val numericAmount = amountInput.toDoubleOrNull() ?: 0.0
    val orderUsd = if (mode == TradeWizardMode.BUY) numericAmount else numericAmount * primaryToken.priceUsd
    val tokenQty = if (mode == TradeWizardMode.BUY) {
        if (primaryToken.priceUsd > 0) numericAmount / primaryToken.priceUsd else 0.0
    } else {
        numericAmount
    }

    val backend = remember(context) { TailBriefApiService(context) }
    val exitPools = remember(primaryToken.id, orderUsd) {
        backend.buildDerivedPools(
            symbol = primaryToken.symbol,
            totalLiquidityUsd = maxOf(150_000.0, primaryToken.volume24hUsd * 0.08),
            volume24hUsd = maxOf(250_000.0, primaryToken.volume24hUsd),
            sellUsd = maxOf(50.0, orderUsd),
        )
    }
    var selectedPoolIndex by remember(primaryToken.id) { mutableStateOf(0) }
    var poolDropdownExpanded by remember { mutableStateOf(false) }
    val activePool: LiquidityPoolQuote = exitPools.getOrElse(selectedPoolIndex) { exitPools.first() }

    var showPoolAccordion by remember { mutableStateOf(false) }
    var showAuditAccordion by remember { mutableStateOf(true) }
    var ackSlippageChecked by remember { mutableStateOf(true) }
    var requireBiometricGate by remember { mutableStateOf(state.holderGuardSettings.requireBiometricForFlaggedExit) }

    val isFlaggedToken = state.activeSecurityReport?.tokenId == primaryToken.id &&
        state.activeSecurityReport?.isFlagged == true

    BackHandler {
        when (currentStep) {
            TradeWizardStep.SELECT_TOKEN -> onBack()
            TradeWizardStep.ENTER_AMOUNT -> currentStep = TradeWizardStep.SELECT_TOKEN
            TradeWizardStep.CONFIRM -> currentStep = TradeWizardStep.ENTER_AMOUNT
            TradeWizardStep.RECEIPT -> onBack()
        }
    }

    CrypinBackdrop(modifier = Modifier.testTag("trade_wizard_screen")) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = CrypinTheme.dimens.screenHorizontalPadding, end = CrypinTheme.dimens.screenHorizontalPadding, top = CrypinTheme.spacing.sm, bottom = CrypinTheme.spacing.xl + CrypinTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar + Mode title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        containerSize = CrypinTheme.iconSizes.containerSmall,
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tint = MaterialTheme.colorScheme.onBackground,
                        onClick = {
                            when (currentStep) {
                                TradeWizardStep.SELECT_TOKEN, TradeWizardStep.RECEIPT -> onBack()
                                TradeWizardStep.ENTER_AMOUNT -> currentStep = TradeWizardStep.SELECT_TOKEN
                                TradeWizardStep.CONFIRM -> currentStep = TradeWizardStep.ENTER_AMOUNT
                            }
                        },
                        testTag = "wizard_back_button",
                    )

                    Text(
                        text = "${mode.label} Flow",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.size(CrypinTheme.iconSizes.containerSmall))
                }
            }

            // Centered Step Progress Bar (chip-free)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Step ${currentStep.index + 1} of ${TradeWizardStep.entries.size} • ${currentStep.label.substringAfter(". ")}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    LinearProgressIndicator(
                        progress = { (currentStep.index + 1) / TradeWizardStep.entries.size.toFloat() },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            when (currentStep) {
                TradeWizardStep.SELECT_TOKEN -> {
                    item {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        ) {
                            TradeWizardMode.entries.forEachIndexed { index, m ->
                                SegmentedButton(
                                    selected = mode == m,
                                    onClick = {
                                        mode = m
                                        filterHeldOnly = m == TradeWizardMode.SELL
                                        amountInput = if (m == TradeWizardMode.BUY) "250" else "1.0"
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = TradeWizardMode.entries.size,
                                    ),
                                ) {
                                    Text(m.label)
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedTextField(
                                value = tokenSearch,
                                onValueChange = { tokenSearch = it },
                                placeholder = { Text("Search Solana assets") },
                                singleLine = true,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_token_search"),
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = !filterHeldOnly,
                                    onClick = { filterHeldOnly = false },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                ) {
                                    Text("All Markets")
                                }
                                SegmentedButton(
                                    selected = filterHeldOnly,
                                    onClick = { filterHeldOnly = true },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                ) {
                                    Text("Held Balances")
                                }
                            }
                        }
                    }

                    val candidates = state.tokens.filter { t ->
                        val matchesQuery = tokenSearch.isBlank() ||
                            t.name.contains(tokenSearch, ignoreCase = true) ||
                            t.symbol.contains(tokenSearch, ignoreCase = true)
                        val matchesHold = !filterHeldOnly || t.holdingsAmount > 0.0
                        matchesQuery && matchesHold
                    }

                    items(candidates, key = { "wiz_tok_${it.id}" }) { item ->
                        val selected = item.id == selectedTokenId
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    selectedTokenId = item.id
                                    currentStep = TradeWizardStep.ENTER_AMOUNT
                                }
                                .testTag("wizard_select_${item.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = {
                                        selectedTokenId = item.id
                                        currentStep = TradeWizardStep.ENTER_AMOUNT
                                    },
                                )
                                TokenBadge(
                                    tokenId = item.id,
                                    symbol = item.symbol,
                                    imageUrl = item.imageUrl,
                                    size = 38.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%s • Bal %.4f",
                                            item.symbol,
                                            item.holdingsAmount,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatUsd(item.priceUsd),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    ChangeIndicatorText(changePct = item.change24hPct)
                                }
                            }
                        }
                    }
                }

                TradeWizardStep.ENTER_AMOUNT -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    TokenBadge(
                                        tokenId = primaryToken.id,
                                        symbol = primaryToken.symbol,
                                        imageUrl = primaryToken.imageUrl,
                                        size = 36.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${mode.label} ${primaryToken.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = "Spot Price: ${formatUsd(primaryToken.priceUsd)} • Bal ${String.format(Locale.US, "%.4f", primaryToken.holdingsAmount)} ${primaryToken.symbol}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { next ->
                                        if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) {
                                            amountInput = next
                                        }
                                    },
                                    label = {
                                        Text(if (mode == TradeWizardMode.BUY) "Amount in USD" else "Amount in ${primaryToken.symbol}")
                                    },
                                    prefix = { if (mode == TradeWizardMode.BUY) Text("$") },
                                    suffix = { if (mode != TradeWizardMode.BUY) Text(primaryToken.symbol) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done,
                                    ),
                                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_amount_input"),
                                )

                                // Chip-free quick amount segmented bar
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    if (mode == TradeWizardMode.BUY) {
                                        val presets = listOf("100", "250", "500", "1000")
                                        presets.forEachIndexed { idx, preset ->
                                            SegmentedButton(
                                                selected = amountInput == preset,
                                                onClick = { amountInput = preset },
                                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = presets.size),
                                            ) {
                                                Text("$$preset", maxLines = 1)
                                            }
                                        }
                                    } else {
                                        val pcts = listOf(0.25, 0.50, 0.75, 1.0)
                                        pcts.forEachIndexed { idx, pct ->
                                            val label = if (pct == 1.0) "MAX" else "${(pct * 100).toInt()}%"
                                            SegmentedButton(
                                                selected = false,
                                                onClick = {
                                                    val base = if (primaryToken.holdingsAmount > 0.0) primaryToken.holdingsAmount else 5.0
                                                    amountInput = String.format(Locale.US, "%.4f", base * pct)
                                                },
                                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = pcts.size),
                                            ) {
                                                Text(label, maxLines = 1)
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = if (mode == TradeWizardMode.BUY) {
                                        String.format(Locale.US, "Estimated Receive: %.5f %s", tokenQty, primaryToken.symbol)
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "Estimated Value: %s (~%.4f %s)",
                                            formatUsd(orderUsd),
                                            if (counterToken.priceUsd > 0) orderUsd / counterToken.priceUsd else 0.0,
                                            counterToken.symbol,
                                        )
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    // Exit Planner Pool Dropdown + Accordion
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = poolDropdownExpanded,
                                    onExpandedChange = { poolDropdownExpanded = !poolDropdownExpanded },
                                ) {
                                    OutlinedTextField(
                                        value = "${activePool.dexName} (${String.format(Locale.US, "%.2f%%", activePool.estimatedSlippagePct)} slip)",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Routing / Exit Pool") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = poolDropdownExpanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                    )
                                    ExposedDropdownMenu(
                                        expanded = poolDropdownExpanded,
                                        onDismissRequest = { poolDropdownExpanded = false },
                                    ) {
                                        exitPools.forEachIndexed { idx, pool ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "${pool.dexName} • Liq ${formatCompactUsd(pool.liquidityUsd)} • ${String.format(Locale.US, "%.2f%%", pool.estimatedSlippagePct)} slip"
                                                    )
                                                },
                                                onClick = {
                                                    selectedPoolIndex = idx
                                                    poolDropdownExpanded = false
                                                },
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showPoolAccordion = !showPoolAccordion }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Pool Liquidity & Exit Time Breakdown",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Icon(
                                        imageVector = if (showPoolAccordion) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "Toggle breakdown",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                AnimatedVisibility(visible = showPoolAccordion) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Liquidity: ${formatCompactUsd(activePool.liquidityUsd)} • 24h Vol: ${formatCompactUsd(activePool.volume24hUsd)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "Realistic Exit Cost: %.2f%% slippage • Est. fill time ~%.1f min",
                                                activePool.estimatedSlippagePct,
                                                activePool.estimatedExitMinutes,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { currentStep = TradeWizardStep.CONFIRM },
                            enabled = numericAmount > 0.0,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                                .heightIn(min = 52.dp)
                                .testTag("wizard_to_confirm_button"),
                        ) {
                            Text("Continue to Review")
                        }
                    }
                }

                TradeWizardStep.CONFIRM -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isFlaggedToken) ext.loss else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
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
                                        text = "Review ${mode.label} Order",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    val tooltipState = rememberTooltipState(isPersistent = true)
                                    TooltipBox(
                                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                        tooltip = {
                                            PlainTooltip {
                                                Text("Routes through ${activePool.dexName} and signs via Seeker Connect / Fake Wallet.")
                                            }
                                        },
                                        state = tooltipState,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Routing info",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable { scope.launch { tooltipState.show() } },
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                WizardDetailRow("Asset", "${primaryToken.name} (${primaryToken.symbol})")
                                WizardDetailRow(
                                    "Order Amount",
                                    String.format(Locale.US, "%.5f %s (%s)", tokenQty, primaryToken.symbol, formatUsd(orderUsd)),
                                )
                                WizardDetailRow("Pool Route", activePool.dexName)
                                WizardDetailRow(
                                    "Est. Slippage",
                                    String.format(Locale.US, "%.2f%% (fee %.2f%%)", activePool.estimatedSlippagePct, activePool.feePct),
                                )
                                WizardDetailRow(
                                    "Est. Exit Time",
                                    String.format(Locale.US, "~%.1f min", activePool.estimatedExitMinutes),
                                )

                                // Accordion for Holder Guard safety summary
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showAuditAccordion = !showAuditAccordion }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = if (isFlaggedToken) ext.loss else ext.gain,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = if (isFlaggedToken) "Holder Guard Risk Flagged" else "Safety Check Disclosure",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isFlaggedToken) ext.loss else MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showAuditAccordion) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                    )
                                }

                                AnimatedVisibility(visible = showAuditAccordion) {
                                    Text(
                                        text = if (isFlaggedToken) {
                                            "On-chain security audit flagged this token. Biometric confirmation is enforced before wallet signing."
                                        } else {
                                            "Pool liquidity ${formatCompactUsd(activePool.liquidityUsd)}. Wallet signature required via MWA / Seeker Connect."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { requireBiometricGate = !requireBiometricGate },
                                ) {
                                    Checkbox(
                                        checked = requireBiometricGate || isFlaggedToken,
                                        onCheckedChange = { requireBiometricGate = it },
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Verify with Biometrics / Device Lock",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { ackSlippageChecked = !ackSlippageChecked },
                                ) {
                                    Checkbox(
                                        checked = ackSlippageChecked,
                                        onCheckedChange = { ackSlippageChecked = it },
                                    )
                                    Text(
                                        text = "I accept estimated pool price impact & fees",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val fromId = primaryToken.id
                                val toId = counterToken.id
                                onExecuteConfirmedTrade(
                                    mode,
                                    fromId,
                                    toId,
                                    numericAmount,
                                    requireBiometricGate,
                                    isFlaggedToken,
                                ) {
                                    currentStep = TradeWizardStep.RECEIPT
                                }
                            },
                            enabled = ackSlippageChecked && !state.isLoading && numericAmount > 0.0,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode == TradeWizardMode.SELL) ext.loss else MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                                .heightIn(min = 54.dp)
                                .testTag("wizard_confirm_sign_button"),
                        ) {
                            Text(
                                text = "Approve & Sign (${mode.label})",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }

                TradeWizardStep.RECEIPT -> {
                    item {
                        val receipt = latestReceipt ?: state.tradeReceipts.firstOrNull()
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Receipt Confirmed",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(52.dp),
                                )
                                Text(
                                    text = "Trade Receipt Recorded",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                if (receipt != null) {
                                    WizardDetailRow("Pair", receipt.pairLabel)
                                    WizardDetailRow("Side", receipt.side)
                                    WizardDetailRow(
                                        "Executed",
                                        String.format(Locale.US, "%.5f %s (%s)", receipt.amountToken, receipt.symbol, formatUsd(receipt.totalUsd)),
                                    )
                                    WizardDetailRow("Realized PnL", formatUsd(receipt.realizedPnlUsd))
                                    WizardDetailRow("Tx Signature", "${receipt.txSignature.take(10)}…${receipt.txSignature.takeLast(6)}")

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { CrypinShareHelper.shareTradeReceipt(context, receipt) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(6.dp))
                                            Text("Share")
                                        }
                                        OutlinedButton(
                                            onClick = onExportCsv,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp),
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(6.dp))
                                            Text("CSV")
                                        }
                                    }
                                }
                                Button(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                ) {
                                    Text("Back to App")
                                }
                            }
                        }
                    }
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
private fun WizardDetailRow(label: String, value: String) {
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
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun TradeWizardPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        TradeWizardScreen(state = WalletUiState(), initialMode = TradeWizardMode.BUY, initialTokenId = "solana", initialStep = TradeWizardStep.SELECT_TOKEN, latestReceipt = null, onBack = {}, onExecuteConfirmedTrade = { _, _, _, _, _, _, _ -> }, onExportCsv = {})
    }
}

@Preview(name = "Buy wizard · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun TradeWizardPreviewContentPreview320() {
    TradeWizardPreviewContent()
}

@Preview(name = "Buy wizard · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun TradeWizardPreviewContentPreview411() {
    TradeWizardPreviewContent()
}

@Preview(name = "Buy wizard · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun TradeWizardPreviewContentPreview600() {
    TradeWizardPreviewContent()
}

// endregion
