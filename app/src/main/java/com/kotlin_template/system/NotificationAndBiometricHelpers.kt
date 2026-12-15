package com.kotlin_template.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.kotlin_template.MainActivity
import com.kotlin_template.R
import com.kotlin_template.model.HolderGuardAlert
import com.kotlin_template.model.RwaDivergenceItem
import com.kotlin_template.model.SmartMoneySignal
import java.util.Locale
import kotlin.math.abs

object CrypinNotificationHelper {

    const val CHANNEL_ID = "crypin_alerts_channel"
    const val EXTRA_ACTION_TYPE = "crypin_extra_action_type"
    const val EXTRA_TOKEN_ID = "crypin_extra_token_id"
    const val EXTRA_TOKEN_ADDRESS = "crypin_extra_token_address"
    const val EXTRA_RULE_ID = "crypin_extra_rule_id"

    const val ACTION_EXIT_TOKEN = "exit_token"
    const val ACTION_RWA_TRADE = "rwa_trade"
    const val ACTION_SMART_MONEY = "smart_money"
    const val ACTION_VIEW_TOKEN = "view_token"
    const val ACTION_OPEN_ALERTS = "open_alerts"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Crypin Guard & Market Alerts",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Holder Guard authority and liquidity alerts, price triggers, RWA spreads, and market signals."
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun postAlertRuleTriggeredNotification(
        context: Context,
        title: String,
        body: String,
        tokenId: String,
        tokenAddress: String,
        ruleId: String,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val resolvedTokenId = tokenId.ifBlank { tokenAddress.ifBlank { "solana" } }

        val viewIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_TYPE, ACTION_VIEW_TOKEN)
            putExtra(EXTRA_TOKEN_ID, resolvedTokenId)
            putExtra(EXTRA_TOKEN_ADDRESS, tokenAddress)
            putExtra(EXTRA_RULE_ID, ruleId)
        }
        val viewPendingIntent = PendingIntent.getActivity(
            context,
            ("view_$ruleId").hashCode(),
            viewIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val exitIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_TYPE, ACTION_EXIT_TOKEN)
            putExtra(EXTRA_TOKEN_ID, resolvedTokenId)
            putExtra(EXTRA_TOKEN_ADDRESS, tokenAddress)
            putExtra(EXTRA_RULE_ID, ruleId)
        }
        val exitPendingIntent = PendingIntent.getActivity(
            context,
            ("exit_$ruleId").hashCode(),
            exitIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(viewPendingIntent)
            .addAction(0, "View Token", viewPendingIntent)
            .addAction(0, "Swap / Exit", exitPendingIntent)
            .build()

        notifySafely(context, ("rule_$ruleId").hashCode(), notification)
        return true
    }

    fun postTestAlertNotification(context: Context): Boolean {
        return postAlertRuleTriggeredNotification(
            context = context,
            title = "Crypin Alert Active",
            body = "Native price, authority & liquidity alerts are armed. Tap to inspect SOL or open Swap.",
            tokenId = "solana",
            tokenAddress = "So11111111111111111111111111111111111111112",
            ruleId = "test_${System.currentTimeMillis()}",
        )
    }

    fun postHolderGuardAlert(context: Context, alert: HolderGuardAlert): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_TYPE, ACTION_EXIT_TOKEN)
            putExtra(EXTRA_TOKEN_ID, alert.tokenId)
            putExtra(EXTRA_TOKEN_ADDRESS, alert.tokenAddress)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.id.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Holder Guard Alert: ${alert.symbol}")
            .setContentText(alert.reason)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${alert.reason}. Tap to open ${alert.symbol} and review one-tap exit.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(0, "One-Tap Exit", pendingIntent)
            .build()

        notifySafely(context, alert.id.hashCode(), notification)
        return true
    }

    fun postDivergenceAlert(context: Context, item: RwaDivergenceItem): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_TYPE, ACTION_RWA_TRADE)
            putExtra(EXTRA_TOKEN_ID, item.coinGeckoId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            item.id.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val sideWord = if (item.isDiscount) "Discount" else "Premium"
        val body = String.format(
            Locale.US,
            "%s trading at %.2f%% %s vs reference ($%.2f vs $%.2f). Tap to open spread trade.",
            item.symbol,
            abs(item.spreadPct),
            sideWord,
            item.onchainPriceUsd,
            item.referencePriceUsd,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("RWA Divergence: ${item.symbol} ($sideWord)")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notifySafely(context, item.id.hashCode(), notification)
        return true
    }

    fun postSmartMoneyAlert(context: Context, signal: SmartMoneySignal): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_TYPE, ACTION_SMART_MONEY)
            putExtra(EXTRA_TOKEN_ID, signal.tokenId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            signal.id.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val body = "${signal.traderLabel} ${signal.action} $${signal.amountUsd.toInt()} of ${signal.symbol} • Signal only"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("Smart Money Signal: ${signal.symbol}")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notifySafely(context, signal.id.hashCode(), notification)
        return true
    }

    private fun notifySafely(context: Context, id: Int, notification: android.app.Notification) {
        if (!hasNotificationPermission(context)) return
        @Suppress("MissingPermission")
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}

object BiometricAuthHelper {

    private const val AUTHENTICATORS =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun canAuthenticate(context: Context): Boolean {
        return BiometricManager.from(context).canAuthenticate(AUTHENTICATORS) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val status = BiometricManager.from(activity).canAuthenticate(AUTHENTICATORS)
        if (status != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            },
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(AUTHENTICATORS)
            .build()
        prompt.authenticate(promptInfo)
    }
}
