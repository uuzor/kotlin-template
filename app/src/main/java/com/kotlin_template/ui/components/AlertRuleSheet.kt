package com.kotlin_template.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import com.kotlin_template.data.TailBriefAlertRule
import com.kotlin_template.ui.theme.CrypinTheme
import java.util.Locale

/** Backend alert types (enum from `/endpoints`): label shown in the sheet. */
private val AlertTypeOptions = listOf(
    "price_above" to "Price above",
    "price_below" to "Price below",
    "liquidity_drop_pct" to "Liquidity drop %",
    "liquidity_below_usd" to "Liquidity below $",
    "holder_share_above" to "Top holders above %",
)

private fun thresholdHint(type: String): String = when (type) {
    "liquidity_below_usd" -> "Liquidity below (USD)"
    "liquidity_drop_pct" -> "Drop threshold (%)"
    "holder_share_above" -> "Holder share threshold (%)"
    else -> "Price threshold (USD)"
}

/**
 * Bottom sheet to create/list/delete backend alert rules for one token
 * (POST /alerts, GET /alerts, DELETE /alerts/{id}). Loading, success and
 * error states are surfaced inline; callers also surface results via the
 * app-level message pill.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertRuleSheet(
    title: String,
    subtitle: String,
    address: String,
    symbol: String,
    initialType: String = "price_above",
    initialThreshold: String = "",
    onDismiss: () -> Unit,
    onLoadExisting: ((List<TailBriefAlertRule>?, String?) -> Unit) -> Unit,
    onCreate: (type: String, threshold: Double?, onDone: (Boolean, String) -> Unit) -> Unit,
    onDelete: (alertId: String, onDone: (Boolean, String) -> Unit) -> Unit,
) {
    val spacing = CrypinTheme.spacing
    val dimens = CrypinTheme.dimens
    val sizes = CrypinTheme.iconSizes
    val ext = CrypinTheme.colors

    var selectedType by remember(address) { mutableStateOf(initialType) }
    var thresholdText by remember(address, initialThreshold) { mutableStateOf(initialThreshold) }
    var existing by remember(address) { mutableStateOf<List<TailBriefAlertRule>?>(null) }
    var loadingExisting by remember(address) { mutableStateOf(true) }
    var busy by remember(address) { mutableStateOf(false) }
    var statusMessage by remember(address) { mutableStateOf<String?>(null) }

    fun reload() {
        loadingExisting = true
        onLoadExisting { list, error ->
            existing = list
            loadingExisting = false
            if (error != null) statusMessage = error
        }
    }

    LaunchedEffect(address) { reload() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AppIcon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close alert setup",
                    containerSize = sizes.containerSmall,
                    glyphSize = sizes.glyphInline,
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onDismiss,
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                items(AlertTypeOptions) { (type, label) ->
                    val selected = type == selectedType
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedType = type },
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = thresholdText,
                onValueChange = { thresholdText = it },
                label = { Text(thresholdHint(selectedType), maxLines = 1) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            if (statusMessage != null) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }

            Button(
                onClick = {
                    busy = true
                    onCreate(selectedType, thresholdText.toDoubleOrNull()) { ok, message ->
                        busy = false
                        statusMessage = message
                        if (ok) {
                            thresholdText = ""
                            reload()
                        }
                    }
                },
                enabled = !busy,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimens.touchTargetMin),
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(sizes.glyphInline),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("Create alert for $symbol", maxLines = 1, softWrap = false)
                }
            }

            Text(
                text = "Existing alerts",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
            )
            when {
                loadingExisting -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(sizes.glyph),
                        )
                    }
                }
                existing.isNullOrEmpty() -> {
                    Text(
                        text = "No alerts yet for $symbol.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                else -> {
                    existing.orEmpty().forEach { rule ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(dimens.cornerSmall))
                                .padding(vertical = spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.type.replace('_', ' '),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = rule.threshold?.let {
                                        String.format(Locale.US, "%.2f", it)
                                    } ?: "—",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            AppIcon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete alert",
                                glyphSize = sizes.glyphInline,
                                tint = ext.loss,
                                onClick = {
                                    busy = true
                                    onDelete(rule.id) { ok, message ->
                                        busy = false
                                        statusMessage = message
                                        if (ok) {
                                            existing = existing.orEmpty().filter { it.id != rule.id }
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
