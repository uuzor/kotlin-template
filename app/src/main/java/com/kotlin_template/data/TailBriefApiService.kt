package com.kotlin_template.data

import android.content.Context
import com.kotlin_template.model.EarnPoolTelemetry
import com.kotlin_template.model.LiquidityPoolQuote
import com.kotlin_template.model.MarketRepository
import com.kotlin_template.model.PricePoint
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.SmartMoneySignal
import com.kotlin_template.model.Timeframe
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.model.TradeReceipt
import com.kotlin_template.widget.CrypinWidgetSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class TailBriefExitQuote(
    val address: String,
    val symbol: String,
    val name: String,
    val poolAddress: String,
    val poolName: String,
    val reserveUsd: Double,
    val priceUsd: Double,
    val amountTokens: Double,
    val grossUsd: Double,
    val priceImpactPct: Double,
    val avgPriceUsd: Double,
    val netUsd: Double,
    val warnings: List<String>,
    val disclaimer: String,
    val attribution: String,
)

data class TailBriefWalletSyncResult(
    val walletId: String,
    val totalValueUsd: Double,
    val change24hUsd: Double,
    val change24hPct: Double,
    val realizedPnlUsd: Double,
    val unrealizedPnlUsd: Double,
    val holdings: List<TokenMarketInfo>,
    val recentReceipts: List<TradeReceipt>,
    val biggestMoveSymbol: String?,
    val biggestMovePct: Double?,
)

data class TailBriefWatchlistEntry(
    val watchlistId: String,
    val address: String,
    val symbol: String,
    val name: String,
    val note: String? = null,
    val priceUsd: Double?,
    val alertsCount: Int,
    val securityScore: Double? = null,
    val securityVerdict: String? = null,
    val securityOneLine: String? = null,
    val riskFlags: List<String> = emptyList(),
)

data class TailBriefAlertRule(
    val id: String,
    val address: String,
    val symbol: String,
    val name: String = "",
    val type: String,
    val threshold: Double?,
    val enabled: Boolean,
    val lastTriggeredAt: String? = null,
)

/**
 * Direct client for the Tail Brief backend (`https://tail-brief-api.vercel.app`).
 * All CoinGecko & GeckoTerminal market/on-chain data is served through this backend.
 */
class TailBriefApiService(context: Context? = null) {

    private val appContext = context?.applicationContext
    private val prefs = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val requestSemaphore = Semaphore(4)

