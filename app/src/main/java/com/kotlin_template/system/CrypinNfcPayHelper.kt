package com.kotlin_template.system

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Build
import android.provider.Settings
import com.kotlin_template.model.SolanaPayUriData
import java.nio.charset.Charset
import kotlin.experimental.and

enum class NfcHardwareStatus {
    READY,
    DISABLED,
    UNSUPPORTED,
}

object CrypinNfcPayHelper {

    private val URI_PREFIX_MAP = listOf(
        "",
        "http://www.",
        "https://www.",
        "http://",
        "https://",
        "tel:",
        "mailto:",
        "ftp://anonymous:anonymous@",
        "ftp://ftp.",
        "ftps://",
        "sftp://",
        "smb://",
        "nfs://",
        "ftp://",
        "dav://",
        "news:",
        "telnet://",
        "imap:",
        "rtsp://",
        "urn:",
        "pop:",
        "sip:",
        "sips:",
        "tftp:",
        "btspp://",
        "btl2cap://",
        "btgoep://",
        "tcpobex://",
        "irdaobex://",
        "file://",
        "urn:epc:id:",
        "urn:epc:tag:",
        "urn:epc:pat:",
        "urn:epc:raw:",
        "urn:epc:",
        "urn:nfc:",
    )

    fun getHardwareStatus(context: Context): NfcHardwareStatus {
        val adapter = NfcAdapter.getDefaultAdapter(context) ?: return NfcHardwareStatus.UNSUPPORTED
        return if (adapter.isEnabled) NfcHardwareStatus.READY else NfcHardwareStatus.DISABLED
    }

    fun openNfcSettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_NFC_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun enableReaderMode(
        activity: Activity,
        onTagParsed: (SolanaPayUriData) -> Unit,
        onUnrecognizedTag: (String) -> Unit,
    ): Boolean {
        val adapter = NfcAdapter.getDefaultAdapter(activity) ?: return false
        if (!adapter.isEnabled) return false
        val flags = NfcAdapter.FLAG_READER_NFC_A or
            NfcAdapter.FLAG_READER_NFC_B or
            NfcAdapter.FLAG_READER_NFC_F or
            NfcAdapter.FLAG_READER_NFC_V or
            NfcAdapter.FLAG_READER_NFC_BARCODE
        adapter.enableReaderMode(
            activity,
            { tag: Tag ->
                val rawStrings = extractTagPayloads(tag)
                val parsed = rawStrings.firstNotNullOfOrNull { SolanaAddressParser.parseInput(it) }
                activity.runOnUiThread {
                    if (parsed != null) {
                        onTagParsed(parsed)
                    } else {
                        val preview = rawStrings.firstOrNull().orEmpty()
                        onUnrecognizedTag(
                            if (preview.isNotBlank()) {
                                "NFC tag read, no Solana address found (${preview.take(28)})"
                            } else {
                                "NFC tag detected — no Solana Pay NDEF record found"
                            }
                        )
                    }
                }
            },
            flags,
            null,
        )
        return true
    }

    fun disableReaderMode(activity: Activity) {
        runCatching {
            NfcAdapter.getDefaultAdapter(activity)?.disableReaderMode(activity)
        }
    }

    fun parseIntentNdef(intent: Intent): SolanaPayUriData? {
        val action = intent.action ?: return null
        if (action != NfcAdapter.ACTION_NDEF_DISCOVERED &&
            action != NfcAdapter.ACTION_TAG_DISCOVERED &&
            action != NfcAdapter.ACTION_TECH_DISCOVERED
        ) {
            return null
        }

        val rawMsgs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES, NdefMessage::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
        }
        val payloads = mutableListOf<String>()
        rawMsgs?.forEach { parcel ->
            val msg = parcel as? NdefMessage ?: return@forEach
            payloads += extractRecords(msg)
        }
        if (payloads.isEmpty()) {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
            }
            if (tag != null) {
                payloads += extractTagPayloads(tag)
            }
        }
        return payloads.firstNotNullOfOrNull { SolanaAddressParser.parseInput(it) }
    }

    private fun extractTagPayloads(tag: Tag): List<String> {
        val ndef = Ndef.get(tag) ?: return emptyList()
        return runCatching {
            ndef.connect()
            val message = ndef.ndefMessage ?: ndef.cachedNdefMessage
            if (message != null) extractRecords(message) else emptyList()
        }.also {
            runCatching { ndef.close() }
        }.getOrDefault(emptyList())
    }

    private fun extractRecords(message: NdefMessage): List<String> {
        val out = mutableListOf<String>()
        for (record in message.records) {
            decodeRecord(record)?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        }
        return out
    }

    private fun decodeRecord(record: NdefRecord): String? {
        val payload = record.payload ?: return null
        if (payload.isEmpty()) return null
        return when (record.tnf) {
            NdefRecord.TNF_WELL_KNOWN -> when {
                record.type.contentEquals(NdefRecord.RTD_URI) -> {
                    val prefixCode = payload[0].toInt() and 0xFF
                    val prefix = URI_PREFIX_MAP.getOrElse(prefixCode) { "" }
                    val rest = String(payload, 1, payload.size - 1, Charsets.UTF_8)
                    prefix + rest
                }
                record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                    val status = payload[0]
                    val encoding = if ((status and 0x80.toByte()).toInt() == 0) Charsets.UTF_8 else Charsets.UTF_16
                    val langLen = (status and 0x3F.toByte()).toInt()
                    val textOffset = 1 + langLen
                    if (textOffset <= payload.size) {
                        String(payload, textOffset, payload.size - textOffset, encoding)
                    } else null
                }
                else -> String(payload, Charsets.UTF_8)
            }
            NdefRecord.TNF_ABSOLUTE_URI,
            NdefRecord.TNF_MIME_MEDIA,
            NdefRecord.TNF_EXTERNAL_TYPE -> String(payload, Charset.forName("UTF-8"))
            else -> runCatching { String(payload, Charsets.UTF_8) }.getOrNull()
        }
    }
}
