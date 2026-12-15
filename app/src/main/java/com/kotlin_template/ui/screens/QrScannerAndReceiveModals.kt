package com.kotlin_template.ui.screens

import com.kotlin_template.WalletUiState
import com.kotlin_template.ui.theme.ThemeMode
import com.kotlin_template.ui.theme.KotlinTemplateTheme
import androidx.compose.ui.tooling.preview.Preview
import com.kotlin_template.ui.components.AppIcon

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.kotlin_template.R
import com.kotlin_template.model.SolanaPayUriData
import com.kotlin_template.model.TokenMarketInfo
import com.kotlin_template.system.CrypinShareHelper
import com.kotlin_template.system.QrCodeBitmapGenerator
import com.kotlin_template.system.SolanaAddressParser
import com.kotlin_template.ui.components.CrypinBackdrop
import com.kotlin_template.ui.components.DataAttributionFooter
import com.kotlin_template.ui.components.TokenBadge
import com.kotlin_template.ui.components.formatUsd
import com.kotlin_template.ui.theme.CrypinTheme
import com.kotlin_template.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun QrScannerScreen(
    tokens: List<TokenMarketInfo>,
    isPayMode: Boolean = false,
    onBack: () -> Unit,
    onInspectScannedToken: (SolanaPayUriData) -> Unit,
    onPayWithQr: (SolanaPayUriData) -> Unit = onInspectScannedToken,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val ext = CrypinTheme.colors
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var scannedRaw by remember { mutableStateOf<String?>(null) }
    var parsedUri by remember { mutableStateOf<SolanaPayUriData?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
    }

    fun handleQrPayload(raw: String) {
        if (scannedRaw == raw) return
        scannedRaw = raw
        val parsed = SolanaAddressParser.parseInput(raw)
        parsedUri = parsed
        if (isPayMode && parsed != null && !parsed.isInvalidEthereumAddress) {
            onPayWithQr(parsed)
        }
    }

    CrypinBackdrop(modifier = Modifier.testTag("qr_scanner_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    containerSize = CrypinTheme.iconSizes.containerSmall,
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onBack,
                    testTag = "qr_back_button",
                )
                Text(
                    text = if (isPayMode) "Scan to Pay" else stringResource(R.string.qr_scanner_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.size(CrypinTheme.iconSizes.containerSmall))
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth)
                    .weight(1f),
            ) {
                if (hasPermission) {
                    CameraMlKitPreview(
                        onBarcodeDetected = { value -> handleQrPayload(value) },
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "QR Scanner",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.qr_permission_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.qr_permission_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("qr_request_camera_button"),
                        ) {
                            Text(stringResource(R.string.qr_enable_camera))
                        }
                    }
                }
            }

            // Quick test QR simulators for emulators without physical camera feed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            handleQrPayload("solana:So11111111111111111111111111111111111111112?amount=1.25&label=SolanaPay")
                        },
                ) {
                    Text(
                        text = "Test Solana Pay QR",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            handleQrPayload("DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263")
                        },
                ) {
                    Text(
                        text = "Test BONK Mint QR",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
            }

            parsedUri?.let { data ->
                val solPrice = tokens.firstOrNull { it.id == "solana" }?.priceUsd ?: 205.56
                val matchedToken = tokens.firstOrNull {
                    it.solanaMint.equals(data.addressOrMint, ignoreCase = true)
                }
                val fiatUsd = data.amountToken?.let { amt ->
                    amt * (matchedToken?.priceUsd ?: solPrice)
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (data.isInvalidEthereumAddress) ext.loss else MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (data.isInvalidEthereumAddress) {
                                "Wrong-Network Address Detected (0x EVM)"
                            } else {
                                "Detected ${data.label ?: "Solana QR"}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (data.isInvalidEthereumAddress) ext.loss else MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = data.addressOrMint,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (data.amountToken != null && fiatUsd != null) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Solana Pay: %.4f %s ≈ %s USD (Data by CoinGecko API)",
                                    data.amountToken,
                                    matchedToken?.symbol ?: "SOL",
                                    formatUsd(fiatUsd),
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        if (!data.isInvalidEthereumAddress) {
                            Button(
                                onClick = {
                                    if (isPayMode) onPayWithQr(data) else onInspectScannedToken(data)
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("qr_run_safety_check_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    if (isPayMode) "Continue to Pay" else stringResource(R.string.qr_open_safety_check),
                                )
                            }
                        }
                    }
                }
                DataAttributionFooter(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = CrypinTheme.dimens.contentMaxWidth),
                )
            }
        }
    }
}

