package com.kotlin_template

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kotlin_template.model.AppScreen
import com.kotlin_template.model.IntelTab
import com.kotlin_template.model.MainTab
import com.kotlin_template.model.TradeWizardMode
import com.kotlin_template.model.TradeWizardStep
import com.kotlin_template.system.CrypinNfcPayHelper
import com.kotlin_template.system.CrypinNotificationHelper
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.system.VoiceMarketAssistant
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.FloatingCrypinNavBar
import com.kotlin_template.ui.screens.AlertsTabScreen
import com.kotlin_template.ui.screens.DashboardScreen
import com.kotlin_template.ui.screens.FuseActionBottomSheet
import com.kotlin_template.ui.screens.FuseAlertsScreen
import com.kotlin_template.ui.screens.FuseEarnDetailScreen
import com.kotlin_template.ui.screens.FuseEarnScreen
import com.kotlin_template.ui.screens.FuseHistoryScreen
import com.kotlin_template.ui.screens.FuseNfcPayModal
import com.kotlin_template.ui.screens.FuseReceiveScreen
import com.kotlin_template.ui.screens.FuseReviewScreen
import com.kotlin_template.ui.screens.FuseSendAmountScreen
import com.kotlin_template.ui.screens.FuseSettingsScreen
import com.kotlin_template.ui.screens.FuseSpendGuardScreen
import com.kotlin_template.ui.screens.FuseStockListScreen
import com.kotlin_template.ui.screens.FuseSwapConfirmScreen
import com.kotlin_template.ui.screens.FuseSwapScreen
import com.kotlin_template.ui.screens.FuseTokenDetailsScreen
import com.kotlin_template.ui.screens.FuseTokenSelectScreen
import com.kotlin_template.ui.screens.FuseWalletScreen
import com.kotlin_template.ui.screens.FuseWelcomeScreen
import com.kotlin_template.ui.screens.IntelligenceHubScreen
import com.kotlin_template.ui.screens.MarketsScreen
import com.kotlin_template.ui.screens.OnboardingAlertsScreen
import com.kotlin_template.ui.screens.OnboardingWelcomeScreen
import com.kotlin_template.ui.screens.PortfolioTabScreen
import com.kotlin_template.ui.screens.QrScannerScreen
import com.kotlin_template.ui.screens.ReceiveWalletQrDialog
import com.kotlin_template.ui.screens.SplashScreen
import com.kotlin_template.ui.screens.SwapTabScreen
import com.kotlin_template.ui.screens.TokenDetailsScreen
import com.kotlin_template.ui.screens.TradeWizardScreen
import com.kotlin_template.ui.screens.WalletAdapterTabScreen
import com.kotlin_template.ui.screens.WidgetApprovalSheet
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.wallet.FakeWalletDialog
import com.solanamobile.seekerconnect.compose.SeekerConnectDialogs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : FragmentActivity() {

    private val incomingIntentFlow = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            incomingIntentFlow.value = intent
        }

        setContent {
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val fakePrompt by viewModel.fakeWalletPrompt.collectAsStateWithLifecycle()
            val pendingIntent by incomingIntentFlow.collectAsStateWithLifecycle()

            LaunchedEffect(pendingIntent) {
                val activeIntent = pendingIntent ?: return@LaunchedEffect
                handleIncomingIntent(activeIntent, viewModel)
                incomingIntentFlow.value = null
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (state.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            KotlinTemplateTheme(themeMode = state.themeMode) {
                CrypinRoot(
                    state = state,
                    isDark = isDark,
                    viewModel = viewModel,
                    host = this,
                )

                SeekerConnectDialogs(viewModel.dialogs)
                FakeWalletDialog(
                    prompt = fakePrompt,
                    onSelectAccount = viewModel.fakeWalletController::selectAccount,
                    onGenerateAccount = viewModel.fakeWalletController::generateEphemeralAccount,
                    onApprove = viewModel.fakeWalletController::approve,
                    onDecline = viewModel.fakeWalletController::decline,
                    onDismiss = viewModel.fakeWalletController::dismiss,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingIntentFlow.value = intent
    }

    private fun handleIncomingIntent(intent: Intent, viewModel: MainViewModel) {
        CrypinNfcPayHelper.parseIntentNdef(intent)?.let { nfcData ->
            viewModel.handlePaymentPayload(nfcData)
            return
        }

        when (intent.action) {
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    viewModel.handleIncomingTextOrUri(sharedText)
                    return
                }
            }

            Intent.ACTION_VIEW -> {
                val data = intent.dataString
                if (!data.isNullOrBlank()) {
                    viewModel.handleIncomingTextOrUri(data)
                    return
                }
            }
        }

        when (intent.getStringExtra(CrypinNotificationHelper.EXTRA_ACTION_TYPE)) {
            CrypinNotificationHelper.ACTION_EXIT_TOKEN -> {
                val tokenId = intent.getStringExtra(CrypinNotificationHelper.EXTRA_TOKEN_ID) ?: "solana"
                viewModel.openFuseSwap(tokenId)
            }

            CrypinNotificationHelper.ACTION_RWA_TRADE -> {
                val tokenId = intent.getStringExtra(CrypinNotificationHelper.EXTRA_TOKEN_ID) ?: "solana"
                viewModel.openFuseTokenDetailsScreen(tokenId)
            }

            CrypinNotificationHelper.ACTION_SMART_MONEY,
            CrypinNotificationHelper.ACTION_VIEW_TOKEN -> {
                val tokenId = intent.getStringExtra(CrypinNotificationHelper.EXTRA_TOKEN_ID) ?: "solana"
                viewModel.openFuseTokenDetailsScreen(tokenId)
            }

            CrypinNotificationHelper.ACTION_OPEN_ALERTS -> {
                viewModel.openFuseAlerts()
            }
        }
    }
}

@Composable
private fun CrypinRoot(
    state: WalletUiState,
    isDark: Boolean,
    viewModel: MainViewModel,
    host: FragmentActivity,
) {
    // Auto-dismiss transient feedback toast after 3.8 seconds
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3800)
            viewModel.clearMessage()
        }
    }

    var notifPermissionGranted by remember {
        mutableStateOf(CrypinNotificationHelper.hasNotificationPermission(host))
    }

    // Clipboard auto-detection & notification permission sync when app returns to foreground
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val detected = SolanaAddressParser.inspectClipboard(host)
        viewModel.updateClipboardBanner(detected)
        notifPermissionGranted = CrypinNotificationHelper.hasNotificationPermission(host)
    }

    val onboardingNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifPermissionGranted = granted
        if (granted) {
            CrypinNotificationHelper.ensureChannel(host)
        }
        viewModel.completeOnboarding()
    }

    val settingsNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifPermissionGranted = granted
        if (granted) {
            CrypinNotificationHelper.ensureChannel(host)
            viewModel.sendTestAlertNotification(host)
        } else {
            viewModel.setMessage("Enable notification permission in Android Settings to receive alerts")
        }
    }

    val voiceAssistant = remember(host.applicationContext) {
        VoiceMarketAssistant(host.applicationContext)
    }
    DisposableEffect(voiceAssistant) {
        onDispose { voiceAssistant.shutdown() }
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            val summary = voiceAssistant.buildMarketSpeechSummary(
                query = spoken,
                tokens = state.tokens,
                rwaItems = state.rwaItems,
                portfolioUsd = state.portfolioTotalUsd,
            )
            voiceAssistant.speak(summary)
            viewModel.setMessage(summary)
        }
    }

    val launchVoiceAsk: () -> Unit = {
        try {
            speechRecognizerLauncher.launch(voiceAssistant.createSpeechRecognizerIntent())
        } catch (_: ActivityNotFoundException) {
            val solSummary = voiceAssistant.buildMarketSpeechSummary(
                query = "what is sol doing",
                tokens = state.tokens,
                rwaItems = state.rwaItems,
                portfolioUsd = state.portfolioTotalUsd,
            )
            voiceAssistant.speak(solSummary)
            viewModel.setMessage(solSummary)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = state.currentScreen,
            animationSpec = tween(durationMillis = 280),
            label = "screen_transition",
        ) { screen ->
            when (screen) {
                AppScreen.SPLASH -> {
                    SplashScreen(onFinished = viewModel::onSplashFinished)
                }

                AppScreen.ONBOARDING_WELCOME -> {
                    FuseWelcomeScreen(
                        isLoading = state.isLoading,
                        mwaAvailability = state.mwaAvailability,
                        connectedAddress = state.address,
                        statusMessage = state.message,
                        onConnectSolanaWallet = { viewModel.connectSolanaWalletFromOnboarding(host) },
                        onConnectTestWallet = { viewModel.connectTestWalletFromOnboarding(host) },
                        onSkip = viewModel::completeOnboarding,
                    )
                }

                AppScreen.ONBOARDING_ALERTS -> {
                    BackHandler { viewModel.replayOnboarding() }
                    OnboardingAlertsScreen(
                        previewAlerts = state.alertsPreview,
                        onEnableAlerts = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !CrypinNotificationHelper.hasNotificationPermission(host)
                            ) {
                                onboardingNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                CrypinNotificationHelper.ensureChannel(host)
                                viewModel.completeOnboarding()
                            }
                        },
                        onDismiss = viewModel::completeOnboarding,
                    )
                }

                AppScreen.MAIN -> {
                    FuseWalletScreen(
                        state = state,
                        onOpenReceive = viewModel::openFuseReceive,
                        onOpenSend = { viewModel.openFuseSendAmount("solana") },
                        onOpenSwap = { viewModel.openFuseSwap() },
                        onOpenActionSheet = { viewModel.setShowActionSheet(true) },
                        onOpenSettings = viewModel::openFuseSettings,
                        onOpenTokenDetails = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onOpenCryptoList = viewModel::openFuseTokenSelect,
                        onOpenStockList = viewModel::openFuseStockList,
                        onOpenEarn = viewModel::openFuseEarn,
                        onOpenHistory = viewModel::openFuseHistory,
                        onSelectHoldingFilter = viewModel::selectWalletHoldingFilter,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onOpenScanPay = viewModel::openQrScanToPay,
                        onOpenNfcPay = { viewModel.setShowNfcPaySheet(true) },
                    )

                    if (state.showActionSheet) {
                        FuseActionBottomSheet(
                            onDismiss = { viewModel.setShowActionSheet(false) },
                            onSelectReceive = viewModel::openFuseReceive,
                            onSelectSend = { viewModel.openFuseSendAmount("solana") },
                            onSelectSwap = { viewModel.openFuseSwap() },
                        )
                    }
                }

                AppScreen.FUSE_RECEIVE -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseReceiveScreen(
                        address = state.address,
                        onBack = viewModel::navigateBack,
                        onCopied = { msg -> viewModel.setMessage(msg) },
                    )
                }

                AppScreen.FUSE_SEND_AMOUNT -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseSendAmountScreen(
                        token = state.sendToken,
                        recipientAddress = state.sendRecipientAddress,
                        amountInput = state.sendAmountInput,
                        isQuickPayMode = state.sendQuickPayMode,
                        onRecipientAddressChange = viewModel::updateSendRecipientAddress,
                        onAmountChange = viewModel::updateSendAmount,
                        onOpenScanAddress = viewModel::openQrScanToPay,
                        onBack = viewModel::navigateBack,
                        onProceedReview = viewModel::openFuseReview,
                        onDirectSend = { viewModel.executeFuseSend(host) },
                    )
                }

                AppScreen.FUSE_REVIEW -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseReviewScreen(
                        token = state.sendToken,
                        recipientAddress = state.sendRecipientAddress,
                        amountInput = state.sendAmountInput,
                        onRecipientAddressChange = viewModel::updateSendRecipientAddress,
                        onBack = viewModel::navigateBack,
                        onConfirmSend = { viewModel.executeFuseSend(host) },
                    )
                }

                AppScreen.FUSE_SETTINGS -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseSettingsScreen(
                        onBack = viewModel::navigateBack,
                        onOpenWallet = viewModel::navigateBackToWallet,
                        armedAlertsCount = state.backendAlerts.count { it.enabled } + state.rwaItems.count { it.isAlertArmed },
                        watchlistCount = maxOf(state.watchlistEntries.size, state.tokens.count { it.isWatchlisted }),
                        notificationsGranted = notifPermissionGranted,
                        onOpenAlerts = viewModel::openFuseAlerts,
                        onOpenSpendGuard = viewModel::openFuseSpendGuard,
                        onOpenWidgetSheet = { viewModel.setShowWidgetApprovalSheet(true) },
                        onRequestNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !CrypinNotificationHelper.hasNotificationPermission(host)
                            ) {
                                settingsNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                CrypinNotificationHelper.ensureChannel(host)
                                viewModel.sendTestAlertNotification(host)
                            }
                        },
                    )
                }

                AppScreen.FUSE_TOKEN_SELECT -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseTokenSelectScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onSelectToken = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectFilter = viewModel::selectCryptoListFilter,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onRefresh = viewModel::refreshMarkets,
                    )
                }

                AppScreen.FUSE_TOKEN_DETAILS -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseTokenDetailsScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onGoHome = viewModel::navigateBackToWallet,
                        onOpenSwap = { tokenId -> viewModel.openFuseSwap(tokenId) },
                        onOpenSend = { tokenId -> viewModel.openFuseSendAmount(tokenId) },
                        onSelectTimeframe = viewModel::selectTokenTimeframe,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onCreateAlert = { addr, type, threshold, sym, name ->
                            viewModel.createTokenAlert(addr, type, threshold, sym, name) { _, msg ->
                                viewModel.setMessage(msg)
                            }
                        },
                        onDeleteAlert = viewModel::deleteBackendAlert,
                        onUpdateWatchlistNote = { id, note -> viewModel.updateWatchlistNote(id, note) },
                    )
                }

                AppScreen.FUSE_SWAP -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseSwapScreen(
                        state = state,
                        amountInput = state.swapAmountInput,
                        onAmountChange = viewModel::updateSwapAmount,
                        onSwitchTokens = viewModel::switchSwapTokens,
                        onSelectFromToken = viewModel::selectSwapFromToken,
                        onSelectToToken = viewModel::selectSwapToToken,
                        onBack = viewModel::navigateBack,
                        onProceedConfirm = viewModel::openFuseSwapConfirm,
                        onOpenTokenSafety = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onOpenSelectFromToken = {},
                        onOpenSelectToToken = {},
                    )
                }

                AppScreen.FUSE_SWAP_CONFIRM -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseSwapConfirmScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onConfirmSwap = {
                            viewModel.executeFuseSwap(host = host) {
                                viewModel.navigateBackToWallet()
                            }
                        },
                    )
                }

                AppScreen.FUSE_EARN -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseEarnScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onOpenProductDetail = viewModel::openFuseEarnDetail,
                        onUpdateSimAmount = viewModel::setEarnSimulationAmount,
                        onUpdateSimDays = viewModel::setEarnSimulationDays,
                        onConfirmAction = { isDep, amountUsd ->
                            viewModel.executeEarnAction(host = host, isDeposit = isDep, amountUsd = amountUsd)
                        },
                    )
                }

                AppScreen.FUSE_EARN_DETAIL -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseEarnDetailScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onSelectTimeframe = viewModel::selectEarnTimeframe,
                        onUpdateSimAmount = viewModel::setEarnSimulationAmount,
                        onUpdateSimDays = viewModel::setEarnSimulationDays,
                        onConfirmAction = { isDep, amountUsd ->
                            viewModel.executeEarnAction(host = host, isDeposit = isDep, amountUsd = amountUsd)
                        },
                    )
                }

                AppScreen.FUSE_STOCK_LIST -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseStockListScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onSelectStock = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onSelectFilter = viewModel::selectStockListFilter,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                    )
                }

                AppScreen.FUSE_ALERTS -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseAlertsScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onCheckNow = { viewModel.runAlertEvaluationNow(host) },
                        onSendTestNotification = { viewModel.sendTestAlertNotification(host) },
                        onCreateAlert = { addr, type, threshold, sym, name ->
                            viewModel.createTokenAlert(addr, type, threshold, sym, name) { _, msg ->
                                viewModel.setMessage(msg)
                            }
                        },
                        onDeleteAlert = viewModel::deleteBackendAlert,
                        onToggleRwaAlert = viewModel::toggleRwaAlert,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onUpdateWatchlistNote = { id, note -> viewModel.updateWatchlistNote(id, note) },
                        onOpenTokenDetails = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onOpenWidgetSheet = { viewModel.setShowWidgetApprovalSheet(true) },
                    )
                }

                AppScreen.FUSE_SPEND_GUARD -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseSpendGuardScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onUpdateSettings = viewModel::updateHolderGuardSettings,
                        onOpenTokenDetails = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onOpenAlerts = viewModel::openFuseAlerts,
                    )
                }

                AppScreen.FUSE_HISTORY -> {
                    BackHandler { viewModel.navigateBack() }
                    FuseHistoryScreen(
                        state = state,
                        onBack = viewModel::navigateBack,
                        onOpenHome = viewModel::navigateBackToWallet,
                        onOpenSettings = viewModel::openFuseSettings,
                        onOpenActionSheet = { viewModel.setShowActionSheet(true) },
                    )

                    if (state.showActionSheet) {
                        FuseActionBottomSheet(
                            onDismiss = { viewModel.setShowActionSheet(false) },
                            onSelectReceive = viewModel::openFuseReceive,
                            onSelectSend = { viewModel.openFuseSendAmount("solana") },
                            onSelectSwap = { viewModel.openFuseSwap() },
                        )
                    }
                }

                AppScreen.TOKEN_DETAILS,
                AppScreen.INTELLIGENCE_HUB,
                AppScreen.TRADE_WIZARD -> {
                    BackHandler { viewModel.navigateBackToWallet() }
                    FuseWalletScreen(
                        state = state,
                        onOpenReceive = viewModel::openFuseReceive,
                        onOpenSend = { viewModel.openFuseSendAmount("solana") },
                        onOpenSwap = { viewModel.openFuseSwap() },
                        onOpenActionSheet = { viewModel.setShowActionSheet(true) },
                        onOpenSettings = viewModel::openFuseSettings,
                        onOpenTokenDetails = { tokenId -> viewModel.openFuseTokenDetailsScreen(tokenId) },
                        onOpenCryptoList = viewModel::openFuseTokenSelect,
                        onOpenStockList = viewModel::openFuseStockList,
                        onOpenEarn = viewModel::openFuseEarn,
                        onOpenHistory = viewModel::openFuseHistory,
                        onSelectHoldingFilter = viewModel::selectWalletHoldingFilter,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onOpenScanPay = viewModel::openQrScanToPay,
                        onOpenNfcPay = { viewModel.setShowNfcPaySheet(true) },
                    )
                }

                AppScreen.QR_SCANNER -> {
                    QrScannerScreen(
                        tokens = state.tokens,
                        isPayMode = state.qrScannerForPayment,
                        onBack = viewModel::closeSubScreen,
                        onInspectScannedToken = viewModel::handleScannedQr,
                        onPayWithQr = viewModel::handlePaymentPayload,
                    )
                }
            }
        }

        if (state.showReceiveQrModal) {
            ReceiveWalletQrDialog(
                address = state.address,
                accountLabel = state.accountLabel,
                onDismiss = { viewModel.setShowReceiveQrModal(false) },
                onCopied = { msg -> viewModel.setMessage(msg) },
            )
        }

        if (state.showWidgetApprovalSheet) {
            WidgetApprovalSheet(
                snapshot = viewModel.buildWidgetSnapshot(),
                onDismiss = { viewModel.setShowWidgetApprovalSheet(false) },
                onRefreshAndPin = { viewModel.syncAndPinWidget(host) },
            )
        }

        if (state.showNfcPaySheet) {
            FuseNfcPayModal(
                host = host,
                nfcError = state.nfcLastError,
                onDismiss = { viewModel.setShowNfcPaySheet(false) },
                onTagParsed = viewModel::handlePaymentPayload,
                onTagError = { err -> viewModel.setNfcError(err) },
                onSwitchToQrScan = viewModel::openQrScanToPay,
            )
        }

        // Floating feedback pill for wallet operations, swaps, trades, and voice answers
        state.message?.let { msg ->
            if (state.currentScreen in listOf(
                    AppScreen.MAIN,
                    AppScreen.TOKEN_DETAILS,
                    AppScreen.INTELLIGENCE_HUB,
                    AppScreen.TRADE_WIZARD,
                    AppScreen.FUSE_TOKEN_SELECT,
                    AppScreen.FUSE_TOKEN_DETAILS,
                    AppScreen.FUSE_SWAP,
                    AppScreen.FUSE_SWAP_CONFIRM,
                    AppScreen.FUSE_RECEIVE,
                    AppScreen.FUSE_SEND_AMOUNT,
                    AppScreen.FUSE_REVIEW,
                    AppScreen.FUSE_EARN,
                    AppScreen.FUSE_EARN_DETAIL,
                    AppScreen.FUSE_STOCK_LIST,
                    AppScreen.FUSE_ALERTS,
                    AppScreen.FUSE_SPEND_GUARD,
                    AppScreen.FUSE_HISTORY,
                    AppScreen.FUSE_SETTINGS,
                )
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 64.dp, start = 24.dp, end = 24.dp)
                        .clickable { viewModel.clearMessage() },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "✕",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                }
            }
        }
    }
}
