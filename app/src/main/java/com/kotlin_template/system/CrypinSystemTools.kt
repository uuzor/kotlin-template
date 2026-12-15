package com.kotlin_template.system

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.kotlin_template.model.ClipboardBannerState
import com.kotlin_template.model.SmartMoneySignal
import com.kotlin_template.model.SolanaPayUriData
import com.kotlin_template.model.TokenSecurityReport
import com.kotlin_template.model.TradeReceipt
import com.kotlin_template.ui.components.formatCompactUsd
import com.kotlin_template.ui.components.formatUsd
import java.io.File
import java.util.Locale

object SolanaAddressParser {

    private val base58Regex = Regex("\\b[1-9A-HJ-NP-Za-km-z]{32,44}\\b")
    private val evmRegex = Regex("\\b0x[a-fA-F0-9]{40}\\b")

    fun parseInput(raw: String): SolanaPayUriData? {
        val text = raw.trim()
        if (text.isEmpty()) return null

        // Catch Ethereum/EVM address pasted by mistake
        val evmMatch = evmRegex.find(text)
        if (evmMatch != null && !text.startsWith("solana:", ignoreCase = true)) {
            return SolanaPayUriData(
                raw = text,
                addressOrMint = evmMatch.value,
                isInvalidEthereumAddress = true,
            )
        }

        // Parse Solana Pay URI: solana:<recipient>?amount=1.5&spl-token=...&label=...
        if (text.startsWith("solana:", ignoreCase = true)) {
            val withoutScheme = text.substringAfter(":", "")
            val ssp = withoutScheme.substringBefore("?")
            val queryPart = withoutScheme.substringAfter("?", "")
            val params = if (queryPart.isNotBlank()) {
                queryPart.split("&").mapNotNull { entry ->
                    val eqIdx = entry.indexOf('=')
                    if (eqIdx > 0) {
                        java.net.URLDecoder.decode(entry.substring(0, eqIdx), "UTF-8") to
                            java.net.URLDecoder.decode(entry.substring(eqIdx + 1), "UTF-8")
                    } else null
                }.toMap()
            } else {
                emptyMap()
            }
            val amount = params["amount"]?.toDoubleOrNull()
            val splMint = params["spl-token"]
            val label = params["label"]
            if (ssp.isNotBlank()) {
                return SolanaPayUriData(
                    raw = text,
                    addressOrMint = splMint?.takeIf { it.isNotBlank() } ?: ssp,
                    recipientAddress = ssp,
                    amountToken = amount,
                    splTokenMint = splMint,
                    label = label,
                )
            }
        }

        // Parse Solscan / Birdeye / Jupiter / DexScreener URLs or plain text containing a Base58 address
        val base58Match = base58Regex.find(text) ?: return null
        return SolanaPayUriData(
            raw = text,
            addressOrMint = base58Match.value,
            recipientAddress = base58Match.value,
        )
    }

    fun inspectClipboard(context: Context): ClipboardBannerState? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        val text = clip.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
        if (text.isBlank()) return null
        val parsed = parseInput(text) ?: return null
        return ClipboardBannerState(
            rawText = text,
            addressOrMint = parsed.addressOrMint,
            isWrongNetworkAddress = parsed.isInvalidEthereumAddress,
            dismissed = false,
        )
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

object CrypinShareHelper {

    fun shareText(context: Context, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareSafetyReport(context: Context, report: TokenSecurityReport) {
        val flagsSummary = if (report.riskFlags.isEmpty()) {
            "No critical risks detected."
        } else {
            report.riskFlags.joinToString("\n• ", prefix = "• ")
        }
        val text = buildString {
            appendLine("Crypin Token Safety Check — ${report.name} (${report.symbol})")
            appendLine("Address: ${report.tokenAddress}")
            appendLine("Price: ${formatUsd(report.priceUsd)} • GT Score: ${report.gtScore.toInt()}/100")
            appendLine("Mint Auth: ${if (report.mintAuthorityEnabled) "ENABLED" else "Revoked"} • Freeze Auth: ${if (report.freezeAuthorityEnabled) "ENABLED" else "Revoked"}")
            appendLine("Top-10 Holders: ${String.format(Locale.US, "%.1f%%", report.top10HoldersPct)} • Liquidity: ${formatCompactUsd(report.poolLiquidityUsd)}")
            appendLine()
            appendLine(flagsSummary)
        }
        shareText(context, "Crypin Safety Check: ${report.symbol}", text)
    }

    fun shareSmartMoneySignal(context: Context, signal: SmartMoneySignal) {
        val text = buildString {
            appendLine("Crypin On-Chain Signal (Informational Only — Not Financial Advice)")
            appendLine("Trader: ${signal.traderLabel} (${signal.traderAddress})")
            appendLine("Action: ${signal.action} ${formatCompactUsd(signal.amountUsd)} of ${signal.symbol}")
            appendLine("Wallet Realized PnL: +${String.format(Locale.US, "%.1f%%", signal.realizedPnlPct)} (${signal.txTimeAgo})")
        }
        shareText(context, "Crypin Signal: ${signal.symbol}", text)
    }

    fun shareTradeReceipt(context: Context, receipt: TradeReceipt) {
        val text = buildString {
            appendLine("Crypin Trade Receipt — ${receipt.pairLabel}")
            appendLine("Side: ${receipt.side} • Time: ${receipt.timestampIso}")
            appendLine("Amount: ${String.format(Locale.US, "%.5f", receipt.amountToken)} ${receipt.symbol} @ ${formatUsd(receipt.priceUsd)}")
            appendLine("Total: ${formatUsd(receipt.totalUsd)}")
            appendLine("Realized PnL: ${formatUsd(receipt.realizedPnlUsd)} • Unrealized PnL: ${formatUsd(receipt.unrealizedPnlUsd)}")
            appendLine("Tx Signature: ${receipt.txSignature}")
        }
        shareText(context, "Crypin Receipt: ${receipt.pairLabel}", text)
    }

    fun exportReceiptsCsv(context: Context, receipts: List<TradeReceipt>): Boolean {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "crypin_trade_receipts_${System.currentTimeMillis()}.csv")
            val csv = buildString {
                appendLine("Timestamp,Pair,Side,Amount,Symbol,PriceUSD,TotalUSD,RealizedPnL,UnrealizedPnL,Signature")
                receipts.forEach { r ->
                    appendLine(
                        listOf(
                            r.timestampIso,
                            r.pairLabel,
                            r.side,
                            String.format(Locale.US, "%.6f", r.amountToken),
                            r.symbol,
                            String.format(Locale.US, "%.6f", r.priceUsd),
                            String.format(Locale.US, "%.2f", r.totalUsd),
                            String.format(Locale.US, "%.2f", r.realizedPnlUsd),
                            String.format(Locale.US, "%.2f", r.unrealizedPnlUsd),
                            r.txSignature,
                        ).joinToString(",") { cell -> "\"${cell.replace("\"", "\"\"")}\"" }
                    )
                }
            }
            file.writeText(csv)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Crypin Trade Receipts CSV")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Export Trade Receipts CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}

object QrCodeBitmapGenerator {
    fun generate(content: String, sizePx: Int = 512): ImageBitmap? {
        if (content.isBlank()) return null
        return runCatching {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }.asImageBitmap()
        }.getOrNull()
    }
}
