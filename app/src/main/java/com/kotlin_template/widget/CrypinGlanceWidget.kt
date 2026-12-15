package com.kotlin_template.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.kotlin_template.MainActivity
import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.ui.components.formatUsd
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

data class CrypinWidgetSnapshot(
    val portfolioTotalUsd: Double,
    val pnlLabel: String,
    val watchedSymbol: String,
    val watchedPriceUsd: Double,
    val watchedChangePct: Double,
    val largestPositionSymbol: String,
    val largestExitCostPct: Double,
    val rwaSpreadLabel: String,
    val updatedAtLabel: String,
    val armedAlertsCount: Int = 0,
    val watchlistCount: Int = 0,
    val latestAlertSummary: String? = null,
)

object CrypinWidgetStore {
    private const val PREFS_NAME = "crypin_widget_prefs"
    private const val KEY_PORTFOLIO = "portfolio_usd"
    private const val KEY_PNL = "pnl_label"
    private const val KEY_WATCHED_SYM = "watched_sym"
    private const val KEY_WATCHED_PRICE = "watched_price"
    private const val KEY_WATCHED_CHANGE = "watched_change"
    private const val KEY_EXIT_SYM = "exit_sym"
    private const val KEY_EXIT_COST = "exit_cost"
    private const val KEY_RWA_SPREAD = "rwa_spread"
    private const val KEY_UPDATED = "updated_at"
    private const val KEY_ALERTS_COUNT = "armed_alerts_count"
    private const val KEY_WATCHLIST_COUNT = "watchlist_count"
    private const val KEY_LATEST_ALERT = "latest_alert_summary"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSnapshot(context: Context, snapshot: CrypinWidgetSnapshot) {
        prefs(context).edit()
            .putString(KEY_PORTFOLIO, snapshot.portfolioTotalUsd.toString())
            .putString(KEY_PNL, snapshot.pnlLabel)
            .putString(KEY_WATCHED_SYM, snapshot.watchedSymbol)
            .putString(KEY_WATCHED_PRICE, snapshot.watchedPriceUsd.toString())
            .putString(KEY_WATCHED_CHANGE, snapshot.watchedChangePct.toString())
            .putString(KEY_EXIT_SYM, snapshot.largestPositionSymbol)
            .putString(KEY_EXIT_COST, snapshot.largestExitCostPct.toString())
            .putString(KEY_RWA_SPREAD, snapshot.rwaSpreadLabel)
            .putString(KEY_UPDATED, snapshot.updatedAtLabel)
            .putInt(KEY_ALERTS_COUNT, snapshot.armedAlertsCount)
            .putInt(KEY_WATCHLIST_COUNT, snapshot.watchlistCount)
            .putString(KEY_LATEST_ALERT, snapshot.latestAlertSummary)
            .apply()
    }

    fun readSnapshot(context: Context): CrypinWidgetSnapshot {
        val p = prefs(context)
        return CrypinWidgetSnapshot(
            portfolioTotalUsd = p.getString(KEY_PORTFOLIO, null)?.toDoubleOrNull() ?: 25540.23,
            pnlLabel = p.getString(KEY_PNL, null) ?: "+$214.67 (+1.74%)",
            watchedSymbol = p.getString(KEY_WATCHED_SYM, null) ?: "SOL",
            watchedPriceUsd = p.getString(KEY_WATCHED_PRICE, null)?.toDoubleOrNull() ?: 205.56,
            watchedChangePct = p.getString(KEY_WATCHED_CHANGE, null)?.toDoubleOrNull() ?: 3.35,
            largestPositionSymbol = p.getString(KEY_EXIT_SYM, null) ?: "BTC",
            largestExitCostPct = p.getString(KEY_EXIT_COST, null)?.toDoubleOrNull() ?: 0.14,
            rwaSpreadLabel = p.getString(KEY_RWA_SPREAD, null) ?: "AAPLx -1.55% disc.",
            updatedAtLabel = p.getString(KEY_UPDATED, null) ?: "Live",
            armedAlertsCount = p.getInt(KEY_ALERTS_COUNT, 0),
            watchlistCount = p.getInt(KEY_WATCHLIST_COUNT, 3),
            latestAlertSummary = p.getString(KEY_LATEST_ALERT, null),
        )
    }

