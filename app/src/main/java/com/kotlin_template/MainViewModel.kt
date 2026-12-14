package com.kotlin_template

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.funkatronics.encoders.Base58
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.model.ActivityAlertItem
import com.kotlin_template.model.AppScreen
import com.kotlin_template.model.ClipboardBannerState
import com.kotlin_template.model.HolderGuardAlert
import com.kotlin_template.model.HolderGuardSettings
import com.kotlin_template.model.IntelTab
import com.kotlin_template.model.MainTab
import com.kotlin_template.model.MarketFilter
import com.kotlin_template.model.MarketRepository
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.SmartMoneySignal
import com.kotlin_template.model.SolanaPayUriData
import com.kotlin_template.model.Timeframe
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.model.TradeReceipt
import com.kotlin_template.model.TradeWizardMode
import com.kotlin_template.model.TradeWizardStep
import com.kotlin_template.system.BiometricAuthHelper
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.wallet.FakeSeekerLink
import com.kotlin_template.wallet.FakeWalletController
import com.kotlin_template.wallet.FakeWalletPrompt
import com.kotlin_template.wallet.WalletAdapterMode
import com.kotlin_template.widget.CrypinGlanceWidget
import com.kotlin_template.widget.CrypinWidgetSnapshot
import com.kotlin_template.widget.CrypinWidgetStore
import com.solanamobile.seekerconnect.DappIdentity
import com.solanamobile.seekerconnect.MemoryAuthorizationCache
import com.solanamobile.seekerconnect.SeekerConnect
import com.solanamobile.seekerconnect.SeekerConnectConfig
import com.solanamobile.seekerconnect.SeekerConnectException
import com.solanamobile.seekerconnect.SeekerConnectPresenter
import com.solanamobile.seekerconnect.SeekerSignInPayload
import com.solanamobile.seekerconnect.WalletAvailability
import com.solanamobile.seekerconnect.android.MwaSeekerLink
import com.solanamobile.seekerconnect.android.SharedPreferencesAuthorizationCache
import com.solanamobile.seekerconnect.compose.SeekerConnectDialogState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.max