@Composable
private fun CameraMlKitPreview(
    onBarcodeDetected: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val executor = ContextCompat.getMainExecutor(context)
        cameraController.setImageAnalysisAnalyzer(
            executor,
            MlKitAnalyzer(
                listOf(barcodeScanner),
                ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                executor,
            ) { result ->
                val barcodes = result?.getValue(barcodeScanner)
                val first = barcodes?.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                if (first != null) {
                    onBarcodeDetected(first)
                }
            },
        )
        cameraController.bindToLifecycle(lifecycleOwner)
        onDispose {
            cameraController.unbind()
            barcodeScanner.close()
        }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                controller = cameraController
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

/**
 * Receive Wallet QR modal inspired by Screenshot 2 (`original-dc871162...webp`).
 */
@Composable
fun ReceiveWalletQrDialog(
    address: String?,
    accountLabel: String?,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val context = LocalContext.current
    val displayAddress = address ?: "9xQeWvG816bUx9EPjHmaT23yvVM2ZWbrrpZb9PusVFin"
    val qrUri = "solana:$displayAddress"
    val qrBitmap = remember(qrUri) { QrCodeBitmapGenerator.generate(qrUri, 540) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("receive_qr_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = (accountLabel ?: "WALLET 1").uppercase(Locale.US),
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            SolanaAddressParser.copyToClipboard(context, "Solana Address", displayAddress)
                            onCopied("Copied wallet address")
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("receive_copy_address_button"),
                ) {
                    Text(
                        text = "${displayAddress.take(6)}...${displayAddress.takeLast(4)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy address",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(224.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Wallet Solana Pay QR Code",
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                // Supported token badges row inspired by Image 2
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TokenBadge(tokenId = "solana", symbol = "SOL", size = 26.dp)
                    TokenBadge(tokenId = "usd-coin", symbol = "USDC", size = 26.dp)
                    TokenBadge(tokenId = "bitcoin", symbol = "BTC", size = 26.dp)
                    TokenBadge(tokenId = "ethereum", symbol = "ETH", size = 26.dp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            CrypinShareHelper.shareText(
                                context,
                                "My Crypin Solana Address",
                                "Send SOL or SPL tokens to:\n$displayAddress\n\n$qrUri",
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

// region Previews (320 / 411 / 600dp)
@Composable
private fun QrScannerPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        QrScannerScreen(tokens = WalletUiState().tokens, onBack = {}, onInspectScannedToken = {})
    }
}

@Preview(name = "Scan · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun QrScannerPreviewContentPreview320() {
    QrScannerPreviewContent()
}

@Preview(name = "Scan · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun QrScannerPreviewContentPreview411() {
    QrScannerPreviewContent()
}

@Preview(name = "Scan · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun QrScannerPreviewContentPreview600() {
    QrScannerPreviewContent()
}

@Composable
private fun ReceiveQrPreviewContent() {
    KotlinTemplateTheme(ThemeMode.DARK) {
        ReceiveWalletQrDialog(address = "9xQeWvG816bUx9EPjHmaT23yvVM2ZWbrrpZb9PusVFin", accountLabel = "Fake Wallet 1", onDismiss = {}, onCopied = {})
    }
}

@Preview(name = "Receive · 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
private fun ReceiveQrPreviewContentPreview320() {
    ReceiveQrPreviewContent()
}

@Preview(name = "Receive · 411dp", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
private fun ReceiveQrPreviewContentPreview411() {
    ReceiveQrPreviewContent()
}

@Preview(name = "Receive · 600dp", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
private fun ReceiveQrPreviewContentPreview600() {
    ReceiveQrPreviewContent()
}

// endregion
