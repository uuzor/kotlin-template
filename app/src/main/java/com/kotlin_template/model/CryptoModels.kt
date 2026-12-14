package com.kotlin_template.model

enum class AppScreen {
    SPLASH,
    ONBOARDING_WELCOME,
    ONBOARDING_ALERTS,
    MAIN,
    TOKEN_DETAILS,
    INTELLIGENCE_HUB,
    TRADE_WIZARD,
    QR_SCANNER,
}

enum class MainTab {
    DASHBOARD,
    MARKETS,
    ALERTS,
    PORTFOLIO,
    WALLET,
}

enum class IntelTab(val label: String) {
    HOLDER_GUARD("Holder Guard"),
    EXIT_PLANNER("Exit Planner"),
    RWA_DIVERGENCE("RWA Spreads"),
    SMART_MONEY("Smart Money"),
    SAFETY_CHECK("Safety Check"),
}

enum class PortfolioSubTab(val label: String) {
    HOLDINGS("Holdings"),
    EXIT_COST("Exit Planner"),
    RECEIPTS("Receipts"),
}

enum class TradeWizardMode(val label: String) {
    BUY("Buy"),
    SELL("Sell / Exit"),
    SWAP("Swap"),
}

enum class TradeWizardStep(val index: Int, val label: String) {
    SELECT_TOKEN(0, "1. Select"),
    ENTER_AMOUNT(1, "2. Amount"),
    CONFIRM(2, "3. Confirm"),
    RECEIPT(3, "4. Receipt"),
}

enum class MarketFilter {
    WATCHLISTS,
    TOP_GAINERS,
    TOP_LOSERS,
    ALL,
    RWA,
}

enum class Timeframe(val label: String) {
    H4("4H"),
    D1("1D"),
    D3("3D"),
    W1("1W"),
    M1("1M"),
    ALL("ALL"),
}

enum class ChartStyle {
    LINE,
    CANDLE,
}

enum class TokenDetailTab(val label: String) {
    OVERVIEW("Overview"),
    HOLDINGS("Holdings"),
    ORDERS("Orders"),
    TECHNICALS("Technicals"),
}

enum class TechnicalSignal(val label: String) {
    STRONG_BUY("Strong Buy"),
    BUY("Buy"),
    NEUTRAL("Neutral"),
    SELL("Sell"),
    STRONG_SELL("Strong Sell"),
}

data class PricePoint(
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Float,
    val timeLabel: String,
    val timestampMs: Long = 0L,
)

data class TechnicalIndicatorRow(
    val name: String,
    val period: String,
    val value: String,
    val signal: TechnicalSignal,
)

data class TechnicalAnalysisSummary(
    val overallSignal: TechnicalSignal,
    val buyCount: Int,
    val neutralCount: Int,
    val sellCount: Int,
    val rsi14: Double,
    val sma7: Double,
    val sma20: Double,
    val ema12: Double,
    val ema26: Double,
    val macd: Double,
    val supportLevel: Double,
    val resistanceLevel: Double,
    val volatilityPct: Double,
    val rows: List<TechnicalIndicatorRow>,
)

data class TokenMarketInfo(
    val id: String,
    val name: String,
    val symbol: String,
    val imageUrl: String? = null,
    val solanaMint: String? = null,
    val marketCapRank: Int? = null,
    val priceUsd: Double,
    val change24hPct: Double,
    val holdingsAmount: Double = 0.0,
    val description: String = "",
    val marketCapUsd: Double = 0.0,
    val volume24hUsd: Double = 0.0,
    val circulatingSupply: Double? = null,
    val totalSupply: Double? = null,
    val maxSupply: Double? = null,
    val high24hUsd: Double = priceUsd,
    val low24hUsd: Double = priceUsd,
    val athUsd: Double = 0.0,
    val athChangePct: Double = 0.0,
    val atlUsd: Double = 0.0,
    val fdvUsd: Double? = null,
    val isWatchlisted: Boolean = false,
    val chartData: Map<Timeframe, List<PricePoint>> = emptyMap(),
    val ohlcData: Map<Timeframe, List<PricePoint>> = emptyMap(),
    val timeframeChanges: Map<Timeframe, Double> = emptyMap(),
) {
    val holdingsValueUsd: Double
        get() = holdingsAmount * priceUsd

    fun changeFor(timeframe: Timeframe): Double =
        timeframeChanges[timeframe] ?: change24hPct
}

