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
import androidx.compose.runtime.remember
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
import com.kotlin_template.system.CrypinNotificationHelper
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.system.VoiceMarketAssistant
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.FloatingCrypinNavBar
import com.kotlin_template.ui.screens.AlertsTabScreen
import com.kotlin_template.ui.screens.DashboardScreen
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
                viewModel.openTradeWizard(
                    mode = TradeWizardMode.SELL,
                    tokenId = tokenId,
                    startStep = TradeWizardStep.ENTER_AMOUNT,
                )
            }

            CrypinNotificationHelper.ACTION_RWA_TRADE -> {
                val tokenId = intent.getStringExtra(CrypinNotificationHelper.EXTRA_TOKEN_ID) ?: "solana"
                viewModel.openTradeWizard(
                    mode = TradeWizardMode.BUY,
                    tokenId = tokenId,
                    startStep = TradeWizardStep.ENTER_AMOUNT,
                )
            }

            CrypinNotificationHelper.ACTION_SMART_MONEY -> {
                val tokenId = intent.getStringExtra(CrypinNotificationHelper.EXTRA_TOKEN_ID) ?: "solana"
                viewModel.openTokenDetails(tokenId)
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

    // Clipboard auto-detection when app returns to foreground
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val detected = SolanaAddressParser.inspectClipboard(host)
        viewModel.updateClipboardBanner(detected)
    }

    val onboardingNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            CrypinNotificationHelper.ensureChannel(host)
        }
        viewModel.completeOnboarding()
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
                    OnboardingWelcomeScreen(
                        isLoading = state.isLoading,
                        onConnectWallet = { viewModel.connect(host, advanceOnboarding = true) },
                        onContinueGuest = viewModel::advanceToAlertsOnboarding,
                    )
                }

                AppScreen.ONBOARDING_ALERTS -> {
                    BackHandler {
                        viewModel.replayOnboarding()
                    }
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
                    if (state.selectedTab != MainTab.DASHBOARD) {
                        BackHandler { viewModel.selectTab(MainTab.DASHBOARD) }
                    }

                    CrypinBackdrop {
                        when (state.selectedTab) {
                            MainTab.DASHBOARD -> DashboardScreen(
                                state = state,
                                onToggleBalancePrivacy = viewModel::toggleBalancePrivacy,
                                onToggleTheme = { viewModel.toggleTheme(isDark) },
                                onSelectFilter = viewModel::selectMarketFilter,
                                onOpenToken = viewModel::openTokenDetails,
                                onViewAllMarkets = { viewModel.selectTab(MainTab.MARKETS) },
                                onViewAllPortfolio = { viewModel.selectTab(MainTab.PORTFOLIO) },
                                onOpenSwap = {
                                    viewModel.openTradeWizard(
                                        mode = TradeWizardMode.SWAP,
                                        tokenId = "solana",
                                        startStep = TradeWizardStep.SELECT_TOKEN,
                                    )
                                },
                                onOpenWallet = { viewModel.selectTab(MainTab.WALLET) },
                                onConnectWallet = { viewModel.connect(host) },
                                onOpenBuyWizard = {
                                    viewModel.openTradeWizard(
                                        mode = TradeWizardMode.BUY,
                                        tokenId = "solana",
                                        startStep = TradeWizardStep.SELECT_TOKEN,
                                    )
                                },
                                onOpenReceiveQr = { viewModel.setShowReceiveQrModal(true) },
                                onOpenIntelHub = { tab -> viewModel.openIntelligenceHub(tab) },
                                onOpenQrScanner = viewModel::openQrScanner,
                                onVoiceAsk = launchVoiceAsk,
                                onShowWidgetPreview = { viewModel.setShowWidgetApprovalSheet(true) },
                                onInspectClipboard = { addr ->
                                    viewModel.openIntelligenceHub(IntelTab.SAFETY_CHECK)
                                    viewModel.runSafetyCheck(addr, switchToTab = true)
                                },
                                onDismissClipboard = viewModel::dismissClipboardBanner,
                                onRefreshMarkets = viewModel::refreshMarkets,
                                onShowMessage = viewModel::setMessage,
                            )

                            MainTab.MARKETS -> MarketsScreen(
                                state = state,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectFilter = viewModel::selectMarketFilter,
                                onOpenToken = viewModel::openTokenDetails,
                                onLoadMoreMarkets = viewModel::loadNextMarketsPage,
                                onRefreshMarkets = viewModel::refreshMarkets,
                                onConnectWallet = { viewModel.connect(host) },
                                onOpenWallet = { viewModel.selectTab(MainTab.WALLET) },
                                onOpenSafetyCheck = { viewModel.openIntelligenceHub(IntelTab.SAFETY_CHECK) },
                                onOpenQrScanner = viewModel::openQrScanner,
                                onVoiceAsk = launchVoiceAsk,
                                onInspectClipboard = { addr ->
                                    viewModel.openIntelligenceHub(IntelTab.SAFETY_CHECK)
                                    viewModel.runSafetyCheck(addr, switchToTab = true)
                                },
                                onDismissClipboard = viewModel::dismissClipboardBanner,
                                onLoadAlerts = viewModel::loadAlertsForAddress,
                                onCreateAlert = viewModel::createTokenAlert,
                                onDeleteAlert = viewModel::deleteTokenAlert,
                                onArmRwaAlert = viewModel::toggleRwaAlert,
                            )

                            MainTab.ALERTS -> AlertsTabScreen(
                                state = state,
                                onOpenIntelTab = { viewModel.openIntelligenceHub(it) },
                                onOpenToken = viewModel::openTokenDetails,
                                onRefreshAlerts = viewModel::refreshBackendAlerts,
                                onDeleteAlert = viewModel::deleteBackendAlert,
                                onOpenSafetyCheck = {
                                    viewModel.openIntelligenceHub(IntelTab.SAFETY_CHECK)
                                },
                                onOpenQrScanner = viewModel::openQrScanner,
                            )

                            MainTab.PORTFOLIO -> PortfolioTabScreen(
                                state = state,
                                onOpenToken = viewModel::openTokenDetails,
                                onLaunchExitWizard = { tokenId ->
                                    viewModel.openTradeWizard(
                                        mode = TradeWizardMode.SELL,
                                        tokenId = tokenId,
                                        startStep = TradeWizardStep.ENTER_AMOUNT,
                                    )
                                },
                                onShowWidgetPreview = { viewModel.setShowWidgetApprovalSheet(true) },
                                onExportCsv = { viewModel.exportTradeReceiptsCsv(host) },
                            )

                            MainTab.WALLET -> WalletAdapterTabScreen(
                                state = state,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onSelectAdapterMode = viewModel::switchAdapterMode,
                                onConnect = { viewModel.connect(host) },
                                onSignIn = { viewModel.signIn(host) },
                                onSignMessage = {
                                    viewModel.signMessage(host, "Hello from Crypin!")
                                },
                                onDisconnect = viewModel::disconnect,
                                onReplayOnboarding = viewModel::replayOnboarding,
                                onShowWidgetPreview = { viewModel.setShowWidgetApprovalSheet(true) },
                                onOpenIntelHub = { viewModel.openIntelligenceHub(IntelTab.HOLDER_GUARD) },
                                onVoiceAsk = launchVoiceAsk,
                            )
                        }

                        FloatingCrypinNavBar(
                            selectedTab = state.selectedTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                AppScreen.TOKEN_DETAILS -> {
                    TokenDetailsScreen(
                        token = state.selectedToken,
                        selectedTimeframe = state.selectedTimeframe,
                        isLoading = state.isLoading,
                        isDetailLoading = state.isTokenDetailLoading,
                        isChartLoading = state.isChartLoading,
                        detailError = state.tokenDetailError,
                        securityReport = state.activeSecurityReport,
                        onBack = viewModel::closeTokenDetails,
                        onSelectTimeframe = viewModel::selectTokenTimeframe,
                        onRetryLoad = viewModel::retryTokenDetails,
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onOpenTradeWizard = { isBuy, tokenId ->
                            viewModel.openTradeWizard(
                                mode = if (isBuy) TradeWizardMode.BUY else TradeWizardMode.SELL,
                                tokenId = tokenId,
                                startStep = TradeWizardStep.ENTER_AMOUNT,
                            )
                        },
                        onOpenSafetyCheck = { addressOrId ->
                            viewModel.openIntelligenceHub(IntelTab.SAFETY_CHECK)
                            viewModel.runSafetyCheck(addressOrId, switchToTab = true)
                        },
                        onLoadAlerts = viewModel::loadAlertsForAddress,
                        onCreateAlert = viewModel::createTokenAlert,
                        onDeleteAlert = viewModel::deleteTokenAlert,
                        onSaveGuardSettings = viewModel::updateHolderGuardSettings,
                        holderGuardSettings = state.holderGuardSettings,
                        onOpenSwapWizard = { tokenId ->
                            viewModel.openTradeWizard(
                                mode = TradeWizardMode.SWAP,
                                tokenId = tokenId,
                                startStep = TradeWizardStep.ENTER_AMOUNT,
                            )
                        },
                        onShowMessage = viewModel::setMessage,
                    )
                }

                AppScreen.INTELLIGENCE_HUB -> {
                    IntelligenceHubScreen(
                        state = state,
                        onBack = viewModel::closeSubScreen,
                        onSelectIntelTab = viewModel::selectIntelTab,
                        onUpdateGuardSettings = viewModel::updateHolderGuardSettings,
                        onTestHolderAlert = { alert ->
                            val pushed = CrypinNotificationHelper.postHolderGuardAlert(host, alert)
                            viewModel.setMessage(
                                if (pushed) {
                                    "Holder Guard push alert sent — tap it to open one-tap exit"
                                } else {
                                    "Enable push notifications above to test Holder Guard alerts"
                                }
                            )
                        },
                        onOneTapExit = { tokenId ->
                            viewModel.openTradeWizard(
                                mode = TradeWizardMode.SELL,
                                tokenId = tokenId,
                                startStep = TradeWizardStep.ENTER_AMOUNT,
                            )
                        },
                        onRunSafetyCheck = { addr -> viewModel.runSafetyCheck(addr, switchToTab = true) },
                        onOpenQrScanner = viewModel::openQrScanner,
                        onDismissClipboard = viewModel::dismissClipboardBanner,
                        onVoiceAsk = launchVoiceAsk,
                        onToggleRwaAlert = viewModel::toggleRwaAlert,
                        onRefreshRwa = viewModel::refreshRwaAndSignals,
                        onTestDivergenceAlert = { item ->
                            val pushed = CrypinNotificationHelper.postDivergenceAlert(host, item)
                            viewModel.setMessage(
                                if (pushed) {
                                    "RWA divergence push notification sent for ${item.symbol}"
                                } else {
                                    "Enable push notifications above to test RWA alarms"
                                }
                            )
                        },
                        onTradeRwaSpread = { item ->
                            viewModel.openTradeWizard(
                                mode = TradeWizardMode.BUY,
                                tokenId = item.coinGeckoId,
                                startStep = TradeWizardStep.ENTER_AMOUNT,
                            )
                        },
                        onTestSmartMoneyAlert = { signal ->
                            val pushed = CrypinNotificationHelper.postSmartMoneyAlert(host, signal)
                            viewModel.setMessage(
                                if (pushed) {
                                    "Smart Money signal alert sent for ${signal.symbol}"
                                } else {
                                    "Enable push notifications above to test signal alerts"
                                }
                            )
                        },
                        onOpenToken = viewModel::openTokenDetails,
                        onShowWidgetPreview = { viewModel.setShowWidgetApprovalSheet(true) },
                    )
                }

                AppScreen.TRADE_WIZARD -> {
                    TradeWizardScreen(
                        state = state,
                        initialMode = state.wizardMode,
                        initialTokenId = state.wizardTokenId,
                        initialStep = state.wizardStep,
                        latestReceipt = state.latestTradeReceipt,
                        onBack = viewModel::closeSubScreen,
                        onExecuteConfirmedTrade = { mode, fromTokenId, toTokenId, amountOrUsd, requireBio, isFlagged, onSigned ->
                            viewModel.executeWizardTrade(
                                host = host,
                                mode = mode,
                                fromTokenId = fromTokenId,
                                toTokenId = toTokenId,
                                amountOrUsd = amountOrUsd,
                                requireBiometrics = requireBio,
                                isFlagged = isFlagged,
                                onSigned = onSigned,
                            )
                        },
                        onExportCsv = { viewModel.exportTradeReceiptsCsv(host) },
                    )
                }

                AppScreen.QR_SCANNER -> {
                    QrScannerScreen(
                        tokens = state.tokens,
                        onBack = viewModel::closeSubScreen,
                        onInspectScannedToken = viewModel::handleScannedQr,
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

        // Floating feedback pill for wallet operations, swaps, trades, and voice answers
        state.message?.let { msg ->
            if (state.currentScreen in listOf(
                    AppScreen.MAIN,
                    AppScreen.TOKEN_DETAILS,
                    AppScreen.INTELLIGENCE_HUB,
                    AppScreen.TRADE_WIZARD,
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
