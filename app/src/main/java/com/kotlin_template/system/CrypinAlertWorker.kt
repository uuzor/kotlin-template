package com.kotlin_template.system

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.data.TailBriefExitQuote
import com.kotlin_template.model.AlertRuleType
import com.kotlin_template.model.MarketRepository
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.model.TriggeredAlertEvent
import com.kotlin_template.widget.CrypinGlanceWidget
import com.kotlin_template.widget.CrypinWidgetStore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object CrypinAlertEvaluator {

    private const val PREFS_NAME = "crypin_alert_eval_prefs"
    private const val KEY_EVENTS_JSON = "triggered_events_json"
    private const val KEY_COOLDOWN_PREFIX = "cooldown_"
    private const val KEY_PREV_LIQ_PREFIX = "prev_liq_"
    private const val KEY_PREV_MINT_PREFIX = "prev_mint_"
    private const val KEY_PREV_FREEZE_PREFIX = "prev_freeze_"
    private const val BACKGROUND_COOLDOWN_MS = 30L * 60L * 1000L
    private const val FOREGROUND_FORCE_COOLDOWN_MS = 15_000L

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readTriggeredEvents(context: Context): List<TriggeredAlertEvent> {
        val raw = prefs(context).getString(KEY_EVENTS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        TriggeredAlertEvent(
                            id = o.optString("id"),
                            ruleId = o.optString("ruleId"),
                            symbol = o.optString("symbol"),
                            address = o.optString("address"),
                            ruleType = o.optString("ruleType"),
                            title = o.optString("title"),
                            detail = o.optString("detail"),
                            triggeredAtLabel = o.optString("triggeredAtLabel"),
                            timestampMs = o.optLong("timestampMs"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveTriggeredEvents(context: Context, events: List<TriggeredAlertEvent>) {
        val arr = JSONArray()
        events.take(30).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("ruleId", e.ruleId)
                    put("symbol", e.symbol)
                    put("address", e.address)
                    put("ruleType", e.ruleType)
                    put("title", e.title)
                    put("detail", e.detail)
                    put("triggeredAtLabel", e.triggeredAtLabel)
                    put("timestampMs", e.timestampMs)
                }
            )
        }
        prefs(context).edit().putString(KEY_EVENTS_JSON, arr.toString()).apply()
    }

    fun recordTriggeredEvent(context: Context, event: TriggeredAlertEvent): List<TriggeredAlertEvent> {
        val updated = (listOf(event) + readTriggeredEvents(context)).distinctBy { it.id }.take(30)
        saveTriggeredEvents(context, updated)
        return updated
    }

    suspend fun evaluateNow(
        context: Context,
        backend: TailBriefApiService,
        knownTokens: List<TokenMarketInfo>,
        rwaItems: List<RwaDivergenceItem>,
        forceCheck: Boolean = false,
    ): List<TriggeredAlertEvent> {
        val appContext = context.applicationContext
        val p = prefs(appContext)
        val cooldownMs = if (forceCheck) FOREGROUND_FORCE_COOLDOWN_MS else BACKGROUND_COOLDOWN_MS
        val nowMs = System.currentTimeMillis()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

        val rules = runCatching { backend.fetchBackendAlerts() }.getOrDefault(emptyList())
            .filter { it.enabled && it.address.isNotBlank() }

        val uniqueAddresses = rules.map { it.address }.distinct()
        val snapshotsByAddress: Map<String, Pair<TailBriefExitQuote?, TokenSecurityReport?>> = coroutineScope {
            uniqueAddresses.map { addr ->
                async {
                    val quoteDeferred = async {
                        runCatching { backend.fetchExitQuote(addr, amountUsd = 1000.0) }.getOrNull()
                    }
                    val secDeferred = async {
                        runCatching { backend.fetchOnchainTokenSecurity(addr, knownTokens) }.getOrNull()
                    }
                    addr to (quoteDeferred.await() to secDeferred.await())
                }
            }.awaitAll().toMap()
        }

        val newlyTriggered = mutableListOf<TriggeredAlertEvent>()

        for (rule in rules) {
            val lastFired = p.getLong("${KEY_COOLDOWN_PREFIX}${rule.id}", 0L)
            if (nowMs - lastFired < cooldownMs) continue

            val (quote, sec) = snapshotsByAddress[rule.address] ?: (null to null)
            val matchedToken = knownTokens.firstOrNull {
                it.solanaMint.equals(rule.address, ignoreCase = true) ||
                    it.symbol.equals(rule.symbol, ignoreCase = true)
            }
            val symbol = rule.symbol.ifBlank {
                sec?.symbol ?: quote?.symbol ?: matchedToken?.symbol ?: rule.address.take(4).uppercase(Locale.US)
            }
            val tokenId = sec?.tokenId
                ?: MarketRepository.idForMint(rule.address)
                ?: matchedToken?.id
                ?: rule.address

            val currentPrice = quote?.priceUsd?.takeIf { it > 0.0 }
                ?: sec?.priceUsd?.takeIf { it > 0.0 }
                ?: matchedToken?.priceUsd
                ?: 0.0
            val currentLiq = sec?.poolLiquidityUsd?.takeIf { it > 0.0 }
                ?: quote?.reserveUsd?.takeIf { it > 0.0 }
                ?: 0.0
            val top10Pct = sec?.top10HoldersPct ?: 0.0
            val mintAuth = sec?.mintAuthorityEnabled ?: false
            val freezeAuth = sec?.freezeAuthorityEnabled ?: false

            val prevLiqKey = "${KEY_PREV_LIQ_PREFIX}${rule.address}"
            val prevLiq = p.getString(prevLiqKey, null)?.toDoubleOrNull()
            val prevMintKey = "${KEY_PREV_MINT_PREFIX}${rule.address}"
            val hasPrevMint = p.contains(prevMintKey)
            val prevMint = p.getBoolean(prevMintKey, false)
            val prevFreezeKey = "${KEY_PREV_FREEZE_PREFIX}${rule.address}"
            val hasPrevFreeze = p.contains(prevFreezeKey)
            val prevFreeze = p.getBoolean(prevFreezeKey, false)

            var matchTitle: String? = null
            var matchDetail: String? = null

            when (AlertRuleType.fromApiType(rule.type)) {
                AlertRuleType.PRICE_ABOVE -> {
                    val threshold = rule.threshold
                    if (threshold != null && currentPrice > 0.0 && currentPrice >= threshold) {
                        matchTitle = "$symbol Price Above Target"
                        matchDetail = String.format(
                            Locale.US,
                            "%s reached $%.4f (target ≥ $%.4f)",
                            symbol,
                            currentPrice,
                            threshold,
                        )
                    }
                }
                AlertRuleType.PRICE_BELOW -> {
                    val threshold = rule.threshold
                    if (threshold != null && currentPrice > 0.0 && currentPrice <= threshold) {
                        matchTitle = "$symbol Price Below Target"
                        matchDetail = String.format(
                            Locale.US,
                            "%s fell to $%.4f (target ≤ $%.4f)",
                            symbol,
                            currentPrice,
                            threshold,
                        )
                    }
                }
                AlertRuleType.LIQUIDITY_BELOW_USD -> {
                    val threshold = rule.threshold
                    if (threshold != null && currentLiq > 0.0 && currentLiq <= threshold) {
                        matchTitle = "$symbol Pool Liquidity Alert"
                        matchDetail = String.format(
                            Locale.US,
                            "%s deepest pool liquidity dropped to $%,.0f (threshold $%,.0f)",
                            symbol,
                            currentLiq,
                            threshold,
                        )
                    }
                }
                AlertRuleType.LIQUIDITY_DROP_PCT -> {
                    val thresholdPct = rule.threshold ?: 20.0
                    if (prevLiq != null && prevLiq > 0.0 && currentLiq > 0.0) {
                        val dropPct = ((prevLiq - currentLiq) / prevLiq) * 100.0
                        if (dropPct >= thresholdPct) {
                            matchTitle = "$symbol Liquidity Drop"
                            matchDetail = String.format(
                                Locale.US,
                                "%s liquidity fell %.1f%% ($%,.0f → $%,.0f)",
                                symbol,
                                dropPct,
                                prevLiq,
                                currentLiq,
                            )
                        }
                    }
                }
                AlertRuleType.HOLDER_SHARE_ABOVE -> {
                    val thresholdPct = rule.threshold ?: 50.0
                    if (top10Pct > 0.0 && top10Pct >= thresholdPct) {
                        matchTitle = "$symbol Concentration Warning"
                        matchDetail = String.format(
                            Locale.US,
                            "Top 10 holders control %.1f%% of %s (limit %.0f%%)",
                            top10Pct,
                            symbol,
                            thresholdPct,
                        )
                    }
                }
                AlertRuleType.MINT_AUTHORITY_CHANGE -> {
                    if ((hasPrevMint && mintAuth != prevMint) || (!hasPrevMint && mintAuth)) {
                        matchTitle = "$symbol Mint Authority ${if (mintAuth) "Active" else "Revoked"}"
                        matchDetail = if (mintAuth) {
                            "$symbol mint authority is active — supply inflation risk detected."
                        } else {
                            "$symbol mint authority was revoked."
                        }
                    }
                }
                AlertRuleType.FREEZE_AUTHORITY_CHANGE -> {
                    if ((hasPrevFreeze && freezeAuth != prevFreeze) || (!hasPrevFreeze && freezeAuth)) {
                        matchTitle = "$symbol Freeze Authority ${if (freezeAuth) "Active" else "Revoked"}"
                        matchDetail = if (freezeAuth) {
                            "$symbol freeze authority is active — wallets can be frozen."
                        } else {
                            "$symbol freeze authority was revoked."
                        }
                    }
                }
            }

            // Persist latest observed baseline metrics for delta alerts
            p.edit().apply {
                if (currentLiq > 0.0) putString(prevLiqKey, currentLiq.toString())
                if (sec != null) {
                    putBoolean(prevMintKey, mintAuth)
                    putBoolean(prevFreezeKey, freezeAuth)
                }
            }.apply()

            if (matchTitle != null && matchDetail != null) {
                p.edit().putLong("${KEY_COOLDOWN_PREFIX}${rule.id}", nowMs).apply()
                val event = TriggeredAlertEvent(
                    id = "evt_${rule.id}_$nowMs",
                    ruleId = rule.id,
                    symbol = symbol,
                    address = rule.address,
                    ruleType = rule.type,
                    title = matchTitle,
                    detail = matchDetail,
                    triggeredAtLabel = timeFmt.format(Date(nowMs)),
                    timestampMs = nowMs,
                )
                newlyTriggered.add(event)
                recordTriggeredEvent(appContext, event)
                CrypinNotificationHelper.postAlertRuleTriggeredNotification(
                    context = appContext,
                    title = matchTitle,
                    body = matchDetail,
                    tokenId = tokenId,
                    tokenAddress = rule.address,
                    ruleId = rule.id,
                )
            }
        }

        // Also check armed RWA equity spread alerts
        for (item in rwaItems) {
            if (!item.isAlertArmed || !item.isAlertTriggered) continue
            val rwaKey = "rwa_${item.id}"
            val lastFired = p.getLong("${KEY_COOLDOWN_PREFIX}$rwaKey", 0L)
            if (nowMs - lastFired < cooldownMs) continue

            p.edit().putLong("${KEY_COOLDOWN_PREFIX}$rwaKey", nowMs).apply()
            val sideWord = if (item.isDiscount) "Discount" else "Premium"
            val title = "${item.symbol} $sideWord Triggered"
            val detail = String.format(
                Locale.US,
                "%s trading at %.2f%% %s vs $%.2f ref (onchain $%.2f)",
                item.symbol,
                abs(item.spreadPct),
                sideWord.lowercase(Locale.US),
                item.referencePriceUsd,
                item.onchainPriceUsd,
            )
            val event = TriggeredAlertEvent(
                id = "evt_${rwaKey}_$nowMs",
                ruleId = rwaKey,
                symbol = item.symbol,
                address = MarketRepository.knownSolanaMints()[item.coinGeckoId] ?: item.symbol,
                ruleType = "rwa_spread",
                title = title,
                detail = detail,
                triggeredAtLabel = timeFmt.format(Date(nowMs)),
                timestampMs = nowMs,
            )
            newlyTriggered.add(event)
            recordTriggeredEvent(appContext, event)
            CrypinNotificationHelper.postDivergenceAlert(appContext, item)
        }

        // Update home-screen widget snapshot with alert counts & latest trigger
        val currentSnapshot = CrypinWidgetStore.readSnapshot(appContext)
        val latestSummary = newlyTriggered.firstOrNull()?.let { "${it.symbol}: ${it.title}" }
            ?: currentSnapshot.latestAlertSummary
        val updatedSnapshot = currentSnapshot.copy(
            armedAlertsCount = rules.size + rwaItems.count { it.isAlertArmed },
            latestAlertSummary = latestSummary,
        )
        CrypinWidgetStore.saveSnapshot(appContext, updatedSnapshot)
        runCatching { CrypinGlanceWidget().updateAll(appContext) }

        return newlyTriggered
    }
}

class CrypinAlertWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val backend = TailBriefApiService(applicationContext)
        val initialTokens = MarketRepository.initialTokens()
        val liveRwa = runCatching {
            backend.fetchLiveRwaItems(MarketRepository.initialRwaItems())
        }.getOrDefault(MarketRepository.initialRwaItems())

        CrypinAlertEvaluator.evaluateNow(
            context = applicationContext,
            backend = backend,
            knownTokens = initialTokens,
            rwaItems = liveRwa,
            forceCheck = false,
        )

        runCatching {
            val current = CrypinWidgetStore.readSnapshot(applicationContext)
            val refreshed = backend.fetchWidgetSnapshot(current)
            val alertsCount = runCatching { backend.fetchBackendAlerts().count { it.enabled } }
                .getOrDefault(current.armedAlertsCount)
            val watchedCount = runCatching { backend.fetchBackendWatchlist("price").size }
                .getOrDefault(current.watchlistCount)
            CrypinWidgetStore.saveSnapshot(
                applicationContext,
                refreshed.copy(
                    armedAlertsCount = alertsCount,
                    watchlistCount = watchedCount,
                ),
            )
            CrypinGlanceWidget().updateAll(applicationContext)
        }

        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "crypin_periodic_alert_evaluator"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<CrypinAlertWorker>(
                15,
                TimeUnit.MINUTES,
            )
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
