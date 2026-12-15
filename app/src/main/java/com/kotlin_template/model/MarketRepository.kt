package com.kotlin_template.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object MarketRepository {

    fun defaultHoldingsById(): Map<String, Double> = mapOf(
        "bitcoin" to 0.1134365,
        "ethereum" to 1.00708,
        "solana" to 23.8762,
        "usd-coin" to 1988.00,
    )

    fun defaultWatchlistIds(): Set<String> = setOf("bitcoin", "ethereum", "solana")

    data class CatalogEntry(
        val id: String,
        val name: String,
        val symbol: String,
        val solanaMint: String,
        val seedPriceUsd: Double,
        val seedChangePct: Double = 0.0,
    )

    fun verifiedCatalogEntries(): List<CatalogEntry> = listOf(
        CatalogEntry("bitcoin", "Bitcoin", "BTC", "3NZ9JMVBmGAqocybic2c7LQCJScmgsAZ6vQqTDzcqmJh", 94726.50, 0.33),
        CatalogEntry("ethereum", "Ethereum", "ETH", "7vfCXTUXx5WJV5JADk17DUJ4ksgau7utNKj4b963voxs", 2821.18, 1.15),
        CatalogEntry("solana", "Solana", "SOL", "So11111111111111111111111111111111111111112", 205.56, 3.35),
        CatalogEntry("usd-coin", "USDC", "USDC", "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", 1.00, -0.01),
        CatalogEntry("tether", "Tether", "USDT", "Es9vMFrzaCERmJfrF4H2FYD4KCoNkY11McCe8BenwNYB", 1.00, 0.01),
        CatalogEntry("jupiter-exchange-solana", "Jupiter", "JUP", "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN", 0.94, 4.12),
        CatalogEntry("bonk", "Bonk", "BONK", "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263", 0.000032, 6.40),
        CatalogEntry("dogwifcoin", "dogwifhat", "WIF", "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm", 2.18, -2.15),
        CatalogEntry("raydium", "Raydium", "RAY", "4k3Dyjzvzp8eMZWUXbBCjEvwSkkk59S5iCNLY3QrkX6R", 4.65, 5.10),
        CatalogEntry("jito-governance-token", "Jito", "JTO", "jtojtomepa8beP8AuQc6eXt5FriJwfFMwQx2v2f9mCL", 3.12, 2.75),
        CatalogEntry("pyth-network", "Pyth Network", "PYTH", "HZ1JovNiVvGrGNiiYvEozEVgZ58xaU3RKwX8eACQBCt3", 0.41, 1.85),
        CatalogEntry("orca", "Orca", "ORCA", "orcaEKTdK7LKz57vaAYr9QeNsVEPfiu6QeMU1kektZE", 3.85, 2.40),
        CatalogEntry("popcat", "Popcat", "POPCAT", "7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr", 0.88, -3.10),
        CatalogEntry("msol", "Marinade Staked SOL", "MSOL", "mSoLzYCxHdYgdzU16g5QSh3i5K3z3KZK7ytfqcJm7So", 248.40, 3.42),
        CatalogEntry("jitosol", "Jito Staked SOL", "JITOSOL", "J1toso1uCk3RLmjorhTtrVwY9HJ7X8V9yYac6Y7kGCPn", 236.90, 3.38),
        CatalogEntry("render-token", "Render", "RENDER", "rndrizKT3MK1iimdxRdWabcF7Zg7AR5T4nud4EkHBof", 7.45, 4.90),
        CatalogEntry("helium", "Helium", "HNT", "hntyVP6YFm1Hg25TN9WGLqM12b8TQmcknKrdu1oxWux", 6.12, -1.20),
        CatalogEntry("pudgy-penguins", "Pudgy Penguins", "PENGU", "2zMMhcVQEXDtdE6vsFS7S7D5oUodfJHE8vd1gnBouauv", 0.029, 7.25),
        CatalogEntry("official-trump", "Official Trump", "TRUMP", "6p6xgHyF7AeE6TZkSmFsko444wqoP15icUSqi2jfGiPN", 14.80, -4.60),
    )

    fun knownSolanaMints(): Map<String, String> =
        verifiedCatalogEntries().associate { it.id to it.solanaMint }

    fun idForMint(mint: String): String? =
        verifiedCatalogEntries().firstOrNull { it.solanaMint.equals(mint, ignoreCase = true) }?.id

    fun initialTokens(): List<TokenMarketInfo> = listOf(
        TokenMarketInfo(
            id = "bitcoin",
            name = "Bitcoin",
            symbol = "BTC",
            solanaMint = knownSolanaMints()["bitcoin"],
            marketCapRank = 1,
            priceUsd = 94726.50,
            change24hPct = 0.33,
            holdingsAmount = 0.1134365,
            description = "Bitcoin is the world's most traded cryptocurrency, and represents the largest piece of the crypto market pie.",
            marketCapUsd = 1_890_000_000_000.0,
            volume24hUsd = 31_600_000_000.0,
            circulatingSupply = 19_800_000.0,
            maxSupply = 21_000_000.0,
            high24hUsd = 96420.00,
            low24hUsd = 93180.50,
            athUsd = 109114.00,
            athChangePct = -13.18,
            isWatchlisted = true,
            chartData = generateFallbackSeriesMap(94726.50, 0.045, 1.1),
        ),
        TokenMarketInfo(
            id = "ethereum",
            name = "Ethereum",
            symbol = "ETH",
            solanaMint = knownSolanaMints()["ethereum"],
            marketCapRank = 2,
            priceUsd = 2821.18,
            change24hPct = 1.15,
            holdingsAmount = 1.00708,
            description = "Ethereum is a programmable Layer-1 blockchain powering smart contracts and decentralized finance.",
            marketCapUsd = 340_800_000_000.0,
            volume24hUsd = 18_600_000_000.0,
            circulatingSupply = 120_400_000.0,
            high24hUsd = 2890.00,
            low24hUsd = 2745.10,
            athUsd = 4891.70,
            athChangePct = -42.33,
            isWatchlisted = true,
            chartData = generateFallbackSeriesMap(2821.18, 0.05, 2.4),
        ),
        TokenMarketInfo(
            id = "solana",
            name = "Solana",
            symbol = "SOL",
            solanaMint = knownSolanaMints()["solana"],
            marketCapRank = 5,
            priceUsd = 205.56,
            change24hPct = 3.35,
            holdingsAmount = 23.8762,
            description = "Solana is a high-throughput Layer-1 blockchain engineered for sub-second finality and mobile-first decentralized apps.",
            marketCapUsd = 98_400_000_000.0,
            volume24hUsd = 6_800_000_000.0,
            circulatingSupply = 478_600_000.0,
            high24hUsd = 211.40,
            low24hUsd = 196.20,
            athUsd = 293.31,
            athChangePct = -29.92,
            isWatchlisted = true,
            chartData = generateFallbackSeriesMap(205.56, 0.06, 3.7),
        ),
        TokenMarketInfo(
            id = "usd-coin",
            name = "USDC",
            symbol = "USDC",
            solanaMint = knownSolanaMints()["usd-coin"],
            marketCapRank = 7,
            priceUsd = 1.00,
            change24hPct = -0.01,
            holdingsAmount = 1988.00,
            description = "USD Coin (USDC) is a fully reserved digital dollar redeemable 1:1 for US dollars.",
            marketCapUsd = 42_100_000_000.0,
            volume24hUsd = 7_400_000_000.0,
            circulatingSupply = 42_100_000_000.0,
            high24hUsd = 1.001,
            low24hUsd = 0.999,
            athUsd = 1.04,
            athChangePct = -3.85,
            isWatchlisted = false,
            chartData = generateFallbackSeriesMap(1.00, 0.002, 4.2),
        ),
    )

    fun initialRwaItems(): List<RwaDivergenceItem> = listOf(
        RwaDivergenceItem(
            id = "rwa_aapl",
            coinGeckoId = "backed-apple",
            symbol = "AAPLx",
            name = "Tokenized Apple (Solana)",
            category = "Tokenized Equity",
            onchainPriceUsd = 224.85,
            referencePriceUsd = 228.40,
            spreadPct = -1.55,
            poolLiquidityUsd = 1_840_000.0,
            alertThresholdPct = 1.0,
            isAlertArmed = true,
        ),
        RwaDivergenceItem(
            id = "rwa_nvda",
            coinGeckoId = "backed-nvidia",
            symbol = "NVDAx",
            name = "Tokenized NVIDIA (Solana)",
            category = "Tokenized Equity",
            onchainPriceUsd = 139.90,
            referencePriceUsd = 138.10,
            spreadPct = 1.30,
            poolLiquidityUsd = 2_410_000.0,
            alertThresholdPct = 1.0,
            isAlertArmed = true,
        ),
        RwaDivergenceItem(
            id = "rwa_paxg",
            coinGeckoId = "pax-gold",
            symbol = "PAXG",
            name = "PAX Gold (Solana Bridged)",
            category = "Commodity",
            onchainPriceUsd = 2678.40,
            referencePriceUsd = 2691.00,
            spreadPct = -0.47,
            poolLiquidityUsd = 4_950_000.0,
            alertThresholdPct = 0.5,
            isAlertArmed = false,
        ),
        RwaDivergenceItem(
            id = "rwa_ondo",
            coinGeckoId = "ondo-finance",
            symbol = "ONDO",
            name = "Ondo RWA Governance",
            category = "Treasury / Yield",
            onchainPriceUsd = 1.34,
            referencePriceUsd = 1.36,
            spreadPct = -1.47,
            poolLiquidityUsd = 3_120_000.0,
            alertThresholdPct = 1.0,
            isAlertArmed = true,
        ),
    )

    fun initialHolderGuardAlerts(): List<HolderGuardAlert> = listOf(
        HolderGuardAlert(
            id = "hg_1",
            tokenId = "solana",
            tokenAddress = "So11111111111111111111111111111111111111112",
            symbol = "SOL",
            reason = "All authorities renounced • Top-10 holders stable (14.2%)",
            severityLabel = "Verified Safe",
            liquidityDropPct = 0.0,
            top10Pct = 14.2,
            mintOrFreezeChanged = false,
            detectedAtLabel = "Live",
        ),
        HolderGuardAlert(
            id = "hg_2",
            tokenId = "bonk",
            tokenAddress = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            symbol = "BONK",
            reason = "Pool liquidity shifted -12.4% on Raydium CLMM in 15m",
            severityLabel = "Watchlist Alert",
            liquidityDropPct = 12.4,
            top10Pct = 21.8,
            mintOrFreezeChanged = false,
            detectedAtLabel = "8m ago",
        ),
    )

    fun initialSmartMoneySignals(): List<SmartMoneySignal> = listOf(
        SmartMoneySignal(
            id = "sm_1",
            traderAddress = "7xKX...9mQp",
            traderLabel = "Whale Desk #14",
            tokenId = "solana",
            symbol = "SOL",
            action = "BUY",
            amountUsd = 148_500.0,
            realizedPnlPct = 42.8,
            txTimeAgo = "6m ago",
        ),
        SmartMoneySignal(
            id = "sm_2",
            traderAddress = "3vNR...4tLw",
            traderLabel = "MEV Alpha Vault",
            tokenId = "ethereum",
            symbol = "ETH",
            action = "SELL",
            amountUsd = 92_300.0,
            realizedPnlPct = 18.4,
            txTimeAgo = "14m ago",
        ),
        SmartMoneySignal(
            id = "sm_3",
            traderAddress = "9qPL...2xKz",
            traderLabel = "Solana Smart LP",
            tokenId = "usd-coin",
            symbol = "USDC",
            action = "BUY",
            amountUsd = 210_000.0,
            realizedPnlPct = 9.2,
            txTimeAgo = "29m ago",
        ),
    )

    fun initialTradeReceipts(): List<TradeReceipt> = listOf(
        TradeReceipt(
            id = "rcp_1",
            timestampIso = "2026-12-14 01:42 UTC",
            pairLabel = "SOL / USDC",
            side = "SWAP",
            amountToken = 4.25,
            symbol = "SOL",
            priceUsd = 205.56,
            totalUsd = 873.63,
            realizedPnlUsd = 64.18,
            unrealizedPnlUsd = 112.40,
            txSignature = "5xK9mNqP2vRz8LwB4tYc7JdF3hG6sA1eW9uM",
        ),
        TradeReceipt(
            id = "rcp_2",
            timestampIso = "2026-12-13 19:15 UTC",
            pairLabel = "BTC / USDC",
            side = "BUY",
            amountToken = 0.025,
            symbol = "BTC",
            priceUsd = 94726.50,
            totalUsd = 2368.16,
            realizedPnlUsd = 0.0,
            unrealizedPnlUsd = 148.92,
            txSignature = "3pLm8QwX7nVb4KcZ2rYt6HfD9jS5aE1gU4oP",
        ),
    )

    fun onboardingPreviewAlerts(): List<ActivityAlertItem> = listOf(
        ActivityAlertItem(
            id = "alert_1",
            title = "You swapped SOL for USDC",
            subtitle = "Swapped 0.789 SOL for 159.25 USDC",
            timeAgo = "19m ago",
            tokenId = "solana",
        ),
        ActivityAlertItem(
            id = "alert_2",
            title = "You received SOL",
            subtitle = "Received 4.90 SOL on Devnet",
            timeAgo = "21m ago",
            tokenId = "solana",
        ),
        ActivityAlertItem(
            id = "alert_3",
            title = "Holder Guard Armed",
            subtitle = "Real-time mint/freeze & liquidity tracking enabled",
            timeAgo = "34m ago",
            tokenId = "bitcoin",
        ),
    )

    fun generateFallbackSeriesMap(
        basePrice: Double,
        volatility: Double,
        seedOffset: Double,
    ): Map<Timeframe, List<PricePoint>> {
        val count = 36
        return Timeframe.entries.associateWith { timeframe ->
            val tfScale = when (timeframe) {
                Timeframe.H4 -> 0.45
                Timeframe.D1 -> 1.0
                Timeframe.D3 -> 1.4
                Timeframe.W1 -> 1.9
                Timeframe.M1 -> 2.6
                Timeframe.ALL -> 3.8
            }
            val labels = when (timeframe) {
                Timeframe.H4 -> listOf("10:00", "11:00", "12:00", "13:00", "14:00")
                Timeframe.D1 -> listOf("06:00", "07:00", "08:00", "09:00", "10:00")
                Timeframe.D3 -> listOf("Day 1", "Day 1.5", "Day 2", "Day 2.5", "Today")
                Timeframe.W1 -> listOf("Mon", "Tue", "Wed", "Thu", "Sun")
                Timeframe.M1 -> listOf("Wk 1", "Wk 2", "Wk 3", "Wk 4", "Now")
                Timeframe.ALL -> listOf("2022", "2023", "2024", "2025", "2026")
            }

            var prev = basePrice * (1.0 - volatility * tfScale * 0.7)
            List(count) { idx ->
                val t = idx.toDouble() / (count - 1)
                val wave = sin((idx * 0.55) + seedOffset + timeframe.ordinal * 1.3) * 0.5 +
                    sin((idx * 1.35) + seedOffset * 2.1) * 0.35 +
                    sin((idx * 2.2) + seedOffset * 0.7) * 0.15
                val target = if (idx == count - 1) {
                    basePrice
                } else {
                    basePrice * (1.0 + wave * volatility * tfScale - (1.0 - t) * volatility * 0.35)
                }
                val open = prev
                val close = max(0.0001, target)
                val wickSpread = max(open, close) * (volatility * 0.22)
                val high = max(open, close) + wickSpread * (0.4 + abs(sin(idx + seedOffset)))
                val low = max(0.0001, min(open, close) - wickSpread * (0.4 + abs(sin(idx * 1.7))))
                val volume = (0.25f + 0.75f * abs(sin(idx * 0.8 + seedOffset)).toFloat())
                prev = close
                val labelIndex = ((idx.toFloat() / (count - 1)) * (labels.size - 1)).toInt()
                    .coerceIn(0, labels.lastIndex)
                PricePoint(
                    open = open,
                    high = high,
                    low = low,
                    close = close,
                    volume = volume,
                    timeLabel = labels[labelIndex],
                )
            }
        }
    }

    fun defaultEarnProducts(): List<EarnProduct> = listOf(
        EarnProduct(
            id = "kamino_usdc",
            name = "Lending Yield",
            protocol = "Kamino",
            apyPct = 4.50,
            poolLiquidityUsd = 85_128_765.0,
            volume24hUsd = 28_000_000.0,
            assetSymbol = "USDC",
            description = "Kamino is a money markets protocol for trading, borrowing, and lending assets. Deposit your USDC to earn real yield from Solana lending pools.",
        ),
    )
}

