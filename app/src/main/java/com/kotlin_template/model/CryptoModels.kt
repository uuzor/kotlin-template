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
    FUSE_RECEIVE,
    FUSE_SEND_AMOUNT,
    FUSE_REVIEW,
    FUSE_SETTINGS,
    FUSE_TOKEN_SELECT,
    FUSE_TOKEN_DETAILS,
    FUSE_SWAP,
    FUSE_SWAP_CONFIRM,
    FUSE_EARN,
    FUSE_EARN_DETAIL,
    FUSE_STOCK_LIST,
    FUSE_HISTORY,
    FUSE_ALERTS,
    FUSE_SPEND_GUARD,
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

enum class WalletHoldingFilter(val label: String) {
    ALL("All"),
    WATCHLIST("Watchlist"),
    CRYPTO("Crypto"),
    STOCKS("Stocks"),
    GAINERS("Gainers"),
}

enum class AlertRuleType(
    val apiType: String,
    val label: String,
    val requiresThreshold: Boolean,
    val thresholdHint: String,
    val unitSuffix: String,
) {
    PRICE_ABOVE("price_above", "Price Above", true, "Target USD price", "$"),
    PRICE_BELOW("price_below", "Price Below", true, "Target USD price", "$"),
    LIQUIDITY_DROP_PCT("liquidity_drop_pct", "Liquidity Drop %", true, "Drop percentage", "%"),
    LIQUIDITY_BELOW_USD("liquidity_below_usd", "Liquidity Below $", true, "Minimum pool USD", "$"),
    HOLDER_SHARE_ABOVE("holder_share_above", "Top-10 Share Above %", true, "Concentration %", "%"),
    MINT_AUTHORITY_CHANGE("mint_authority_change", "Mint Authority Change", false, "", ""),
    FREEZE_AUTHORITY_CHANGE("freeze_authority_change", "Freeze Authority Change", false, "", "");

    companion object {
        fun fromApiType(apiType: String): AlertRuleType =
            entries.firstOrNull { it.apiType.equals(apiType, ignoreCase = true) } ?: PRICE_ABOVE
    }
}

data class TriggeredAlertEvent(
    val id: String,
    val ruleId: String,
    val symbol: String,
    val address: String,
    val ruleType: String,
    val title: String,
    val detail: String,
    val triggeredAtLabel: String,
    val timestampMs: Long,
)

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
    val recipientAddress: String? = null,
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

data class SwapSafetyCheck(
    val priceImpactPct: Double,
    val poolLiquidityUsd: Double,
    val verdict: SwapSafetyVerdict,
    val reasons: List<String>,
    val poolName: String = "",
)

enum class SwapSafetyVerdict(val label: String, val level: String) {
    OK("Safe", "ok"),
    CAUTION("Caution", "caution"),
    HIGH_RISK("High Risk", "high_risk"),
}

data class EarnProduct(
    val id: String,
    val name: String,
    val protocol: String,
    val apyPct: Double,
    val poolLiquidityUsd: Double,
    val volume24hUsd: Double,
    val assetSymbol: String,
    val description: String,
)

data class EarnPoolTelemetry(
    val productId: String = "kamino_usdc",
    val poolLabel: String = "Kamino USDC Yield",
    val supplyApyPct: Double = 4.50,
    val borrowApyPct: Double = 6.00,
    val totalSupplyUsd: Double = 85_128_765.0,
    val totalBorrowUsd: Double = 78_169_925.0,
    val utilizationPct: Double = 91.8,
    val coingeckoPoolLiquidityUsd: Double = 185_000_000.0,
    val coingeckoVolume24hUsd: Double = 28_000_000.0,
    val deepestPoolName: String = "KMNO / USDC",
    val kmnoPriceUsd: Double = 0.0,
    val usdcPriceUsd: Double = 1.0,
    val chartSeriesByTimeframe: Map<String, List<PricePoint>> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val attribution: String = "Data by CoinGecko API",
)

