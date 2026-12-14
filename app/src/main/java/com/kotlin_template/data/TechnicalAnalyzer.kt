package com.kotlin_template.data

import com.kotlin_template.model.PricePoint
import com.kotlin_template.model.TechnicalAnalysisSummary
import com.kotlin_template.model.TechnicalIndicatorRow
import com.kotlin_template.model.TechnicalSignal
import com.kotlin_template.ui.components.formatUsd
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

object TechnicalAnalyzer {

    fun analyze(points: List<PricePoint>, currentPrice: Double): TechnicalAnalysisSummary {
        val closes = points.map { it.close }.ifEmpty { listOf(currentPrice) }
        val lastPrice = closes.lastOrNull() ?: currentPrice

        val rsi14 = computeRsi(closes, period = 14)
        val sma7 = computeSma(closes, period = 7)
        val sma20 = computeSma(closes, period = 20)
        val ema12 = computeEma(closes, period = 12)
        val ema26 = computeEma(closes, period = 26)
        val macd = ema12 - ema26
        val momentum10 = if (closes.size > 10 && closes[closes.size - 11] > 0.0) {
            ((lastPrice - closes[closes.size - 11]) / closes[closes.size - 11]) * 100.0
        } else {
            0.0
        }

        val support = points.minOfOrNull { it.low } ?: (lastPrice * 0.94)
        val resistance = points.maxOfOrNull { it.high } ?: (lastPrice * 1.06)
        val volatilityPct = computeVolatilityPct(closes)

        val rsiSignal = when {
            rsi14 <= 32.0 -> TechnicalSignal.BUY
            rsi14 >= 68.0 -> TechnicalSignal.SELL
            rsi14 > 54.0 -> TechnicalSignal.BUY
            rsi14 < 44.0 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }
        val sma7Signal = when {
            lastPrice > sma7 * 1.003 -> TechnicalSignal.BUY
            lastPrice < sma7 * 0.997 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }
        val sma20Signal = when {
            lastPrice > sma20 * 1.005 -> TechnicalSignal.BUY
            lastPrice < sma20 * 0.995 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }
        val emaSignal = when {
            ema12 > ema26 * 1.002 -> TechnicalSignal.BUY
            ema12 < ema26 * 0.998 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }
        val macdSignal = when {
            macd > lastPrice * 0.001 -> TechnicalSignal.BUY
            macd < -lastPrice * 0.001 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }
        val momSignal = when {
            momentum10 > 1.5 -> TechnicalSignal.BUY
            momentum10 < -1.5 -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }

        val rows = listOf(
            TechnicalIndicatorRow(
                name = "RSI",
                period = "14",
                value = String.format(Locale.US, "%.1f", rsi14),
                signal = rsiSignal,
            ),
            TechnicalIndicatorRow(
                name = "MACD",
                period = "12, 26",
                value = formatSignedPrice(macd),
                signal = macdSignal,
            ),
            TechnicalIndicatorRow(
                name = "SMA",
                period = "7",
                value = formatUsd(sma7),
                signal = sma7Signal,
            ),
            TechnicalIndicatorRow(
                name = "SMA",
                period = "20",
                value = formatUsd(sma20),
                signal = sma20Signal,
            ),
            TechnicalIndicatorRow(
                name = "EMA Cross",
                period = "12 / 26",
                value = "${formatUsd(ema12)} / ${formatUsd(ema26)}",
                signal = emaSignal,
            ),
            TechnicalIndicatorRow(
                name = "Momentum",
                period = "10",
                value = String.format(Locale.US, "%+.2f%%", momentum10),
                signal = momSignal,
            ),
        )

        val buyCount = rows.count { it.signal == TechnicalSignal.BUY || it.signal == TechnicalSignal.STRONG_BUY }
        val sellCount = rows.count { it.signal == TechnicalSignal.SELL || it.signal == TechnicalSignal.STRONG_SELL }
        val neutralCount = rows.count { it.signal == TechnicalSignal.NEUTRAL }

        val overall = when {
            buyCount >= sellCount + 3 -> TechnicalSignal.STRONG_BUY
            buyCount > sellCount -> TechnicalSignal.BUY
            sellCount >= buyCount + 3 -> TechnicalSignal.STRONG_SELL
            sellCount > buyCount -> TechnicalSignal.SELL
            else -> TechnicalSignal.NEUTRAL
        }

        return TechnicalAnalysisSummary(
            overallSignal = overall,
            buyCount = buyCount,
            neutralCount = neutralCount,
            sellCount = sellCount,
            rsi14 = rsi14,
            sma7 = sma7,
            sma20 = sma20,
            ema12 = ema12,
            ema26 = ema26,
            macd = macd,
            supportLevel = support,
            resistanceLevel = resistance,
            volatilityPct = volatilityPct,
            rows = rows,
        )
    }

    private fun computeRsi(closes: List<Double>, period: Int): Double {
        if (closes.size < 2) return 50.0
        val start = max(1, closes.size - period)
        var gainSum = 0.0
        var lossSum = 0.0
        for (i in start until closes.size) {
            val delta = closes[i] - closes[i - 1]
            if (delta >= 0) gainSum += delta else lossSum += abs(delta)
        }
        val count = (closes.size - start).coerceAtLeast(1)
        val avgGain = gainSum / count
        val avgLoss = lossSum / count
        if (avgLoss == 0.0) return if (avgGain == 0.0) 50.0 else 85.0
        val rs = avgGain / avgLoss
        return (100.0 - (100.0 / (1.0 + rs))).coerceIn(5.0, 95.0)
    }

    private fun computeSma(closes: List<Double>, period: Int): Double {
        val slice = closes.takeLast(period)
        return if (slice.isEmpty()) 0.0 else slice.sum() / slice.size
    }

    private fun computeEma(closes: List<Double>, period: Int): Double {
        if (closes.isEmpty()) return 0.0
        val k = 2.0 / (period + 1)
        var ema = closes.first()
        for (i in 1 until closes.size) {
            ema = closes[i] * k + ema * (1.0 - k)
        }
        return ema
    }

    private fun computeVolatilityPct(closes: List<Double>): Double {
        if (closes.size < 3) return 0.0
        val returns = (1 until closes.size).mapNotNull { idx ->
            val prev = closes[idx - 1]
            if (prev > 0.0) (closes[idx] - prev) / prev else null
        }
        if (returns.isEmpty()) return 0.0
        val mean = returns.average()
        val variance = returns.sumOf { (it - mean) * (it - mean) } / returns.size
        return sqrt(variance) * 100.0
    }

    private fun formatSignedPrice(value: Double): String {
        val sign = if (value >= 0) "+" else "-"
        return "$sign${formatUsd(abs(value))}"
    }
}