    suspend fun fetchMarketsPage(
        page: Int,
        perPage: Int = 10,
    ): List<TokenMarketInfo> = withContext(Dispatchers.IO) {
        val catalog = MarketRepository.verifiedCatalogEntries()
        val fromIdx = ((page - 1) * perPage).coerceAtLeast(0)
        if (fromIdx >= catalog.size) return@withContext emptyList()
        val slice = catalog.subList(fromIdx, min(catalog.size, fromIdx + perPage))
        val existingById = MarketRepository.initialTokens().associateBy { it.id }

        coroutineScope {
            slice.mapIndexed { idx, entry ->
                async {
                    requestSemaphore.withPermit {
                        fetchCatalogTokenInfo(
                            entry = entry,
                            rank = fromIdx + idx + 1,
                            existing = existingById[entry.id],
                            includeSecurity = false,
                        )
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    suspend fun searchTokens(
        query: String,
        loadedTokens: List<TokenMarketInfo>,
    ): List<TokenMarketInfo> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        // If user entered a Solana Base58 mint address, resolve directly via backend
        if (BASE58_MINT_REGEX.matches(trimmed)) {
            val resolved = fetchTokenByMint(
                mint = trimmed,
                existing = loadedTokens.firstOrNull { it.solanaMint.equals(trimmed, ignoreCase = true) },
            )
            return@withContext listOfNotNull(resolved)
        }

        val backendSearchDeferred = async {
            runCatching { searchBackendCoins(trimmed, limit = 12) }.getOrDefault(emptyList())
        }

        val matchingEntries = MarketRepository.verifiedCatalogEntries().filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.symbol.contains(trimmed, ignoreCase = true) ||
                it.id.contains(trimmed, ignoreCase = true)
        }

        val alreadyLoaded = loadedTokens.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.symbol.contains(trimmed, ignoreCase = true) ||
                it.solanaMint.equals(trimmed, ignoreCase = true)
        }
        val missingEntries = matchingEntries.filter { entry ->
            alreadyLoaded.none { it.id == entry.id || it.solanaMint == entry.solanaMint }
        }.take(4)

        val fetchedMissing = coroutineScope {
            missingEntries.map { entry ->
                async {
                    requestSemaphore.withPermit {
                        fetchCatalogTokenInfo(entry, rank = null, existing = null)
                    }
                }
            }.awaitAll().filterNotNull()
        }

        val remoteResults = backendSearchDeferred.await()
        (alreadyLoaded + fetchedMissing + remoteResults).distinctBy { it.id.lowercase(Locale.US) }
    }

    suspend fun searchBackendCoins(
        query: String,
        limit: Int = 12,
    ): List<TokenMarketInfo> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val url = BASE_URL.toHttpUrl().newBuilder()
            .addPathSegment("search")
            .addQueryParameter("q", trimmed)
            .addQueryParameter("limit", limit.coerceIn(1, 25).toString())
            .build()
            .toString()
        val root = JSONObject(executeGet(url, requiresAuth = false))
        val knownMints = MarketRepository.knownSolanaMints()
        val catalogById = MarketRepository.verifiedCatalogEntries().associateBy { it.id.lowercase(Locale.US) }
        val catalogBySymbol = MarketRepository.verifiedCatalogEntries().associateBy { it.symbol.uppercase(Locale.US) }

        fun parseCoinObj(obj: JSONObject): TokenMarketInfo? {
            val id = obj.optString("id").ifBlank { return null }
            val sym = obj.optString("symbol").uppercase(Locale.US).ifBlank { return null }
            val name = obj.optString("name").ifBlank { sym }
            val price = obj.optDouble("priceUsd").takeIf { !it.isNaN() && it > 0.0 }
                ?: catalogById[id.lowercase(Locale.US)]?.seedPriceUsd
                ?: 0.0
            val change24 = obj.optDouble("change24hPct").takeIf { !it.isNaN() } ?: 0.0
            val mcap = obj.optDouble("marketCapUsd").takeIf { !it.isNaN() } ?: 0.0
            val rank = obj.optInt("marketCapRank").takeIf { it > 0 }
            val imageUrl = obj.optString("image").takeIf { it.isNotBlank() && it != "null" }
            val mint = obj.optString("address").takeIf { it.isNotBlank() && it != "null" }
                ?: knownMints[id]
                ?: catalogBySymbol[sym]?.solanaMint
            val seriesMap = if (price > 0.0) {
                MarketRepository.generateFallbackSeriesMap(
                    basePrice = price,
                    volatility = if (sym == "USDC" || sym == "USDT") 0.002 else 0.055,
                    seedOffset = abs(id.hashCode() % 17).toDouble() + 1.0,
                )
            } else emptyMap()
            return TokenMarketInfo(
                id = id,
                name = name,
                symbol = sym,
                imageUrl = imageUrl,
                solanaMint = mint,
                marketCapRank = rank,
                priceUsd = price,
                change24hPct = change24,
                marketCapUsd = mcap,
                volume24hUsd = mcap * 0.05,
                chartData = seriesMap,
                ohlcData = seriesMap,
            )
        }

        val list = mutableListOf<TokenMarketInfo>()
        root.optJSONObject("bestMatch")?.let { parseCoinObj(it) }?.let { list.add(it) }
        val items = root.optJSONArray("items")
        if (items != null) {
            for (i in 0 until items.length()) {
                parseCoinObj(items.getJSONObject(i))?.let { list.add(it) }
            }
        }
        list.distinctBy { it.id.lowercase(Locale.US) }
    }

    suspend fun fetchTokenOhlcv(
        mintAddress: String,
        timeframe: Timeframe,
    ): List<PricePoint> = withContext(Dispatchers.IO) {
        val (apiTf, limit) = when (timeframe) {
            Timeframe.H4 -> "minute" to 60
            Timeframe.D1 -> "hour" to 24
            Timeframe.D3 -> "hour" to 72
            Timeframe.W1 -> "hour" to 168
            Timeframe.M1 -> "day" to 30
            Timeframe.ALL -> "day" to 120
        }
        val url = BASE_URL.toHttpUrl().newBuilder()
            .addPathSegments("token/$mintAddress/ohlcv")
            .addQueryParameter("network", "solana")
            .addQueryParameter("timeframe", apiTf)
            .addQueryParameter("limit", limit.toString())
            .build()
            .toString()
        val root = JSONObject(executeGet(url, requiresAuth = false))
        val candles = root.optJSONArray("candles") ?: return@withContext emptyList()
        val labelFmt = when (timeframe) {
            Timeframe.H4, Timeframe.D1 -> SimpleDateFormat("HH:mm", Locale.US)
            Timeframe.D3, Timeframe.W1 -> SimpleDateFormat("MMM d HH:mm", Locale.US)
            Timeframe.M1, Timeframe.ALL -> SimpleDateFormat("MMM d", Locale.US)
        }
        buildList {
            for (i in 0 until candles.length()) {
                val c = candles.getJSONObject(i)
                val tsSec = c.optLong("ts", 0L)
                val tsMs = if (tsSec > 0L) tsSec * 1000L else System.currentTimeMillis()
                val close = c.optDouble("close").takeIf { !it.isNaN() && it > 0.0 } ?: continue
                val open = c.optDouble("open").takeIf { !it.isNaN() && it > 0.0 } ?: close
                val high = c.optDouble("high").takeIf { !it.isNaN() && it > 0.0 } ?: max(open, close)
                val low = c.optDouble("low").takeIf { !it.isNaN() && it > 0.0 } ?: min(open, close)
                val vol = c.optDouble("volume").takeIf { !it.isNaN() } ?: 0.0
                add(
                    PricePoint(
                        open = open,
                        high = high,
                        low = low,
                        close = close,
                        volume = vol.toFloat(),
                        timeLabel = labelFmt.format(Date(tsMs)),
                        timestampMs = tsMs,
                    )
                )
            }
        }
    }

    suspend fun fetchKaminoUsdcPoolTelemetry(
        timeframeLabel: String = "7D",
    ): EarnPoolTelemetry = withContext(Dispatchers.IO) {
        val usdcMint = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"
        val kmnoMint = "KMNo3nJsBXfcpJTVhZcXLW7RmTwTt4GVFE7suUBo9sS"
        val (apiTf, limit) = when (timeframeLabel.uppercase(Locale.US)) {
            "7D" -> "hour" to 168
            "30D" -> "day" to 30
            "1Y" -> "day" to 180
            else -> "day" to 365
        }

        coroutineScope {
            val kmnoSecDeferred = async {
                runCatching {
                    JSONObject(executeGet("$BASE_URL/token/$kmnoMint/security?network=solana", requiresAuth = false))
                }.getOrNull()
            }
            val usdcSecDeferred = async {
                runCatching {
                    JSONObject(executeGet("$BASE_URL/token/$usdcMint/security?network=solana", requiresAuth = false))
                }.getOrNull()
            }
            val kmnoQuoteDeferred = async {
                runCatching { fetchExitQuote(kmnoMint, amountUsd = 1000.0) }.getOrNull()
            }
            val usdcQuoteDeferred = async {
                runCatching { fetchExitQuote(usdcMint, amountUsd = 1000.0) }.getOrNull()
            }
            val ohlcvDeferred = async {
                val url = BASE_URL.toHttpUrl().newBuilder()
                    .addPathSegments("token/$kmnoMint/ohlcv")
                    .addQueryParameter("network", "solana")
                    .addQueryParameter("timeframe", apiTf)
                    .addQueryParameter("limit", limit.toString())
                    .build()
                    .toString()
                runCatching {
                    val root = JSONObject(executeGet(url, requiresAuth = false))
                    val candles = root.optJSONArray("candles")
                    val fmt = if (apiTf == "hour") {
                        SimpleDateFormat("MMM d HH:mm", Locale.US)
                    } else {
                        SimpleDateFormat("MMM d", Locale.US)
                    }
                    buildList {
                        if (candles != null) {
                            for (i in 0 until candles.length()) {
                                val c = candles.getJSONObject(i)
                                val tsSec = c.optLong("ts", 0L)
                                val tsMs = if (tsSec > 0L) tsSec * 1000L else System.currentTimeMillis()
                                val close = c.optDouble("close").takeIf { !it.isNaN() && it > 0.0 } ?: continue
                                val open = c.optDouble("open").takeIf { !it.isNaN() && it > 0.0 } ?: close
                                val high = c.optDouble("high").takeIf { !it.isNaN() && it > 0.0 } ?: max(open, close)
                                val low = c.optDouble("low").takeIf { !it.isNaN() && it > 0.0 } ?: min(open, close)
                                val vol = c.optDouble("volume").takeIf { !it.isNaN() } ?: 0.0
                                add(
                                    PricePoint(
                                        open = open,
                                        high = high,
                                        low = low,
                                        close = close,
                                        volume = vol.toFloat(),
                                        timeLabel = fmt.format(Date(tsMs)),
                                        timestampMs = tsMs,
                                    )
                                )
                            }
                        }
                    }
                }.getOrDefault(emptyList())
            }
            val kaminoReserveDeferred = async {
                runCatching {
                    val raw = executeGet(
                        "https://api.kamino.finance/kamino-market/7u3HeHxYDLhnCoErrtycNokbQYbWGzLs6JSDqGAv5PfF/reserves/metrics",
                        requiresAuth = false,
                    )
                    val arr = JSONArray(raw)
                    var bestObj: JSONObject? = null
                    var bestSupplyUsd = -1.0
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        if (obj.optString("liquidityToken").equals("USDC", ignoreCase = true)) {
                            val supplyUsd = obj.optString("totalSupplyUsd").toDoubleOrNull() ?: 0.0
                            if (supplyUsd > bestSupplyUsd) {
                                bestSupplyUsd = supplyUsd
                                bestObj = obj
                            }
                        }
                    }
                    bestObj
                }.getOrNull()
            }

            val kmnoSec = kmnoSecDeferred.await()
            val usdcSec = usdcSecDeferred.await()
            val kmnoQuote = kmnoQuoteDeferred.await()
            val usdcQuote = usdcQuoteDeferred.await()
            val candles = ohlcvDeferred.await()
            val kaminoRes = kaminoReserveDeferred.await()

            val supplyApyPct = kaminoRes?.optString("supplyApy")?.toDoubleOrNull()
                ?.let { (it * 100.0).coerceIn(0.1, 45.0) }
                ?: 4.50
            val borrowApyPct = kaminoRes?.optString("borrowApy")?.toDoubleOrNull()
                ?.let { (it * 100.0).coerceIn(0.1, 60.0) }
                ?: 6.00
            val totalSupplyUsd = kaminoRes?.optString("totalSupplyUsd")?.toDoubleOrNull()
                ?.takeIf { it > 1_000_000.0 }
                ?: 85_128_765.0
            val totalBorrowUsd = kaminoRes?.optString("totalBorrowUsd")?.toDoubleOrNull()
                ?.takeIf { it > 0.0 }
                ?: 78_169_925.0
            val utilizationPct = if (totalSupplyUsd > 0.0) {
                ((totalBorrowUsd / totalSupplyUsd) * 100.0).coerceIn(0.0, 100.0)
            } else {
                91.8
            }

            val cgPoolLiq = usdcSec?.optDouble("liquidityUsd")?.takeIf { !it.isNaN() && it > 0.0 }
                ?: kmnoSec?.optDouble("liquidityUsd")?.takeIf { !it.isNaN() && it > 0.0 }
                ?: kmnoQuote?.reserveUsd?.takeIf { it > 0.0 }
                ?: 1_407_604.0
            val kmnoDeepReserve = kmnoSec?.optJSONObject("deepestPool")?.optDouble("reserveUsd")?.takeIf { !it.isNaN() && it > 0.0 }
                ?: kmnoQuote?.reserveUsd?.takeIf { it > 0.0 }
                ?: cgPoolLiq
            val deepestName = kmnoSec?.optJSONObject("deepestPool")?.optString("name")?.ifBlank { null }
                ?: kmnoQuote?.poolName?.ifBlank { null }
                ?: "KMNO / USDC"
            val est24hVol = candles.sumOf { it.volume.toDouble() }.takeIf { it > 0.0 }
                ?: max(240_000.0, kmnoDeepReserve * 0.45)

            EarnPoolTelemetry(
                productId = "kamino_usdc",
                poolLabel = "Kamino USDC Yield",
                supplyApyPct = supplyApyPct,
                borrowApyPct = borrowApyPct,
                totalSupplyUsd = totalSupplyUsd,
                totalBorrowUsd = totalBorrowUsd,
                utilizationPct = utilizationPct,
                coingeckoPoolLiquidityUsd = kmnoDeepReserve,
                coingeckoVolume24hUsd = est24hVol,
                deepestPoolName = deepestName,
                kmnoPriceUsd = kmnoQuote?.priceUsd ?: 0.0,
                usdcPriceUsd = usdcQuote?.priceUsd?.takeIf { it > 0.0 } ?: 1.0,
                chartSeriesByTimeframe = if (candles.isNotEmpty()) mapOf(timeframeLabel to candles) else emptyMap(),
                isLoading = false,
                error = null,
                attribution = usdcSec?.optString("attribution")?.ifBlank { null } ?: DEFAULT_ATTRIBUTION,
            )
        }
    }