    fun requestPinHomeWidget(context: Context): Boolean {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, CrypinGlanceWidgetReceiver::class.java)
        return if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        } else {
            false
        }
    }
}

class CrypinGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = CrypinWidgetStore.readSnapshot(context)
        provideContent {
            CrypinGlanceContent(snapshot = snapshot)
        }
    }
}

@Composable
private fun CrypinGlanceContent(snapshot: CrypinWidgetSnapshot) {
    val bg = ColorProvider(Color(0xFF0E1311))
    val cardBg = ColorProvider(Color(0xFF17201C))
    val emerald = ColorProvider(Color(0xFF22E584))
    val white = ColorProvider(Color.White)
    val muted = ColorProvider(Color(0xFF96A39D))
    val coral = ColorProvider(Color(0xFFE55B5B))

    val changeColor = if (snapshot.watchedChangePct >= 0) emerald else coral
    val changeArrow = if (snapshot.watchedChangePct >= 0) "↗" else "↘"
    val alertPillText = snapshot.latestAlertSummary?.takeIf { it.isNotBlank() }?.let { "🔔 $it" }
        ?: "🔔 ${snapshot.armedAlertsCount} alerts armed · ${snapshot.watchlistCount} watched"
    val alertPillColor = if (!snapshot.latestAlertSummary.isNullOrBlank()) emerald else muted

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .cornerRadius(22.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Crypin Portfolio",
                        style = TextStyle(color = muted, fontSize = 11.sp),
                    )
                    Text(
                        text = formatUsd(snapshot.portfolioTotalUsd),
                        style = TextStyle(color = white, fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .clickable(actionRunCallback<RefreshWidgetAction>()),
                ) {
                    Text(
                        text = "↻ ${snapshot.updatedAtLabel}",
                        style = TextStyle(color = emerald, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${snapshot.watchedSymbol} Spot",
                        style = TextStyle(color = muted, fontSize = 10.sp),
                    )
                    Text(
                        text = formatUsd(snapshot.watchedPriceUsd),
                        style = TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = String.format(Locale.US, "%s %.2f%%", changeArrow, abs(snapshot.watchedChangePct)),
                        style = TextStyle(color = changeColor, fontSize = 11.sp),
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${snapshot.largestPositionSymbol} Exit Cost",
                        style = TextStyle(color = muted, fontSize = 10.sp),
                    )
                    Text(
                        text = String.format(Locale.US, "~%.2f%% slip", snapshot.largestExitCostPct),
                        style = TextStyle(color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = snapshot.rwaSpreadLabel,
                        style = TextStyle(color = emerald, fontSize = 10.sp),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = alertPillText,
                    style = TextStyle(color = alertPillColor, fontSize = 10.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = TailBriefApiService.DEFAULT_ATTRIBUTION,
                style = TextStyle(color = muted, fontSize = 9.sp),
            )
        }
    }
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        withContext(Dispatchers.IO) {
            runCatching {
                val service = TailBriefApiService(context)
                val current = CrypinWidgetStore.readSnapshot(context)
                val updated = service.fetchWidgetSnapshot(current)
                val alertsCount = runCatching {
                    service.fetchBackendAlerts().count { it.enabled }
                }.getOrDefault(current.armedAlertsCount)
                val watchedCount = runCatching {
                    service.fetchBackendWatchlist("price").size
                }.getOrDefault(current.watchlistCount)
                CrypinWidgetStore.saveSnapshot(
                    context,
                    updated.copy(
                        armedAlertsCount = alertsCount,
                        watchlistCount = watchedCount,
                    ),
                )
            }
        }
        CrypinGlanceWidget().updateAll(context)
    }
}

class CrypinGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CrypinGlanceWidget()
}
