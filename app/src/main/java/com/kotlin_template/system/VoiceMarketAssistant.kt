package com.kotlin_template.system

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.ui.components.formatUsd
import java.util.Locale
import kotlin.math.abs

class VoiceMarketAssistant(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null

    init {
        tts = TextToSpeech(appContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            isReady = true
            pendingText?.let { text ->
                pendingText = null
                speak(text)
            }
        }
    }

    fun speak(text: String) {
        if (!isReady) {
            pendingText = text
            return
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "crypin_voice_${System.currentTimeMillis()}")
    }

    fun buildMarketSpeechSummary(
        query: String,
        tokens: List<TokenMarketInfo>,
        rwaItems: List<RwaDivergenceItem>,
        portfolioUsd: Double,
    ): String {
        val q = query.trim().lowercase(Locale.US)
        if (q.contains("portfolio") || q.contains("balance")) {
            return "Your Crypin portfolio balance is ${formatUsd(portfolioUsd)}."
        }
        if (q.contains("rwa") || q.contains("apple") || q.contains("stock") || q.contains("spread")) {
            val topRwa = rwaItems.maxByOrNull { abs(it.spreadPct) }
            if (topRwa != null) {
                val side = if (topRwa.isDiscount) "discount" else "premium"
                return String.format(
                    Locale.US,
                    "%s is trading on Solana at %s, a %.2f percent %s to reference price %s.",
                    topRwa.symbol,
                    formatUsd(topRwa.onchainPriceUsd),
                    abs(topRwa.spreadPct),
                    side,
                    formatUsd(topRwa.referencePriceUsd),
                )
            }
        }

        val matched = tokens.firstOrNull {
            q.contains(it.symbol.lowercase(Locale.US)) || q.contains(it.name.lowercase(Locale.US))
        } ?: tokens.firstOrNull { it.id == "solana" } ?: tokens.firstOrNull()

        return if (matched != null) {
            val direction = if (matched.change24hPct >= 0) "up" else "down"
            String.format(
                Locale.US,
                "%s is trading at %s, %s %.2f percent over the last 24 hours.",
                matched.name,
                formatUsd(matched.priceUsd),
                direction,
                abs(matched.change24hPct),
            )
        } else {
            "Crypin live markets are syncing."
        }
    }

    fun createSpeechRecognizerIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask Crypin: e.g. \"What's SOL doing?\"")
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