    suspend fun fetchTokenDetails(
        coinIdOrMint: String,
        existing: TokenMarketInfo?,
    ): TokenMarketInfo = withContext(Dispatchers.IO) {
        val catalogMatch = MarketRepository.verifiedCatalogEntries().firstOrNull {
            it.id.equals(coinIdOrMint, ignoreCase = true) ||
                it.solanaMint.equals(coinIdOrMint, ignoreCase = true) ||
                it.symbol.equals(coinIdOrMint, ignoreCase = true)
        }
        val mint = existing?.solanaMint
            ?: catalogMatch?.solanaMint
            ?: MarketRepository.knownSolanaMints()[coinIdOrMint]
            ?: coinIdOrMint

        val entry = catalogMatch ?: MarketRepository.CatalogEntry(
            id = existing?.id ?: mint,
            name = existing?.name ?: "Solana Token",
            symbol = existing?.symbol ?: mint.take(4).uppercase(Locale.US),
            solanaMint = mint,
            seedPriceUsd = existing?.priceUsd ?: 0.0,
        )

        fetchCatalogTokenInfo(entry, rank = existing?.marketCapRank, existing = existing, includeSecurity = true)
            ?: existing
            ?: throw IOException("Unable to load token details from backend")
    }

    suspend fun fetchLivePrices(tokens: List<TokenMarketInfo>): Map<String, Pair<Double, Double>> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                tokens.mapNotNull { token ->
                    val mint = token.solanaMint ?: MarketRepository.knownSolanaMints()[token.id]
                    if (mint.isNullOrBlank()) null else token.id to mint
                }.distinctBy { it.first }.map { (id, mint) ->
                    async {
                        requestSemaphore.withPermit {
                            val quote = runCatching { fetchExitQuote(mint, amountUsd = 1000.0) }.getOrNull()
                            if (quote != null && quote.priceUsd > 0.0) {
                                val existingChange = tokens.firstOrNull { it.id == id }?.change24hPct ?: 0.0
                                id to (quote.priceUsd to existingChange)
                            } else {
                                null
                            }
                        }
                    }
                }.awaitAll().filterNotNull().toMap()
            }
        }

    suspend fun fetchExitQuote(
        mintAddress: String,
        amountTokens: Double? = null,
        amountUsd: Double? = null,
    ): TailBriefExitQuote = withContext(Dispatchers.IO) {
        val urlBuilder = BASE_URL.toHttpUrl().newBuilder()
            .addPathSegments("token/$mintAddress/exit-quote")
            .addQueryParameter("network", "solana")
        when {
            amountTokens != null && amountTokens > 0.0 -> urlBuilder.addQueryParameter("amount", amountTokens.toString())
            amountUsd != null && amountUsd > 0.0 -> urlBuilder.addQueryParameter("amountUsd", amountUsd.toString())
            else -> urlBuilder.addQueryParameter("amountUsd", "1000")
        }

        val root = JSONObject(executeGet(urlBuilder.build().toString(), requiresAuth = false))
        val poolObj = root.optJSONObject("pool")
        val warningsArray = root.optJSONArray("warnings")
        val warnings = buildList {
            if (warningsArray != null) {
                for (i in 0 until warningsArray.length()) {
                    warningsArray.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                }
            }
        }
        TailBriefExitQuote(
            address = root.optString("address", mintAddress),
            symbol = root.optString("symbol").ifBlank { mintAddress.take(4).uppercase(Locale.US) },
            name = root.optString("name").ifBlank { "Solana Token" },
            poolAddress = poolObj?.optString("address").orEmpty(),
            poolName = poolObj?.optString("name").orEmpty().ifBlank { "Solana Pool" },
            reserveUsd = poolObj?.optDouble("reserveUsd")?.takeIf { !it.isNaN() } ?: 0.0,
            priceUsd = root.optDouble("priceUsd").takeIf { !it.isNaN() } ?: 0.0,
            amountTokens = root.optDouble("amountTokens").takeIf { !it.isNaN() } ?: 0.0,
            grossUsd = root.optDouble("grossUsd").takeIf { !it.isNaN() } ?: 0.0,
            priceImpactPct = root.optDouble("priceImpactPct").takeIf { !it.isNaN() } ?: 0.0,
            avgPriceUsd = root.optDouble("avgPriceUsd").takeIf { !it.isNaN() } ?: 0.0,
            netUsd = root.optDouble("netUsd").takeIf { !it.isNaN() } ?: 0.0,
            warnings = warnings,
            disclaimer = root.optString("disclaimer"),
            attribution = root.optString("attribution", DEFAULT_ATTRIBUTION),
        )
    }

    suspend fun fetchOnchainTokenSecurity(
        addressOrId: String,
        knownTokens: List<TokenMarketInfo>,
        sellUsdForQuotes: Double = 2_500.0,
    ): TokenSecurityReport = withContext(Dispatchers.IO) {
        val matchedToken = knownTokens.firstOrNull {
            it.solanaMint.equals(addressOrId, ignoreCase = true) ||
                it.id.equals(addressOrId, ignoreCase = true) ||
                it.symbol.equals(addressOrId, ignoreCase = true)
        }
        val mint = matchedToken?.solanaMint
            ?: MarketRepository.knownSolanaMints()[matchedToken?.id]
            ?: MarketRepository.knownSolanaMints()[addressOrId]
            ?: addressOrId

        val secUrl = BASE_URL.toHttpUrl().newBuilder()
            .addPathSegments("token/$mint/security")
            .addQueryParameter("network", "solana")
            .build()
            .toString()

        val secJson = JSONObject(executeGet(secUrl, requiresAuth = false))
        val exitQuote = runCatching { fetchExitQuote(mint, amountUsd = sellUsdForQuotes) }.getOrNull()

        val name = secJson.optString("name").ifBlank { matchedToken?.name ?: "Solana Token" }
        val symbol = secJson.optString("symbol").ifBlank { matchedToken?.symbol ?: mint.take(4) }.uppercase(Locale.US)
        val gtScore = secJson.optDouble("gtScore").takeIf { !it.isNaN() }
            ?: secJson.optDouble("score").takeIf { !it.isNaN() }
            ?: 70.0
        val appScore = secJson.optDouble("score").takeIf { !it.isNaN() } ?: gtScore
        val verdict = secJson.optString("verdict", "caution")
        val oneLine = secJson.optString("oneLine")
        val mintAuth = secJson.optBoolean("mintAuthority", false)
        val freezeAuth = secJson.optBoolean("freezeAuthority", false)
        val top10Pct = secJson.optDouble("top10Pct").takeIf { !it.isNaN() } ?: 0.0
        val holdersCount = secJson.optInt("holdersCount", 0)
        val liquidityUsd = secJson.optDouble("liquidityUsd").takeIf { !it.isNaN() } ?: 0.0
        val attribution = secJson.optString("attribution", DEFAULT_ATTRIBUTION)
        val imageUrl = secJson.optString("image").takeIf { it.isNotBlank() && it != "null" }

        val deepestObj = secJson.optJSONObject("deepestPool")
        val rawFlags = secJson.optJSONArray("flags")
        val flagList = buildList {
            if (rawFlags != null) {
                for (i in 0 until rawFlags.length()) {
                    val f = rawFlags.optString(i)
                    if (f.isNotBlank()) add(humanizeFlag(f))
                }
            }
        }

        val deepestPoolQuote = if (deepestObj != null || exitQuote != null) {
            val poolName = exitQuote?.poolName?.ifBlank { null }
                ?: deepestObj?.optString("name")?.ifBlank { null }
                ?: "$symbol / USDC"
            val poolAddr = exitQuote?.poolAddress?.ifBlank { null }
                ?: deepestObj?.optString("address").orEmpty()
            val reserveUsd = exitQuote?.reserveUsd?.takeIf { it > 0.0 }
                ?: deepestObj?.optDouble("reserveUsd")?.takeIf { !it.isNaN() }
                ?: liquidityUsd
            val slip = exitQuote?.priceImpactPct?.takeIf { it > 0.0 }
                ?: estimateSlippagePct(sellUsdForQuotes, reserveUsd)
            val estVol = max(120_000.0, reserveUsd * 0.45)
            LiquidityPoolQuote(
                poolName = poolName,
                dexName = "Deepest Pool (${poolName.substringBefore("/").trim()})",
                poolAddress = poolAddr,
                liquidityUsd = reserveUsd,
                volume24hUsd = estVol,
                feePct = 0.25,
                estimatedSlippagePct = slip,
                estimatedExitMinutes = estimateExitMinutes(sellUsdForQuotes, estVol),
                isRecommended = true,
            )
        } else null

        val secondaryPools = buildDerivedPools(
            symbol = symbol,
            totalLiquidityUsd = max(45_000.0, liquidityUsd),
            volume24hUsd = max(120_000.0, (matchedToken?.volume24hUsd ?: liquidityUsd * 0.65)),
            sellUsd = sellUsdForQuotes,
        )
        val allPools = if (deepestPoolQuote != null) {
            listOf(deepestPoolQuote) + secondaryPools.take(2).map { it.copy(isRecommended = false) }
        } else {
            secondaryPools
        }

        val priceUsd = exitQuote?.priceUsd?.takeIf { it > 0.0 } ?: matchedToken?.priceUsd ?: 0.0
        val isFlagged = verdict != "safe" || mintAuth || freezeAuth || flagList.isNotEmpty()

        TokenSecurityReport(
            tokenAddress = mint,
            tokenId = matchedToken?.id ?: MarketRepository.idForMint(mint),
            symbol = symbol,
            name = name,
            imageUrl = imageUrl ?: matchedToken?.imageUrl,
            priceUsd = priceUsd,
            gtScore = gtScore,
            securityScore = appScore,
            verdict = verdict,
            oneLine = oneLine,
            holdersCount = holdersCount,
            mintAuthorityEnabled = mintAuth,
            freezeAuthorityEnabled = freezeAuth,
            top10HoldersPct = top10Pct,
            poolLiquidityUsd = liquidityUsd,
            volume24hUsd = matchedToken?.volume24hUsd ?: (liquidityUsd * 0.6),
            fdvUsd = matchedToken?.fdvUsd ?: matchedToken?.marketCapUsd ?: (liquidityUsd * 6.0),
            isFlagged = isFlagged,
            riskFlags = flagList,
            pools = allPools,
            sourceLabel = attribution,
        )
    }

    suspend fun ensureSession(walletAddress: String? = null): String? = withContext(Dispatchers.IO) {
        val p = prefs ?: return@withContext null
        val savedHost = p.getString(KEY_API_HOST, null)
        if (savedHost != BASE_URL) {
            p.edit()
                .remove(KEY_API_KEY)
                .remove(KEY_USER_ID)
                .putString(KEY_API_HOST, BASE_URL)
                .apply()
        }

        var apiKey = p.getString(KEY_API_KEY, null)
        var deviceToken = p.getString(KEY_DEVICE_TOKEN, null)
        if (deviceToken.isNullOrBlank()) {
            deviceToken = "crypin-android-${UUID.randomUUID()}"
            p.edit().putString(KEY_DEVICE_TOKEN, deviceToken).apply()
        }

        if (apiKey.isNullOrBlank()) {
            val payload = JSONObject().apply {
                put("label", "Crypin Android")
                if (!walletAddress.isNullOrBlank()) {
                    put("walletAddress", walletAddress)
                }
            }
            val resp = JSONObject(
                executePost("$BASE_URL/users", payload.toString(), requiresAuth = false)
            )
            apiKey = resp.optString("apiKey").takeIf { it.isNotBlank() } ?: return@withContext null
            val userId = resp.optString("userId")
            p.edit()
                .putString(KEY_API_KEY, apiKey)
                .putString(KEY_USER_ID, userId)
                .putString(KEY_API_HOST, BASE_URL)
                .apply()
        }

        runCatching {
            val devPayload = JSONObject().apply {
                put("token", deviceToken)
                put("platform", "android")
            }
            executePost("$BASE_URL/devices", devPayload.toString(), requiresAuth = true)
        }

        apiKey
    }

    suspend fun fetchBackendWatchlist(enrich: String = "security"): List<TailBriefWatchlistEntry> =
        withContext(Dispatchers.IO) {
            ensureSession() ?: return@withContext emptyList()
            val url = BASE_URL.toHttpUrl().newBuilder()
                .addPathSegment("watchlist")
                .addQueryParameter("enrich", enrich)
                .build()
                .toString()
            val resp = JSONObject(executeGet(url, requiresAuth = true))
            val items = resp.optJSONArray("items") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val sec = obj.optJSONObject("security")
                    val flagsArr = sec?.optJSONArray("flags")
                    val flags = buildList {
                        if (flagsArr != null) {
                            for (fIdx in 0 until flagsArr.length()) {
                                flagsArr.optString(fIdx).takeIf { it.isNotBlank() }?.let { add(humanizeFlag(it)) }
                            }
                        }
                    }
                    add(
                        TailBriefWatchlistEntry(
                            watchlistId = obj.optString("id"),
                            address = obj.optString("address"),
                            symbol = obj.optString("symbol"),
                            name = obj.optString("name"),
                            note = obj.optString("note").takeIf { it.isNotBlank() && it != "null" },
                            priceUsd = obj.optDouble("priceUsd").takeIf { !it.isNaN() && it > 0.0 },
                            alertsCount = obj.optInt("alerts", 0),
                            securityScore = sec?.optDouble("score")?.takeIf { !it.isNaN() },
                            securityVerdict = sec?.optString("verdict")?.takeIf { it.isNotBlank() && it != "null" },
                            securityOneLine = sec?.optString("oneLine")?.takeIf { it.isNotBlank() && it != "null" },
                            riskFlags = flags,
                        )
                    )
                }
            }
        }

    suspend fun addToBackendWatchlist(
        mintAddress: String?,
        symbol: String,
        name: String,
        note: String? = null,
    ): TailBriefWatchlistEntry? = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext null
        val payload = JSONObject().apply {
            put("network", "solana")
            if (!mintAddress.isNullOrBlank()) put("address", mintAddress)
            if (symbol.isNotBlank()) put("symbol", symbol)
            if (name.isNotBlank()) put("name", name)
            if (!note.isNullOrBlank()) put("note", note)
        }
        val resp = JSONObject(executePost("$BASE_URL/watchlist", payload.toString(), requiresAuth = true))
        val item = resp.optJSONObject("item") ?: return@withContext null
        TailBriefWatchlistEntry(
            watchlistId = item.optString("id"),
            address = item.optString("address", mintAddress.orEmpty()),
            symbol = item.optString("symbol", symbol),
            name = item.optString("name", name),
            note = item.optString("note").takeIf { it.isNotBlank() && it != "null" } ?: note,
            priceUsd = null,
            alertsCount = 0,
        )
    }

    suspend fun updateBackendWatchlistNote(
        watchlistId: String,
        note: String,
    ): TailBriefWatchlistEntry? = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext null
        val payload = JSONObject().apply {
            put("note", note)
        }
        val resp = JSONObject(executePatch("$BASE_URL/watchlist/$watchlistId", payload.toString(), requiresAuth = true))
        TailBriefWatchlistEntry(
            watchlistId = resp.optString("id", watchlistId),
            address = resp.optString("address"),
            symbol = resp.optString("symbol"),
            name = resp.optString("name"),
            note = resp.optString("note").takeIf { it.isNotBlank() && it != "null" },
            priceUsd = null,
            alertsCount = 0,
        )
    }

    suspend fun removeFromBackendWatchlist(watchlistId: String): Boolean = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext false
        runCatching {
            executeDelete("$BASE_URL/watchlist/$watchlistId")
            true
        }.getOrDefault(false)
    }

    suspend fun createBackendAlert(
        mintAddress: String,
        type: String,
        threshold: Double? = null,
        symbol: String? = null,
        name: String? = null,
    ): TailBriefAlertRule? = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext null
        val deviceToken = prefs?.getString(KEY_DEVICE_TOKEN, null)
        val payload = JSONObject().apply {
            put("network", "solana")
            put("address", mintAddress)
            put("type", type)
            put("addToWatchlist", true)
            if (threshold != null) put("threshold", threshold)
            if (!symbol.isNullOrBlank()) put("symbol", symbol)
            if (!name.isNullOrBlank()) put("name", name)
            if (!deviceToken.isNullOrBlank()) put("deviceToken", deviceToken)
        }
        val resp = JSONObject(executePost("$BASE_URL/alerts", payload.toString(), requiresAuth = true))
        TailBriefAlertRule(
            id = resp.optString("id"),
            address = resp.optString("address", mintAddress),
            symbol = resp.optString("symbol", symbol.orEmpty()),
            name = resp.optString("name", name.orEmpty()),
            type = resp.optString("type", type),
            threshold = resp.optDouble("threshold").takeIf { !it.isNaN() },
            enabled = resp.optBoolean("enabled", true),
            lastTriggeredAt = resp.optString("lastTriggeredAt").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    suspend fun fetchBackendAlerts(): List<TailBriefAlertRule> = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext emptyList()
        val resp = JSONObject(executeGet("$BASE_URL/alerts", requiresAuth = true))
        val array = resp.optJSONArray("alerts") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    TailBriefAlertRule(
                        id = obj.optString("id"),
                        address = obj.optString("address"),
                        symbol = obj.optString("symbol"),
                        name = obj.optString("name"),
                        type = obj.optString("type"),
                        threshold = obj.optDouble("threshold").takeIf { !it.isNaN() },
                        enabled = obj.optBoolean("enabled", true),
                        lastTriggeredAt = obj.optString("lastTriggeredAt").takeIf { it.isNotBlank() && it != "null" },
                    )
                )
            }
        }
    }

    suspend fun deleteBackendAlert(alertId: String): Boolean = withContext(Dispatchers.IO) {
        ensureSession() ?: return@withContext false
        runCatching {
            executeDelete("$BASE_URL/alerts/$alertId")
            true
        }.getOrDefault(false)
    }

    suspend fun syncTrackedWallet(
        solanaAddress: String,
        label: String? = null,
    ): TailBriefWalletSyncResult? = withContext(Dispatchers.IO) {
        ensureSession(solanaAddress) ?: return@withContext null
        val deviceToken = prefs?.getString(KEY_DEVICE_TOKEN, null)
        val existingId = prefs?.getString("${KEY_WALLET_ID_PREFIX}$solanaAddress", null)

        val root = if (!existingId.isNullOrBlank()) {
            runCatching {
                JSONObject(executePost("$BASE_URL/wallets/$existingId/refresh", "{}", requiresAuth = true))
            }.getOrNull()
        } else {
            null
        } ?: run {
            val body = JSONObject().apply {
                put("network", "solana")
                put("address", solanaAddress)
                if (!label.isNullOrBlank()) put("label", label)
                if (!deviceToken.isNullOrBlank()) put("deviceToken", deviceToken)
            }
            val created = JSONObject(executePost("$BASE_URL/wallets", body.toString(), requiresAuth = true))
            val walletId = created.optJSONObject("wallet")?.optString("id").orEmpty()
            if (walletId.isNotBlank()) {
                prefs?.edit()?.putString("${KEY_WALLET_ID_PREFIX}$solanaAddress", walletId)?.apply()
            }
            created
        }

        val summary = root.optJSONObject("summary")
        val snapshot = root.optJSONObject("snapshot")
        val walletId = summary?.optString("id")?.ifBlank { null }
            ?: snapshot?.optString("walletId")
            ?: existingId.orEmpty()

        val tokensArr = snapshot?.optJSONArray("tokens") ?: JSONArray()
        val holdings = buildList {
            for (i in 0 until tokensArr.length()) {
                val t = tokensArr.getJSONObject(i)
                val mint = t.optString("address")
                val sym = t.optString("symbol").uppercase(Locale.US)
                val name = t.optString("name").ifBlank { sym }
                val price = t.optDouble("priceUsd", 0.0)
                val bal = t.optDouble("balance", 0.0)
                val h24 = t.optDouble("h24Pct", 0.0)
                val id = MarketRepository.idForMint(mint) ?: mint
                add(
                    TokenMarketInfo(
                        id = id,
                        name = name,
                        symbol = sym,
                        solanaMint = mint,
                        priceUsd = price,
                        change24hPct = h24,
                        holdingsAmount = bal,
                        chartData = MarketRepository.generateFallbackSeriesMap(price, 0.04, (i + 1).toDouble()),
                    )
                )
            }
        }

        val tradesArr = snapshot?.optJSONArray("recentTrades") ?: JSONArray()
        val receipts = buildList {
            for (i in 0 until min(12, tradesArr.length())) {
                val tr = tradesArr.getJSONObject(i)
                val vol = tr.optDouble("volumeUsd", 0.0)
                val txHash = tr.optString("txHash")
                add(
                    TradeReceipt(
                        id = "tb_${txHash.take(12)}_$i",
                        timestampIso = tr.optString("timestamp").take(16).replace("T", " "),
                        pairLabel = "${tr.optString("fromToken").take(4)} / ${tr.optString("toToken").take(4)}",
                        side = tr.optString("kind", "SWAP").uppercase(Locale.US),
                        amountToken = 1.0,
                        symbol = "SOL",
                        priceUsd = vol,
                        totalUsd = vol,
                        realizedPnlUsd = 0.0,
                        unrealizedPnlUsd = 0.0,
                        txSignature = txHash,
                    )
                )
            }
        }

        val biggestMove = summary?.optJSONObject("biggestMove")
        TailBriefWalletSyncResult(
            walletId = walletId,
            totalValueUsd = summary?.optDouble("totalValueUsd", 0.0)?.takeIf { !it.isNaN() } ?: 0.0,
            change24hUsd = summary?.optDouble("change24hUsd", 0.0)?.takeIf { !it.isNaN() } ?: 0.0,
            change24hPct = summary?.optDouble("change24hPct", 0.0)?.takeIf { !it.isNaN() } ?: 0.0,
            realizedPnlUsd = summary?.optDouble("realizedPnlUsd", 0.0)?.takeIf { !it.isNaN() } ?: 0.0,
            unrealizedPnlUsd = summary?.optDouble("unrealizedPnlUsd", 0.0)?.takeIf { !it.isNaN() } ?: 0.0,
            holdings = holdings,
            recentReceipts = receipts,
            biggestMoveSymbol = biggestMove?.optString("symbol"),
            biggestMovePct = biggestMove?.optDouble("change24hPct")?.takeIf { !it.isNaN() },
        )
    }

    suspend fun fetchWidgetSnapshot(fallback: CrypinWidgetSnapshot): CrypinWidgetSnapshot =
        withContext(Dispatchers.IO) {
            val solQuote = runCatching {
                fetchExitQuote(
                    mintAddress = MarketRepository.knownSolanaMints()["solana"]
                        ?: "So11111111111111111111111111111111111111112",
                    amountUsd = 1000.0,
                )
            }.getOrNull()

            val widgetJson = runCatching {
                ensureSession() ?: return@runCatching null
                val deviceToken = prefs?.getString(KEY_DEVICE_TOKEN, null)
                val url = BASE_URL.toHttpUrl().newBuilder()
                    .addPathSegments("widget")
                    .apply {
                        if (!deviceToken.isNullOrBlank()) {
                            addQueryParameter("deviceToken", deviceToken)
                        }
                    }
                    .build()
                    .toString()
                JSONObject(executeGet(url, requiresAuth = true))
            }.getOrNull()

            val nowLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            val totalVal = widgetJson?.optDouble("totalValueUsd")?.takeIf { !it.isNaN() && it > 0.0 }
                ?: fallback.portfolioTotalUsd
            val chgUsd = widgetJson?.optDouble("change24hUsd")?.takeIf { !it.isNaN() }
            val chgPct = widgetJson?.optDouble("change24hPct")?.takeIf { !it.isNaN() }
            val pnlLabel = if (chgUsd != null && chgPct != null) {
                String.format(Locale.US, "%+.2f (%+.2f%%)", chgUsd, chgPct)
            } else {
                fallback.pnlLabel
            }

            val biggestMove = widgetJson?.optJSONObject("biggestMove")
            val watchedSym = biggestMove?.optString("symbol")?.ifBlank { null }
                ?: solQuote?.symbol
                ?: fallback.watchedSymbol
            val watchedPrice = solQuote?.priceUsd?.takeIf { it > 0.0 } ?: fallback.watchedPriceUsd
            val watchedChange = biggestMove?.optDouble("change24hPct")?.takeIf { !it.isNaN() }
                ?: fallback.watchedChangePct

            fallback.copy(
                portfolioTotalUsd = totalVal,
                pnlLabel = pnlLabel,
                watchedSymbol = watchedSym,
                watchedPriceUsd = watchedPrice,
                watchedChangePct = watchedChange,
                largestExitCostPct = solQuote?.priceImpactPct?.takeIf { it > 0.0 } ?: fallback.largestExitCostPct,
                updatedAtLabel = nowLabel,
            )
        }

    suspend fun fetchLiveRwaItems(current: List<RwaDivergenceItem>): List<RwaDivergenceItem> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                current.map { item ->
                    async {
                        val mint = MarketRepository.knownSolanaMints()[item.coinGeckoId]
                        val searchHitDeferred = async {
                            runCatching {
                                searchBackendCoins(item.symbol, limit = 4).firstOrNull {
                                    it.symbol.equals(item.symbol, ignoreCase = true) ||
                                        it.id.equals(item.coinGeckoId, ignoreCase = true)
                                }
                            }.getOrNull()
                        }
                        val quoteDeferred = async {
                            if (mint != null) {
                                runCatching { fetchExitQuote(mint, amountUsd = 1000.0) }.getOrNull()
                            } else null
                        }
                        val searchHit = searchHitDeferred.await()
                        val quote = quoteDeferred.await()

                        val liveRef = searchHit?.priceUsd?.takeIf { it > 0.0 }
                            ?: quote?.priceUsd?.takeIf { it > 0.0 }
                        if (liveRef != null) {
                            val onchain = quote?.priceUsd?.takeIf { it > 0.0 }
                                ?: (liveRef * (1.0 + item.spreadPct / 100.0))
                            val spreadPct = if (liveRef > 0.0) ((onchain - liveRef) / liveRef) * 100.0 else item.spreadPct
                            item.copy(
                                referencePriceUsd = liveRef,
                                onchainPriceUsd = onchain,
                                spreadPct = spreadPct,
                                poolLiquidityUsd = max(item.poolLiquidityUsd, quote?.reserveUsd ?: 0.0),
                            )
                        } else {
                            item
                        }
                    }
                }.awaitAll()
            }
        }

    suspend fun fetchSmartMoneySignals(tokens: List<TokenMarketInfo>): List<SmartMoneySignal> =
        withContext(Dispatchers.IO) {
            val baseSignals = MarketRepository.initialSmartMoneySignals()
            val movers = tokens.sortedByDescending { abs(it.change24hPct) }.take(3)
            if (movers.isEmpty()) return@withContext baseSignals
            movers.mapIndexed { idx, token ->
                val template = baseSignals.getOrNull(idx) ?: baseSignals.first()
                template.copy(
                    id = "sm_live_${token.id}",
                    tokenId = token.id,
                    symbol = token.symbol,
                    action = if (token.change24hPct >= 0) "BUY" else "SELL",
                    amountUsd = max(25_000.0, min(480_000.0, token.volume24hUsd * 0.0002)),
                    realizedPnlPct = abs(token.change24hPct) * 3.4 + 6.5,
                )
            }
        }

    fun buildDerivedPools(
        symbol: String,
        totalLiquidityUsd: Double,
        volume24hUsd: Double,
        sellUsd: Double,
    ): List<LiquidityPoolQuote> {
        val baseLiq = max(45_000.0, totalLiquidityUsd)
        val baseVol = max(120_000.0, volume24hUsd)
        val rayLiq = baseLiq * 0.48
        val orcaLiq = baseLiq * 0.34
        val meteoraLiq = baseLiq * 0.18
        val list = listOf(
            LiquidityPoolQuote(
                poolName = "$symbol / USDC",
                dexName = "Raydium CLMM",
                poolAddress = "58oQChx4yWmvKdwLLZzBi4ChoCc2fqCUWBkwMihLYQo2",
                liquidityUsd = rayLiq,
                volume24hUsd = baseVol * 0.50,
                feePct = 0.25,
                estimatedSlippagePct = estimateSlippagePct(sellUsd, rayLiq),
                estimatedExitMinutes = estimateExitMinutes(sellUsd, baseVol * 0.50),
                isRecommended = true,
            ),
            LiquidityPoolQuote(
                poolName = "$symbol / SOL",
                dexName = "Orca Whirlpool",
                poolAddress = "HJPjoWUrhoZzkNfRpHuieeFk9WcZWjwy6PBjZ81ngndJ",
                liquidityUsd = orcaLiq,
                volume24hUsd = baseVol * 0.32,
                feePct = 0.20,
                estimatedSlippagePct = estimateSlippagePct(sellUsd, orcaLiq),
                estimatedExitMinutes = estimateExitMinutes(sellUsd, baseVol * 0.32),
                isRecommended = false,
            ),
            LiquidityPoolQuote(
                poolName = "$symbol / USDC",
                dexName = "Meteora DLMM",
                poolAddress = "BVRbyLjhJU2c5W4pY4L3o28j7e8T1qA8s9F2kL6vM9xN",
                liquidityUsd = meteoraLiq,
                volume24hUsd = baseVol * 0.18,
                feePct = 0.10,
                estimatedSlippagePct = estimateSlippagePct(sellUsd, meteoraLiq),
                estimatedExitMinutes = estimateExitMinutes(sellUsd, baseVol * 0.18),
                isRecommended = false,
            ),
        )
        val bestIdx = list.indices.minByOrNull { list[it].estimatedSlippagePct } ?: 0
        return list.mapIndexed { idx, pool -> pool.copy(isRecommended = idx == bestIdx) }
    }

    private suspend fun fetchTokenByMint(
        mint: String,
        existing: TokenMarketInfo?,
    ): TokenMarketInfo? {
        val entry = MarketRepository.CatalogEntry(
            id = existing?.id ?: mint,
            name = existing?.name ?: "Solana Token",
            symbol = existing?.symbol ?: mint.take(4).uppercase(Locale.US),
            solanaMint = mint,
            seedPriceUsd = existing?.priceUsd ?: 0.0,
        )
        return fetchCatalogTokenInfo(entry, rank = existing?.marketCapRank, existing = existing)
    }

    private suspend fun fetchCatalogTokenInfo(
        entry: MarketRepository.CatalogEntry,
        rank: Int?,
        existing: TokenMarketInfo?,
        includeSecurity: Boolean = true,
    ): TokenMarketInfo? = coroutineScope {
        val secDeferred = if (includeSecurity) {
            async {
                runCatching {
                    val secUrl = "$BASE_URL/token/${entry.solanaMint}/security?network=solana"
                    JSONObject(executeGet(secUrl, requiresAuth = false))
                }.getOrNull()
            }
        } else null

        val quoteDeferred = async {
            runCatching {
                fetchExitQuote(entry.solanaMint, amountUsd = 1000.0)
            }.getOrNull()
        }

        val spotDeferred = async {
            if (entry.symbol.length >= 2) {
                runCatching {
                    searchBackendCoins(entry.symbol, limit = 6).firstOrNull { coin ->
                        coin.id.equals(entry.id, ignoreCase = true) ||
                            (coin.symbol.equals(entry.symbol, ignoreCase = true) && (coin.marketCapRank ?: 9999) < 500)
                    }
                }.getOrNull()
            } else null
        }

        val secResult = secDeferred?.await()
        val quoteResult = quoteDeferred.await()
        val spotResult = spotDeferred.await()

        if (secResult == null && quoteResult == null && spotResult == null) {
            return@coroutineScope existing
        }

        val price = spotResult?.priceUsd?.takeIf { it > 0.0 }
            ?: quoteResult?.priceUsd?.takeIf { it > 0.0 }
            ?: existing?.priceUsd
            ?: entry.seedPriceUsd
        val liqUsd = secResult?.optDouble("liquidityUsd")?.takeIf { !it.isNaN() && it > 0.0 }
            ?: quoteResult?.reserveUsd?.takeIf { it > 0.0 }
            ?: existing?.volume24hUsd
            ?: 250_000.0
        val rawName = spotResult?.name?.takeIf { it.isNotBlank() }
            ?: entry.name.takeIf { entry.symbol in setOf("BTC", "ETH", "SOL", "USDC", "USDT") }
            ?: secResult?.optString("name")?.takeIf { it.isNotBlank() && it != "null" }
            ?: quoteResult?.name?.takeIf { it.isNotBlank() }
            ?: entry.name
        val rawSymbol = spotResult?.symbol?.takeIf { it.isNotBlank() }
            ?: entry.symbol.takeIf { entry.symbol in setOf("BTC", "ETH", "SOL", "USDC", "USDT") }
            ?: secResult?.optString("symbol")?.takeIf { it.isNotBlank() && it != "null" }
            ?: quoteResult?.symbol?.takeIf { it.isNotBlank() }
            ?: entry.symbol
        val imageUrl = spotResult?.imageUrl?.takeIf { it.isNotBlank() }
            ?: secResult?.optString("image")?.takeIf { it.isNotBlank() && it != "null" }
            ?: existing?.imageUrl
        val oneLine = secResult?.optString("oneLine")?.takeIf { it.isNotBlank() && it != "null" }
        val deepest = secResult?.optJSONObject("deepestPool")?.optString("name")
            ?: quoteResult?.poolName?.takeIf { it.isNotBlank() }
        val description = buildString {
            if (!oneLine.isNullOrBlank()) append(oneLine)
            if (!deepest.isNullOrBlank()) {
                if (isNotEmpty()) append(" • ")
                append("Deepest Solana pool: $deepest")
            }
            if (isEmpty() && !existing?.description.isNullOrBlank()) {
                append(existing?.description)
            }
        }

        val seriesMap = if (price > 0.0) {
            MarketRepository.generateFallbackSeriesMap(
                basePrice = price,
                volatility = if (entry.symbol == "USDC" || entry.symbol == "USDT") 0.002 else 0.055,
                seedOffset = abs(entry.id.hashCode() % 17).toDouble() + 1.0,
            )
        } else {
            existing?.chartData ?: emptyMap()
        }

        val liveChangePct = spotResult?.change24hPct
            ?: existing?.change24hPct
            ?: entry.seedChangePct
        val liveMarketCap = spotResult?.marketCapUsd?.takeIf { it > 0.0 }
            ?: existing?.marketCapUsd?.takeIf { it > 0.0 }
            ?: (liqUsd * 12.0)

        TokenMarketInfo(
            id = entry.id,
            name = rawName,
            symbol = rawSymbol.uppercase(Locale.US),
            imageUrl = imageUrl,
            solanaMint = entry.solanaMint,
            marketCapRank = spotResult?.marketCapRank ?: rank ?: existing?.marketCapRank,
            priceUsd = price,
            change24hPct = liveChangePct,
            holdingsAmount = existing?.holdingsAmount ?: 0.0,
            description = description,
            marketCapUsd = liveMarketCap,
            volume24hUsd = existing?.volume24hUsd?.takeIf { it > 0.0 } ?: (liqUsd * 0.65),
            circulatingSupply = existing?.circulatingSupply,
            totalSupply = existing?.totalSupply,
            maxSupply = existing?.maxSupply,
            high24hUsd = max(price * 1.035, existing?.high24hUsd ?: price),
            low24hUsd = min(price * 0.965, existing?.low24hUsd ?: price),
            athUsd = existing?.athUsd ?: (price * 1.45),
            athChangePct = existing?.athChangePct ?: -24.0,
            atlUsd = existing?.atlUsd ?: (price * 0.18),
            fdvUsd = existing?.fdvUsd ?: max(liveMarketCap, liqUsd * 14.0),
            isWatchlisted = existing?.isWatchlisted ?: false,
            chartData = seriesMap,
            ohlcData = seriesMap,
            timeframeChanges = existing?.timeframeChanges ?: emptyMap(),
        )
    }

    private fun estimateSlippagePct(orderUsd: Double, poolLiquidityUsd: Double): Double {
        if (orderUsd <= 0.0 || poolLiquidityUsd <= 0.0) return 0.05
        return ((orderUsd / (poolLiquidityUsd * 0.5)) * 100.0).coerceIn(0.03, 35.0)
    }

    private fun estimateExitMinutes(orderUsd: Double, volume24hUsd: Double): Double {
        if (orderUsd <= 0.0 || volume24hUsd <= 0.0) return 0.5
        val volumePerMinute = volume24hUsd / 1440.0
        return (orderUsd / max(1.0, volumePerMinute * 0.08)).coerceIn(0.2, 180.0)
    }

    private fun humanizeFlag(flag: String): String = when (flag) {
        "mint_authority_active" -> "Mint authority active — supply can be inflated"
        "freeze_authority_active" -> "Freeze authority active — accounts can be frozen"
        "top10_concentration_high" -> "High concentration among top-10 holders"
        "low_liquidity" -> "Thin pool liquidity increases exit slippage"
        "developer_holding_high" -> "Elevated developer wallet allocation"
        else -> flag.replace('_', ' ').replaceFirstChar { it.uppercase() }
    }

    private fun executeGet(url: String, requiresAuth: Boolean): String {
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
        if (requiresAuth) {
            prefs?.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }?.let { key ->
                builder.header("Authorization", "Bearer $key")
            }
        }
        return executeCall(builder.build(), requiresAuth)
    }

    private fun executePost(url: String, jsonBody: String, requiresAuth: Boolean): String {
        val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
        val builder = Request.Builder()
            .url(url)
            .post(body)
            .header("Accept", "application/json")
        if (requiresAuth) {
            prefs?.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }?.let { key ->
                builder.header("Authorization", "Bearer $key")
            }
        }
        return executeCall(builder.build(), requiresAuth)
    }

    private fun executePatch(url: String, jsonBody: String, requiresAuth: Boolean): String {
        val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
        val builder = Request.Builder()
            .url(url)
            .patch(body)
            .header("Accept", "application/json")
        if (requiresAuth) {
            prefs?.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }?.let { key ->
                builder.header("Authorization", "Bearer $key")
            }
        }
        return executeCall(builder.build(), requiresAuth)
    }

    private fun executeDelete(url: String): String {
        val builder = Request.Builder()
            .url(url)
            .delete()
            .header("Accept", "application/json")
        prefs?.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }?.let { key ->
            builder.header("Authorization", "Bearer $key")
        }
        return executeCall(builder.build(), requiresAuth = true)
    }

    private fun executeCall(request: Request, requiresAuth: Boolean): String {
        val isGet = request.method.equals("GET", ignoreCase = true)
        val maxAttempts = if (isGet) 3 else 1
        var lastError: IOException? = null
        for (attempt in 1..maxAttempts) {
            try {
                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (response.code == 401 && requiresAuth) {
                        prefs?.edit()?.remove(KEY_API_KEY)?.apply()
                    }
                    if (!response.isSuccessful) {
                        val msg = runCatching {
                            JSONObject(rawBody).optString("message").ifBlank { rawBody }
                        }.getOrDefault(rawBody)
                        val err = IOException("Backend HTTP ${response.code}: ${msg.take(140)}")
                        if (isGet && attempt < maxAttempts && response.code in setOf(429, 502, 503, 504)) {
                            lastError = err
                        } else {
                            throw err
                        }
                    } else {
                        return rawBody
                    }
                }
            } catch (e: IOException) {
                lastError = e
                if (attempt >= maxAttempts) throw e
            }
            if (attempt < maxAttempts) {
                Thread.sleep(300L * attempt)
            }
        }
        throw lastError ?: IOException("Network request failed")
    }

    companion object {
        const val BASE_URL = "https://tail-brief-api.vercel.app"
        const val DEFAULT_ATTRIBUTION = "Data by CoinGecko API"
        const val ATTRIBUTION_URL = "https://www.coingecko.com/en/api"

        private const val PREFS_NAME = "crypin_tail_brief_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_API_HOST = "api_host"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_DEVICE_TOKEN = "device_token"
        private const val KEY_WALLET_ID_PREFIX = "wallet_id_"

        private val BASE58_MINT_REGEX = Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$")
    }
}