data class ActivityAlertItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val tokenId: String,
)

data class LiquidityPoolQuote(
    val poolName: String,
    val dexName: String,
    val poolAddress: String,
    val liquidityUsd: Double,
    val volume24hUsd: Double,
    val feePct: Double,
    val estimatedSlippagePct: Double,
    val estimatedExitMinutes: Double,
    val isRecommended: Boolean = false,
)

data class TokenSecurityReport(
    val tokenAddress: String,
    val tokenId: String?,
    val symbol: String,
    val name: String,
    val imageUrl: String? = null,
    val priceUsd: Double,
    val gtScore: Double,
    val securityScore: Double = gtScore,
    val verdict: String = "safe",
    val oneLine: String = "",
    val holdersCount: Int = 0,
    val mintAuthorityEnabled: Boolean,
    val freezeAuthorityEnabled: Boolean,
    val top10HoldersPct: Double,
    val poolLiquidityUsd: Double,
    val volume24hUsd: Double,
    val fdvUsd: Double,
    val isFlagged: Boolean,
    val riskFlags: List<String>,
    val pools: List<LiquidityPoolQuote>,
    val sourceLabel: String,
)

data class HolderGuardSettings(
    val watchMintFreezeAuthority: Boolean = true,
    val watchTop10Jump: Boolean = true,
    val liquidityDropThresholdPct: Int = 20,
    val requireBiometricForFlaggedExit: Boolean = true,
)

data class HolderGuardAlert(
    val id: String,
    val tokenId: String,
    val tokenAddress: String,
    val symbol: String,
    val reason: String,
    val severityLabel: String,
    val liquidityDropPct: Double,
    val top10Pct: Double,
    val mintOrFreezeChanged: Boolean,
    val detectedAtLabel: String,
)

data class RwaDivergenceItem(
    val id: String,
    val coinGeckoId: String,
    val symbol: String,
    val name: String,
    val category: String,
    val onchainPriceUsd: Double,
    val referencePriceUsd: Double,
    val spreadPct: Double,
    val poolLiquidityUsd: Double,
    val alertThresholdPct: Double = 1.0,
    val isAlertArmed: Boolean = true,
) {
    val isDiscount: Boolean get() = spreadPct < 0.0
    val isAlertTriggered: Boolean get() = kotlin.math.abs(spreadPct) >= alertThresholdPct
}

data class SmartMoneySignal(
    val id: String,
    val traderAddress: String,
    val traderLabel: String,
    val tokenId: String,
    val symbol: String,
    val action: String,
    val amountUsd: Double,
    val realizedPnlPct: Double,
    val txTimeAgo: String,
)

data class TradeReceipt(
    val id: String,
    val timestampIso: String,
    val pairLabel: String,
    val side: String,
    val amountToken: Double,
    val symbol: String,
    val priceUsd: Double,
    val totalUsd: Double,
    val realizedPnlUsd: Double,
    val unrealizedPnlUsd: Double,
    val txSignature: String,
)

data class SolanaPayUriData(
    val raw: String,
    val addressOrMint: String,
    val amountToken: Double? = null,
    val splTokenMint: String? = null,
    val label: String? = null,
    val isInvalidEthereumAddress: Boolean = false,
)

data class ClipboardBannerState(
    val rawText: String,
    val addressOrMint: String,
    val isWrongNetworkAddress: Boolean,
    val dismissed: Boolean = false,
)
