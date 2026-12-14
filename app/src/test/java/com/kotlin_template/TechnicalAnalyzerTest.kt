package com.kotlin_template

import com.kotlin_template.data.TechnicalAnalyzer
import com.kotlin_template.model.PricePoint
import com.kotlin_template.model.TechnicalSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TechnicalAnalyzerTest {

    @Test
    fun uptrendPointsProduceBullishTechnicalSignals() {
        val points = List(26) { idx ->
            val price = 100.0 + idx * 2.5
            PricePoint(
                open = price - 1.0,
                high = price + 1.2,
                low = price - 1.5,
                close = price,
                volume = 0.6f,
                timeLabel = "$idx",
            )
        }

        val summary = TechnicalAnalyzer.analyze(points, currentPrice = points.last().close)
        assertEquals(6, summary.rows.size)
        assertTrue(summary.rsi14 > 65.0)
        assertTrue(summary.macd > 0.0)
        assertTrue(
            summary.overallSignal == TechnicalSignal.BUY ||
                summary.overallSignal == TechnicalSignal.STRONG_BUY
        )
        assertTrue(summary.resistanceLevel > summary.supportLevel)
    }

    @Test
    fun downtrendPointsProduceBearishTechnicalSignals() {
        val points = List(26) { idx ->
            val price = 200.0 - idx * 3.0
            PricePoint(
                open = price + 1.0,
                high = price + 1.5,
                low = price - 1.2,
                close = price,
                volume = 0.5f,
                timeLabel = "$idx",
            )
        }

        val summary = TechnicalAnalyzer.analyze(points, currentPrice = points.last().close)
        assertTrue(summary.rsi14 < 35.0)
        assertTrue(summary.macd < 0.0)
        assertTrue(
            summary.overallSignal == TechnicalSignal.SELL ||
                summary.overallSignal == TechnicalSignal.STRONG_SELL
        )
    }
}