data class WalletUiState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val returnScreenAfterSubflow: AppScreen = AppScreen.MAIN,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedTokenId: String = "bitcoin",
    val selectedTimeframe: Timeframe = Timeframe.D1,
    val tokens: List<TokenMarketInfo> = MarketRepository.initialTokens(),
    val searchResults: List<TokenMarketInfo> = emptyList(),
    val isSearchingMarkets: Boolean = false,
    val isRefreshingMarkets: Boolean = false,
    val isLoadingMoreMarkets: Boolean = false,
    val hasMoreMarkets: Boolean = true,
    val marketsPage: Int = 0,
    val marketsError: String? = null,
    val isTokenDetailLoading: Boolean = false,
    val isChartLoading: Boolean = false,
    val tokenDetailError: String? = null,
    val isSwapQuoteLoading: Boolean = false,
    val lastSwapQuoteTimeLabel: String? = null,
    val selectedMarketFilter: MarketFilter = MarketFilter.WATCHLISTS,
    val marketSearchQuery: String = "",
    val hideBalance: Boolean = false,
    val alertsPreview: List<ActivityAlertItem> = MarketRepository.onboardingPreviewAlerts(),
    val selectedIntelTab: IntelTab = IntelTab.HOLDER_GUARD,
    val holderGuardSettings: HolderGuardSettings = HolderGuardSettings(),
    val holderGuardAlerts: List<HolderGuardAlert> = MarketRepository.initialHolderGuardAlerts(),
    val rwaItems: List<RwaDivergenceItem> = MarketRepository.initialRwaItems(),
    val smartMoneySignals: List<SmartMoneySignal> = MarketRepository.initialSmartMoneySignals(),
    val backendAlerts: List<TailBriefAlertRule> = emptyList(),
    val tradeReceipts: List<TradeReceipt> = MarketRepository.initialTradeReceipts(),
    val latestTradeReceipt: TradeReceipt? = null,
    val activeSecurityReport: TokenSecurityReport? = null,
    val isSafetyLoading: Boolean = false,
    val safetyCheckQuery: String = MarketRepository.knownSolanaMints()["solana"] ?: "",
    val clipboardBanner: ClipboardBannerState? = null,
    val wizardMode: TradeWizardMode = TradeWizardMode.BUY,
    val wizardTokenId: String = "solana",
    val wizardStep: TradeWizardStep = TradeWizardStep.SELECT_TOKEN,
    val showReceiveQrModal: Boolean = false,
    val showWidgetApprovalSheet: Boolean = false,
    val address: String? = null,
    val accountLabel: String? = null,
    val adapterMode: WalletAdapterMode = WalletAdapterMode.FAKE,
    val mwaAvailability: WalletAvailability = WalletAvailability.NONE,
    val isLoading: Boolean = false,
    val message: String? = null,
) {
    val portfolioTotalUsd: Double
        get() = tokens.sumOf { it.holdingsValueUsd }

    val selectedToken: TokenMarketInfo
        get() = tokens.firstOrNull { it.id == selectedTokenId }
            ?: searchResults.firstOrNull { it.id == selectedTokenId }
            ?: tokens.first()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val backend = TailBriefApiService(application)

    private val holdingsById = MarketRepository.defaultHoldingsById().toMutableMap()
    private val watchlistIds = MarketRepository.defaultWatchlistIds().toMutableSet()
    private val backendWatchlistIds = mutableMapOf<String, String>()

    private var searchJob: Job? = null
    private var tokenDetailJob: Job? = null
    private var chartJob: Job? = null
    private var swapQuoteJob: Job? = null
    private var safetyJob: Job? = null

    val dialogs = SeekerConnectDialogState()
    val fakeWalletController = FakeWalletController()
    val fakeWalletPrompt: StateFlow<FakeWalletPrompt?> = fakeWalletController.prompt

    // Replace with your app's own domain and host a Digital Asset Links file there so
    // wallets can verify your app identity: https://docs.solanamobile.com/android-native/using_mobile_wallet_adapter
    private val config = SeekerConnectConfig(
        identity = DappIdentity("Crypin", "https://yourdapp.com", "favicon.ico"),
        chain = "solana:devnet",
    )

    private val mwaLink = MwaSeekerLink(application)
    private val mwaAvailability = mwaLink.walletAvailability(config)

    private val fakePresenter = object : SeekerConnectPresenter {
        override fun interactionStarted(cancel: () -> Unit): () -> Unit {
            fakeWalletController.registerCancelHandler(cancel)
            return { fakeWalletController.clearCancelHandler() }
        }

        override fun interactionFailed(error: SeekerConnectException) {
            dialogs.interactionFailed(error)
        }
    }

    private val fakeSeekerConnect = SeekerConnect<ComponentActivity>(
        config = config,
        link = FakeSeekerLink(fakeWalletController),
        authorizationCache = MemoryAuthorizationCache(),
        presenter = fakePresenter,
    )

    private val mwaSeekerConnect = SeekerConnect(
        config = config,
        link = mwaLink,
        authorizationCache = SharedPreferencesAuthorizationCache(application),
        presenter = dialogs,
    )

    private val initialMode = if (mwaAvailability == WalletAvailability.NONE) {
        WalletAdapterMode.FAKE
    } else {
        WalletAdapterMode.MWA
    }

    private val initialThemeMode = runCatching {
        ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
    }.getOrDefault(ThemeMode.SYSTEM)

    private val selectedMode = MutableStateFlow(initialMode)

    private val _uiState = MutableStateFlow(
        WalletUiState(
            themeMode = initialThemeMode,
            adapterMode = initialMode,
            mwaAvailability = mwaAvailability,
        )
    )
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        combine(
            selectedMode,
            fakeSeekerConnect.authorization,
            mwaSeekerConnect.authorization,
        ) { mode, fakeAuth, mwaAuth ->
            mode to if (mode == WalletAdapterMode.FAKE) fakeAuth else mwaAuth
        }
            .onEach { (mode, authorization) ->
                val primaryAccount = authorization?.accounts?.firstOrNull()
                _uiState.update {
                    it.copy(
                        adapterMode = mode,
                        mwaAvailability = mwaAvailability,
                        address = primaryAccount?.address,
                        accountLabel = primaryAccount?.label,
                    )
                }
            }
            .launchIn(viewModelScope)

        viewModelScope.launch { mwaSeekerConnect.restore() }
        refreshMarkets()
        runSafetyCheck(MarketRepository.knownSolanaMints()["solana"] ?: "solana")
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun onSplashFinished() {
        if (_uiState.value.currentScreen != AppScreen.SPLASH) return
        val completed = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        _uiState.update {
            it.copy(currentScreen = if (completed) AppScreen.MAIN else AppScreen.ONBOARDING_WELCOME)
        }
    }

    fun advanceToAlertsOnboarding() {
        _uiState.update { it.copy(currentScreen = AppScreen.ONBOARDING_ALERTS) }
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MAIN,
                selectedTab = MainTab.DASHBOARD,
            )
        }
    }

    fun replayOnboarding() {
        _uiState.update { it.copy(currentScreen = AppScreen.ONBOARDING_WELCOME) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentScreen = AppScreen.MAIN, selectedTab = tab) }
        if (tab == MainTab.ALERTS) {
            refreshBackendAlerts()
        }
    }

    fun refreshBackendAlerts() {
        viewModelScope.launch {
            val alerts = runCatching { backend.fetchBackendAlerts() }.getOrDefault(emptyList())
            _uiState.update { it.copy(backendAlerts = alerts) }
        }
    }

    fun deleteBackendAlert(alertId: String) {
        viewModelScope.launch {
            val ok = runCatching { backend.deleteBackendAlert(alertId) }.getOrDefault(false)
            if (ok) {
                _uiState.update { state ->
                    state.copy(backendAlerts = state.backendAlerts.filter { it.id != alertId })
                }
                setMessage("Alert deleted")
            } else {
                setMessage("Couldn't delete alert — try again")
            }
        }
    }

    fun refreshMarkets() {
        if (_uiState.value.isRefreshingMarkets) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingMarkets = true, marketsError = null) }
            try {
                loadMarketsPageInternal(page = 1, replaceExisting = true)
                refreshRwaAndSignalsInternal()
                syncWidgetSnapshot()
            } finally {
                _uiState.update { it.copy(isRefreshingMarkets = false) }
            }
        }
    }

    fun loadNextMarketsPage() {
        val state = _uiState.value
        if (state.isLoadingMoreMarkets || !state.hasMoreMarkets) return
        val nextPage = (state.marketsPage + 1).coerceAtLeast(1)
        viewModelScope.launch {
            loadMarketsPageInternal(page = nextPage, replaceExisting = false)
        }
    }

    private suspend fun loadMarketsPageInternal(page: Int, replaceExisting: Boolean) {
        _uiState.update { it.copy(isLoadingMoreMarkets = true, marketsError = null) }
        try {
            val fetched = backend.fetchMarketsPage(page = page, perPage = MARKETS_PAGE_SIZE)
            _uiState.update { state ->
                val existingById = state.tokens.associateBy { it.id }
                val decoratedFetched = fetched.map { incoming ->
                    mergeWithExisting(incoming, existingById[incoming.id])
                }
                val combined = if (replaceExisting) {
                    val fetchedIds = decoratedFetched.map { it.id }.toSet()
                    val retainedExtras = state.tokens.filter {
                        it.id !in fetchedIds && (it.holdingsAmount > 0.0 || it.isWatchlisted)
                    }
                    (decoratedFetched + retainedExtras).distinctBy { it.id }
                } else {
                    (state.tokens + decoratedFetched).distinctBy { it.id }
                }
                state.copy(
                    tokens = combined,
                    marketsPage = page,
                    hasMoreMarkets = fetched.size >= MARKETS_PAGE_SIZE,
                    isLoadingMoreMarkets = false,
                    marketsError = null,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoadingMoreMarkets = false,
                    marketsError = e.message ?: "Network error",
                )
            }
        }
    }

    fun openTokenDetails(tokenId: String) {
        val searchMatch = _uiState.value.searchResults.firstOrNull { it.id == tokenId }
        _uiState.update { state ->
            val updatedTokens = if (searchMatch != null && state.tokens.none { it.id == tokenId }) {
                state.tokens + mergeWithExisting(searchMatch, null)
            } else {
                state.tokens
            }
            state.copy(
                tokens = updatedTokens,
                currentScreen = AppScreen.TOKEN_DETAILS,
                selectedTokenId = tokenId,
                selectedTimeframe = Timeframe.D1,
                tokenDetailError = null,
            )
        }
        fetchBackendTokenDetailsAndChart(tokenId, Timeframe.D1)
        runSafetyCheck(tokenId, switchToTab = false)
    }

    fun retryTokenDetails() {
        val state = _uiState.value
        fetchBackendTokenDetailsAndChart(state.selectedTokenId, state.selectedTimeframe)
        runSafetyCheck(state.selectedTokenId, switchToTab = false)
    }

    fun selectTokenTimeframe(timeframe: Timeframe) {
        val tokenId = _uiState.value.selectedTokenId
        _uiState.update { it.copy(selectedTimeframe = timeframe, tokenDetailError = null) }
        fetchChartForTimeframe(tokenId, timeframe)
    }

    private fun fetchBackendTokenDetailsAndChart(tokenId: String, timeframe: Timeframe) {
        tokenDetailJob?.cancel()
        tokenDetailJob = viewModelScope.launch {
            _uiState.update { it.copy(isTokenDetailLoading = true, tokenDetailError = null) }
            try {
                val existing = _uiState.value.tokens.firstOrNull { it.id == tokenId }
                val updated = backend.fetchTokenDetails(tokenId, existing)
                upsertToken(mergeWithExisting(updated, existing))
                _uiState.update { it.copy(isTokenDetailLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isTokenDetailLoading = false,
                        tokenDetailError = e.message ?: "Unable to sync token details",
                    )
                }
            }
        }
        fetchChartForTimeframe(tokenId, timeframe)
    }

    private fun fetchChartForTimeframe(tokenId: String, timeframe: Timeframe) {
        chartJob?.cancel()
        chartJob = viewModelScope.launch {
            _uiState.update { it.copy(isChartLoading = true) }
            try {
                val existing = _uiState.value.tokens.firstOrNull { it.id == tokenId }
                val updated = backend.fetchTokenDetails(tokenId, existing)
                val seriesMap = updated.chartData.ifEmpty {
                    MarketRepository.generateFallbackSeriesMap(
                        basePrice = max(0.0001, updated.priceUsd),
                        volatility = if (updated.symbol == "USDC" || updated.symbol == "USDT") 0.002 else 0.055,
                        seedOffset = abs(updated.id.hashCode() % 17).toDouble() + 1.0,
                    )
                }
                val pts = seriesMap[timeframe].orEmpty()
                _uiState.update { state ->
                    state.copy(
                        tokens = state.tokens.map { token ->
                            if (token.id == tokenId) {
                                mergeWithExisting(updated, token).copy(
                                    chartData = token.chartData + (timeframe to pts),
                                    ohlcData = token.ohlcData + (timeframe to pts),
                                )
                            } else {
                                token
                            }
                        },
                        isChartLoading = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isChartLoading = false,
                        tokenDetailError = it.tokenDetailError ?: (e.message ?: "Unable to load chart"),
                    )
                }
            }
        }
    }

    fun refreshSwapQuote(fromTokenId: String, toTokenId: String) {
        swapQuoteJob?.cancel()
        swapQuoteJob = viewModelScope.launch {
            _uiState.update { it.copy(isSwapQuoteLoading = true) }
            try {
                val currentTokens = _uiState.value.tokens
                val pairTokens = listOfNotNull(
                    currentTokens.firstOrNull { it.id == fromTokenId },
                    currentTokens.firstOrNull { it.id == toTokenId },
                )
                val quotes = backend.fetchLivePrices(pairTokens)
                val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                _uiState.update { state ->
                    state.copy(
                        tokens = state.tokens.map { token ->
                            val q = quotes[token.id]
                            if (q != null) {
                                token.copy(priceUsd = q.first, change24hPct = q.second)
                            } else {
                                token
                            }
                        },
                        isSwapQuoteLoading = false,
                        lastSwapQuoteTimeLabel = timestamp,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isSwapQuoteLoading = false) }
            }
        }
    }

    fun closeTokenDetails() {
        _uiState.update { it.copy(currentScreen = AppScreen.MAIN) }
    }

    fun openIntelligenceHub(tab: IntelTab = IntelTab.HOLDER_GUARD) {
        _uiState.update { state ->
            val fallbackReturn = if (state.currentScreen == AppScreen.TOKEN_DETAILS) {
                AppScreen.TOKEN_DETAILS
            } else {
                AppScreen.MAIN
            }
            state.copy(
                returnScreenAfterSubflow = fallbackReturn,
                currentScreen = AppScreen.INTELLIGENCE_HUB,
                selectedIntelTab = tab,
            )
        }
        if (tab == IntelTab.RWA_DIVERGENCE || tab == IntelTab.SMART_MONEY) {
            refreshRwaAndSignals()
        }
    }

    fun selectIntelTab(tab: IntelTab) {
        _uiState.update { it.copy(selectedIntelTab = tab) }
        if (tab == IntelTab.RWA_DIVERGENCE || tab == IntelTab.SMART_MONEY) {
            refreshRwaAndSignals()
        }
    }

    fun openTradeWizard(
        mode: TradeWizardMode,
        tokenId: String = _uiState.value.selectedTokenId,
        startStep: TradeWizardStep = TradeWizardStep.SELECT_TOKEN,
    ) {
        _uiState.update { state ->
            val fallbackReturn = if (state.currentScreen in listOf(AppScreen.MAIN, AppScreen.TOKEN_DETAILS, AppScreen.INTELLIGENCE_HUB)) {
                state.currentScreen
            } else {
                AppScreen.MAIN
            }
            val resolvedTokenId = if (state.tokens.any { it.id == tokenId }) tokenId else state.tokens.first().id
            state.copy(
                returnScreenAfterSubflow = fallbackReturn,
                currentScreen = AppScreen.TRADE_WIZARD,
                wizardMode = mode,
                wizardTokenId = resolvedTokenId,
                wizardStep = startStep,
                latestTradeReceipt = null,
            )
        }
        runSafetyCheck(tokenId, switchToTab = false)
    }

    fun openQrScanner() {
        _uiState.update { state ->
            val fallbackReturn = if (state.currentScreen in listOf(AppScreen.MAIN, AppScreen.INTELLIGENCE_HUB)) {
                state.currentScreen
            } else {
                AppScreen.MAIN
            }
            state.copy(
                returnScreenAfterSubflow = fallbackReturn,
                currentScreen = AppScreen.QR_SCANNER,
            )
        }
    }

    fun closeSubScreen() {
        _uiState.update { state ->
            val target = when (state.returnScreenAfterSubflow) {
                AppScreen.TOKEN_DETAILS, AppScreen.INTELLIGENCE_HUB, AppScreen.MAIN -> state.returnScreenAfterSubflow
                else -> AppScreen.MAIN
            }
            state.copy(currentScreen = target)
        }
    }

    fun setShowReceiveQrModal(show: Boolean) {
        _uiState.update { it.copy(showReceiveQrModal = show) }
    }

    fun setShowWidgetApprovalSheet(show: Boolean) {
        _uiState.update { it.copy(showWidgetApprovalSheet = show) }
    }

    fun updateClipboardBanner(banner: ClipboardBannerState?) {
        _uiState.update { state ->
            val current = state.clipboardBanner
            if (banner != null && current != null && current.addressOrMint == banner.addressOrMint && current.dismissed) {
                state
            } else {
                state.copy(clipboardBanner = banner)
            }
        }
    }

    fun dismissClipboardBanner() {
        _uiState.update { state ->
            state.copy(clipboardBanner = state.clipboardBanner?.copy(dismissed = true))
        }
    }

    fun handleScannedQr(data: SolanaPayUriData) {
        if (data.isInvalidEthereumAddress) {
            setMessage("Wrong network: 0x EVM address cannot be used on Solana")
            return
        }
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.INTELLIGENCE_HUB,
                selectedIntelTab = IntelTab.SAFETY_CHECK,
                safetyCheckQuery = data.addressOrMint,
            )
        }
        runSafetyCheck(data.addressOrMint, switchToTab = true)
    }

    fun handleIncomingTextOrUri(raw: String) {
        val parsed = SolanaAddressParser.parseInput(raw)
        if (parsed == null) {
            setMessage("Shared text did not contain a valid Solana token or wallet address")
            return
        }
        if (parsed.isInvalidEthereumAddress) {
            updateClipboardBanner(
                ClipboardBannerState(
                    rawText = raw,
                    addressOrMint = parsed.addressOrMint,
                    isWrongNetworkAddress = true,
                    dismissed = false,
                )
            )
            setMessage("Shared 0x EVM address detected — Solana addresses are Base58.")
            return
        }
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.INTELLIGENCE_HUB,
                selectedIntelTab = IntelTab.SAFETY_CHECK,
                safetyCheckQuery = parsed.addressOrMint,
            )
        }
        runSafetyCheck(parsed.addressOrMint, switchToTab = true)
    }

    fun runSafetyCheck(addressOrId: String, switchToTab: Boolean = true) {
        val query = addressOrId.trim()
        if (query.isEmpty()) return
        safetyJob?.cancel()
        safetyJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSafetyLoading = true,
                    safetyCheckQuery = query,
                    selectedIntelTab = if (switchToTab) IntelTab.SAFETY_CHECK else it.selectedIntelTab,
                )
            }
            try {
                val report = backend.fetchOnchainTokenSecurity(query, _uiState.value.tokens)
                _uiState.update {
                    it.copy(
                        activeSecurityReport = report,
                        isSafetyLoading = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSafetyLoading = false,
                        message = "Safety check error: ${e.message ?: "Try again"}",
                    )
                }
            }
        }
    }

    fun updateHolderGuardSettings(settings: HolderGuardSettings) {
        _uiState.update { it.copy(holderGuardSettings = settings) }
        val solMint = MarketRepository.knownSolanaMints()["solana"] ?: return
        viewModelScope.launch {
            if (settings.watchMintFreezeAuthority) {
                runCatching { backend.createBackendAlert(solMint, "mint_authority_change", symbol = "SOL", name = "Solana") }
            }
            if (settings.watchTop10Jump) {
                runCatching { backend.createBackendAlert(solMint, "holder_share_above", threshold = 25.0, symbol = "SOL", name = "Solana") }
            }
            runCatching {
                backend.createBackendAlert(
                    solMint,
                    "liquidity_drop_pct",
                    threshold = settings.liquidityDropThresholdPct.toDouble(),
                    symbol = "SOL",
                    name = "Solana",
                )
            }
        }
    }

    fun toggleRwaAlert(id: String) {
        _uiState.update { state ->
            state.copy(
                rwaItems = state.rwaItems.map { item ->
                    if (item.id == id) item.copy(isAlertArmed = !item.isAlertArmed) else item
                }
            )
        }
    }

    fun refreshRwaAndSignals() {
        viewModelScope.launch {
            refreshRwaAndSignalsInternal()
        }
    }

    private suspend fun refreshRwaAndSignalsInternal() {
        val currentRwa = _uiState.value.rwaItems
        val currentTokens = _uiState.value.tokens
        val updatedRwa = runCatching { backend.fetchLiveRwaItems(currentRwa) }.getOrDefault(currentRwa)
        val updatedSignals = runCatching { backend.fetchSmartMoneySignals(currentTokens) }.getOrDefault(_uiState.value.smartMoneySignals)
        _uiState.update {
            it.copy(
                rwaItems = updatedRwa,
                smartMoneySignals = updatedSignals,
            )
        }
    }

    fun loadAlertsForAddress(
        address: String,
        symbol: String? = null,
        onResult: (List<TailBriefAlertRule>?, String?) -> Unit,
    ) {
        viewModelScope.launch {
            val result = runCatching {
                backend.fetchBackendAlerts().filter { rule ->
                    rule.address.equals(address, ignoreCase = true) ||
                        (!symbol.isNullOrBlank() &&
                            rule.symbol.equals(symbol, ignoreCase = true))
                }
            }
            result.onSuccess { onResult(it, null) }
                .onFailure { onResult(null, it.message ?: "Couldn't load alerts") }
        }
    }

    fun createTokenAlert(
        address: String,
        type: String,
        threshold: Double?,
        symbol: String,
        name: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        viewModelScope.launch {
            val created = runCatching {
                backend.createBackendAlert(address, type, threshold, symbol, name)
            }.getOrNull()
            if (created != null) {
                refreshBackendAlerts()
                onResult(true, "Alert created for $symbol")
            } else {
                onResult(false, "Couldn't create alert — try again")
            }
        }
    }

    fun deleteTokenAlert(
        alertId: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        viewModelScope.launch {
            val ok = runCatching { backend.deleteBackendAlert(alertId) }.getOrDefault(false)
            if (ok) {
                _uiState.update { state ->
                    state.copy(backendAlerts = state.backendAlerts.filter { it.id != alertId })
                }
                onResult(true, "Alert deleted")
            } else {
                onResult(false, "Couldn't delete alert — try again")
            }
        }
    }

    fun buildWidgetSnapshot(): CrypinWidgetSnapshot {
        val state = _uiState.value
        val sol = state.tokens.firstOrNull { it.id == "solana" } ?: state.tokens.first()
        val largest = state.tokens.maxByOrNull { it.holdingsValueUsd } ?: sol
        val largestPools = backend.buildDerivedPools(
            symbol = largest.symbol,
            totalLiquidityUsd = max(140_000.0, largest.volume24hUsd * 0.08),
            volume24hUsd = max(250_000.0, largest.volume24hUsd),
            sellUsd = max(100.0, largest.holdingsValueUsd),
        )
        val bestPool = largestPools.firstOrNull { it.isRecommended } ?: largestPools.first()
        val topRwa = state.rwaItems.maxByOrNull { abs(it.spreadPct) }
        val rwaLabel = topRwa?.let {
            String.format(
                Locale.US,
                "%s %+.2f%% %s",
                it.symbol,
                it.spreadPct,
                if (it.isDiscount) "disc." else "prem.",
            )
        } ?: "AAPLx -1.55% disc."
        val updatedTime = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        return CrypinWidgetSnapshot(
            portfolioTotalUsd = state.portfolioTotalUsd,
            pnlLabel = "+$214.67 (+1.74%)",
            watchedSymbol = sol.symbol,
            watchedPriceUsd = sol.priceUsd,
            watchedChangePct = sol.change24hPct,
            largestPositionSymbol = largest.symbol,
            largestExitCostPct = bestPool.estimatedSlippagePct,
            rwaSpreadLabel = rwaLabel,
            updatedAtLabel = updatedTime,
        )
    }

    fun syncWidgetSnapshot() {
        val app = getApplication<Application>()
        val snapshot = buildWidgetSnapshot()
        CrypinWidgetStore.saveSnapshot(app, snapshot)
        viewModelScope.launch {
            val enriched = runCatching { backend.fetchWidgetSnapshot(snapshot) }.getOrDefault(snapshot)
            CrypinWidgetStore.saveSnapshot(app, enriched)
            runCatching { CrypinGlanceWidget().updateAll(app) }
        }
    }

    fun syncAndPinWidget(context: Context) {
        val snapshot = buildWidgetSnapshot()
        CrypinWidgetStore.saveSnapshot(context, snapshot)
        viewModelScope.launch {
            val enriched = runCatching { backend.fetchWidgetSnapshot(snapshot) }.getOrDefault(snapshot)
            CrypinWidgetStore.saveSnapshot(context, enriched)
            runCatching { CrypinGlanceWidget().updateAll(context) }
        }
        val launched = CrypinWidgetStore.requestPinHomeWidget(context)
        setMessage(
            if (launched) {
                "Home-screen widget pin prompt opened"
            } else {
                "Widget snapshot synced — add Crypin from your launcher widgets tray"
            }
        )
    }

    fun toggleBalancePrivacy() {
        _uiState.update { it.copy(hideBalance = !it.hideBalance) }
    }

    fun selectMarketFilter(filter: MarketFilter) {
        _uiState.update { it.copy(selectedMarketFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(marketSearchQuery = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearchingMarkets = false) }
            return
        }
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearchingMarkets = true) }
            delay(350)
            try {
                val results = backend.searchTokens(trimmed, _uiState.value.tokens).map { incoming ->
                    val existing = _uiState.value.tokens.firstOrNull { it.id == incoming.id }
                    mergeWithExisting(incoming, existing)
                }
                _uiState.update { it.copy(searchResults = results, isSearchingMarkets = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isSearchingMarkets = false) }
            }
        }
    }

    fun toggleWatchlist(tokenId: String) {
        val nextWatched = if (tokenId in watchlistIds) {
            watchlistIds.remove(tokenId)
            false
        } else {
            watchlistIds.add(tokenId)
            true
        }
        val token = _uiState.value.tokens.firstOrNull { it.id == tokenId }
            ?: _uiState.value.searchResults.firstOrNull { it.id == tokenId }
        val mint = token?.solanaMint ?: MarketRepository.knownSolanaMints()[tokenId]

        // Optimistic UI: apply locally first, roll back if the backend call fails.
        fun applyWatchlistState(watched: Boolean) {
            _uiState.update { state ->
                state.copy(
                    tokens = state.tokens.map { item ->
                        if (item.id == tokenId) item.copy(isWatchlisted = watched) else item
                    },
                    searchResults = state.searchResults.map { item ->
                        if (item.id == tokenId) item.copy(isWatchlisted = watched) else item
                    },
                )
            }
        }
        applyWatchlistState(nextWatched)

        if (token != null && !mint.isNullOrBlank()) {
            viewModelScope.launch {
                val succeeded = if (nextWatched) {
                    val entry = runCatching {
                        backend.addToBackendWatchlist(mint, token.symbol, token.name)
                    }.getOrNull()
                    if (entry != null && entry.watchlistId.isNotBlank()) {
                        backendWatchlistIds[tokenId] = entry.watchlistId
                    }
                    entry != null
                } else {
                    val wlId = backendWatchlistIds[tokenId]
                    if (wlId.isNullOrBlank()) {
                        // Seeded/sample watchlist entry with no backend id: local-only change.
                        true
                    } else {
                        val removed = runCatching {
                            backend.removeFromBackendWatchlist(wlId)
                        }.getOrDefault(false)
                        if (removed) backendWatchlistIds.remove(tokenId)
                        removed
                    }
                }
                if (!succeeded) {
                    if (nextWatched) watchlistIds.remove(tokenId) else watchlistIds.add(tokenId)
                    applyWatchlistState(!nextWatched)
                    setMessage("Couldn't update watchlist — reverted")
                }
            }
        }
    }

    fun setMessage(msg: String) {
        _uiState.update { it.copy(message = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun switchAdapterMode(mode: WalletAdapterMode) {
        if (_uiState.value.isLoading || selectedMode.value == mode) return
        selectedMode.value = mode
        _uiState.update { it.copy(message = null) }
    }

    fun connect(host: ComponentActivity, advanceOnboarding: Boolean = false) = host.lifecycleScope.launch {
        perform {
            activeClient().connect(host)
            val addr = _uiState.value.address
            if (!addr.isNullOrBlank()) {
                viewModelScope.launch {
                    runCatching { backend.syncTrackedWallet(addr, _uiState.value.accountLabel) }
                }
            }
            if (advanceOnboarding) {
                advanceToAlertsOnboarding()
            }
            "Wallet connected"
        }
    }

    fun signIn(host: ComponentActivity) = host.lifecycleScope.launch {
        perform {
            val result = activeClient().signIn(
                host,
                SeekerSignInPayload(
                    domain = "yourdapp.com",
                    statement = "Sign in to Crypin on devnet.",
                    chainId = "solana:devnet",
                ),
            )
            "Signed in! Signature: ${Base58.encodeToString(result.signature)}"
        }
    }

    fun signMessage(host: ComponentActivity, message: String) = host.lifecycleScope.launch {
        perform {
            val address = checkNotNull(_uiState.value.address)
            val signature = activeClient()
                .signMessages(host, listOf(address), listOf(message.encodeToByteArray()))
                .single()
            "Signature: ${Base58.encodeToString(signature)}"
        }
    }

    fun executeWizardTrade(
        host: FragmentActivity,
        mode: TradeWizardMode,
        fromTokenId: String,
        toTokenId: String,
        amountOrUsd: Double,
        requireBiometrics: Boolean,
        isFlagged: Boolean,
        onSigned: () -> Unit,
    ) {
        val runSignedFlow: () -> Unit = {
            host.lifecycleScope.launch {
                val primary = _uiState.value.tokens.firstOrNull { it.id == fromTokenId } ?: return@launch
                val counter = _uiState.value.tokens.firstOrNull { it.id == toTokenId }
                val qty = if (mode == TradeWizardMode.BUY) {
                    if (primary.priceUsd > 0.0) amountOrUsd / primary.priceUsd else 0.0
                } else {
                    amountOrUsd
                }
                val usdTotal = if (mode == TradeWizardMode.BUY) amountOrUsd else qty * primary.priceUsd
                if (qty <= 0.0 || usdTotal <= 0.0) return@launch

                var succeeded = false
                perform {
                    val txPayload = "${mode.name}:$fromTokenId->$toTokenId:$qty".encodeToByteArray()
                    val sigBytes = activeClient().signTransactions(host, listOf(txPayload)).firstOrNull()
                    val sigText = sigBytes?.let { Base58.encodeToString(it) } ?: "5CrypinSimSig${System.currentTimeMillis()}"

                    when (mode) {
                        TradeWizardMode.BUY -> {
                            val updated = (holdingsById[fromTokenId] ?: primary.holdingsAmount) + qty
                            holdingsById[fromTokenId] = updated
                            _uiState.update { state ->
                                state.copy(
                                    tokens = state.tokens.map {
                                        if (it.id == fromTokenId) it.copy(holdingsAmount = updated) else it
                                    }
                                )
                            }
                        }
                        TradeWizardMode.SELL -> {
                            val updated = max(0.0, (holdingsById[fromTokenId] ?: primary.holdingsAmount) - qty)
                            holdingsById[fromTokenId] = updated
                            _uiState.update { state ->
                                state.copy(
                                    tokens = state.tokens.map {
                                        if (it.id == fromTokenId) it.copy(holdingsAmount = updated) else it
                                    }
                                )
                            }
                        }
                        TradeWizardMode.SWAP -> {
                            val nextFrom = max(0.0, (holdingsById[fromTokenId] ?: primary.holdingsAmount) - qty)
                            holdingsById[fromTokenId] = nextFrom
                            val addTo = if (counter != null && counter.priceUsd > 0) usdTotal / counter.priceUsd else 0.0
                            val nextTo = (holdingsById[toTokenId] ?: counter?.holdingsAmount ?: 0.0) + addTo
                            if (counter != null) holdingsById[toTokenId] = nextTo
                            _uiState.update { state ->
                                state.copy(
                                    tokens = state.tokens.map { item ->
                                        when (item.id) {
                                            fromTokenId -> item.copy(holdingsAmount = nextFrom)
                                            toTokenId -> item.copy(holdingsAmount = nextTo)
                                            else -> item
                                        }
                                    }
                                )
                            }
                        }
                    }

                    val utcFmt = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val realizedPnl = if (mode == TradeWizardMode.SELL) usdTotal * 0.062 else 0.0
                    val unrealizedPnl = usdTotal * (primary.change24hPct / 100.0)
                    val receipt = TradeReceipt(
                        id = "rcp_${System.currentTimeMillis()}",
                        timestampIso = utcFmt.format(Date()),
                        pairLabel = "${primary.symbol} / ${counter?.symbol ?: "USDC"}",
                        side = if (mode == TradeWizardMode.SELL) "EXIT" else mode.name,
                        amountToken = qty,
                        symbol = primary.symbol,
                        priceUsd = primary.priceUsd,
                        totalUsd = usdTotal,
                        realizedPnlUsd = realizedPnl,
                        unrealizedPnlUsd = unrealizedPnl,
                        txSignature = sigText.take(44),
                    )

                    _uiState.update { state ->
                        state.copy(
                            tradeReceipts = listOf(receipt) + state.tradeReceipts,
                            latestTradeReceipt = receipt,
                        )
                    }
                    syncWidgetSnapshot()
                    succeeded = true
                    String.format(Locale.US, "%s %.4f %s (%s)", mode.label, qty, primary.symbol, "$${String.format(Locale.US, "%.2f", usdTotal)}")
                }
                if (succeeded) {
                    onSigned()
                }
            }
        }

        if (requireBiometrics || isFlagged) {
            BiometricAuthHelper.authenticate(
                activity = host,
                title = if (isFlagged) "Security Confirmation Required" else "Verify Crypin Transaction",
                subtitle = if (isFlagged) {
                    "This token has Holder Guard flags. Confirm identity before signing."
                } else {
                    "Authenticate with biometrics or device PIN to sign."
                },
                onSuccess = runSignedFlow,
                onError = { err -> setMessage("Biometric verification cancelled: $err") },
            )
        } else {
            runSignedFlow()
        }
    }

    fun exportTradeReceiptsCsv(host: FragmentActivity) {
        val receipts = _uiState.value.tradeReceipts
        if (receipts.isEmpty()) {
            setMessage("No trade receipts to export yet")
            return
        }
        val doExport = {
            val ok = CrypinShareHelper.exportReceiptsCsv(host, receipts)
            setMessage(if (ok) "Exported ${receipts.size} trade receipts as CSV" else "Unable to export CSV")
        }
        if (_uiState.value.holderGuardSettings.requireBiometricForFlaggedExit) {
            BiometricAuthHelper.authenticate(
                activity = host,
                title = "Export Trade Receipts",
                subtitle = "Confirm identity to export portfolio PnL CSV",
                onSuccess = doExport,
                onError = { err -> setMessage("Export cancelled: $err") },
            )
        } else {
            doExport()
        }
    }

    fun executeSwap(host: ComponentActivity, fromTokenId: String, toTokenId: String, amountFrom: Double) =
        host.lifecycleScope.launch {
            val fromToken = _uiState.value.tokens.firstOrNull { it.id == fromTokenId } ?: return@launch
            val toToken = _uiState.value.tokens.firstOrNull { it.id == toTokenId } ?: return@launch
            if (amountFrom <= 0.0 || toToken.priceUsd <= 0.0) return@launch

            val usdValue = amountFrom * fromToken.priceUsd
            val amountTo = usdValue / toToken.priceUsd

            perform {
                val txPayload = "SWAP:${fromToken.symbol}->${toToken.symbol}:$amountFrom".encodeToByteArray()
                val sigBytes = activeClient().signTransactions(host, listOf(txPayload)).firstOrNull()
                val sigText = sigBytes?.let { Base58.encodeToString(it) } ?: "5CrypinSwap${System.currentTimeMillis()}"
                val nextFrom = max(0.0, (holdingsById[fromTokenId] ?: fromToken.holdingsAmount) - amountFrom)
                val nextTo = (holdingsById[toTokenId] ?: toToken.holdingsAmount) + amountTo
                holdingsById[fromTokenId] = nextFrom
                holdingsById[toTokenId] = nextTo
                val utcFmt = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val receipt = TradeReceipt(
                    id = "rcp_${System.currentTimeMillis()}",
                    timestampIso = utcFmt.format(Date()),
                    pairLabel = "${fromToken.symbol} / ${toToken.symbol}",
                    side = "SWAP",
                    amountToken = amountFrom,
                    symbol = fromToken.symbol,
                    priceUsd = fromToken.priceUsd,
                    totalUsd = usdValue,
                    realizedPnlUsd = 0.0,
                    unrealizedPnlUsd = usdValue * (toToken.change24hPct / 100.0),
                    txSignature = sigText.take(44),
                )
                _uiState.update { state ->
                    state.copy(
                        tokens = state.tokens.map { item ->
                            when (item.id) {
                                fromTokenId -> item.copy(holdingsAmount = nextFrom)
                                toTokenId -> item.copy(holdingsAmount = nextTo)
                                else -> item
                            }
                        },
                        tradeReceipts = listOf(receipt) + state.tradeReceipts,
                    )
                }
                syncWidgetSnapshot()
                String.format(
                    Locale.US,
                    "Swapped %.4f %s → %.4f %s",
                    amountFrom,
                    fromToken.symbol,
                    amountTo,
                    toToken.symbol,
                )
            }
        }

    fun disconnect() = viewModelScope.launch {
        perform { activeClient().disconnect(); "Wallet disconnected" }
    }

    private fun mergeWithExisting(incoming: TokenMarketInfo, existing: TokenMarketInfo?): TokenMarketInfo {
        val held = holdingsById[incoming.id] ?: existing?.holdingsAmount ?: incoming.holdingsAmount
        val watched = (incoming.id in watchlistIds) || (existing?.isWatchlisted == true)
        return incoming.copy(
            holdingsAmount = held,
            isWatchlisted = watched,
            description = incoming.description.ifBlank { existing?.description.orEmpty() },
            chartData = existing?.chartData ?: incoming.chartData,
            ohlcData = existing?.ohlcData ?: incoming.ohlcData,
            timeframeChanges = incoming.timeframeChanges.ifEmpty { existing?.timeframeChanges ?: emptyMap() },
        )
    }

    private fun upsertToken(updated: TokenMarketInfo) {
        _uiState.update { state ->
            val exists = state.tokens.any { it.id == updated.id }
            val nextTokens = if (exists) {
                state.tokens.map { if (it.id == updated.id) updated else it }
            } else {
                state.tokens + updated
            }
            state.copy(tokens = nextTokens)
        }
    }

    private fun activeClient(): SeekerConnect<ComponentActivity> = when (selectedMode.value) {
        WalletAdapterMode.FAKE -> fakeSeekerConnect
        WalletAdapterMode.MWA -> mwaSeekerConnect
    }

    private suspend fun perform(action: suspend () -> String?) {
        _uiState.update { it.copy(isLoading = true, message = null) }
        try {
            val message = action()
            _uiState.update { it.copy(message = message) }
        } catch (e: SeekerConnectException) {
            _uiState.update { it.copy(message = "Failed: ${e.code}") }
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    companion object {
        private const val PREFS_NAME = "crypin_prefs"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val MARKETS_PAGE_SIZE = 10
    }
}
