package com.kotlin_template.wallet

import com.funkatronics.encoders.Base58
import com.solanamobile.seekerconnect.DappIdentity
import com.solanamobile.seekerconnect.SeekerAccount
import com.solanamobile.seekerconnect.SeekerAuthorization
import com.solanamobile.seekerconnect.SeekerConnectConfig
import com.solanamobile.seekerconnect.SeekerConnectException
import com.solanamobile.seekerconnect.SeekerLink
import com.solanamobile.seekerconnect.SeekerSignAndSendOptions
import com.solanamobile.seekerconnect.SeekerSignInPayload
import com.solanamobile.seekerconnect.SeekerSignInResult
import com.solanamobile.seekerconnect.SeekerWallet
import com.solanamobile.seekerconnect.SeekerWalletCapabilities
import com.solanamobile.seekerconnect.WalletAvailability
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

enum class WalletAdapterMode {
    FAKE,
    MWA,
}

data class FakeWalletAccount(
    val label: String,
    val publicKey: ByteArray,
    val address: String = Base58.encodeToString(publicKey),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FakeWalletAccount) return false
        return label == other.label && publicKey.contentEquals(other.publicKey) && address == other.address
    }

    override fun hashCode(): Int {
        var result = label.hashCode()
        result = 31 * result + publicKey.contentHashCode()
        result = 31 * result + address.hashCode()
        return result
    }
}

sealed interface FakeWalletPrompt {
    val identity: DappIdentity
    val chain: String

    data class Authorize(
        override val identity: DappIdentity,
        override val chain: String,
        val accounts: List<FakeWalletAccount>,
        val selectedIndex: Int,
        val signInPayload: SeekerSignInPayload? = null,
    ) : FakeWalletPrompt

    data class SignMessages(
        override val identity: DappIdentity,
        override val chain: String,
        val account: FakeWalletAccount,
        val messages: List<String>,
    ) : FakeWalletPrompt

    data class SignTransactions(
        override val identity: DappIdentity,
        override val chain: String,
        val account: FakeWalletAccount,
        val transactionCount: Int,
        val isSend: Boolean,
    ) : FakeWalletPrompt
}

internal sealed interface PromptResolution {
    data class Approved(val selectedAccountIndex: Int = 0) : PromptResolution
    data object Declined : PromptResolution
    data object Cancelled : PromptResolution
}

class FakeWalletController {
    private val random = SecureRandom()

    private val _accounts = MutableStateFlow(
        listOf(
            deterministicAccount("Fake Wallet 1", seed = "kotlin-template-fake-wallet-1"),
            deterministicAccount("Fake Wallet 2", seed = "kotlin-template-fake-wallet-2"),
        )
    )
    val accounts: StateFlow<List<FakeWalletAccount>> = _accounts.asStateFlow()

    private val _prompt = MutableStateFlow<FakeWalletPrompt?>(null)
    val prompt: StateFlow<FakeWalletPrompt?> = _prompt.asStateFlow()

    @Volatile
    internal var activeAuthToken: String? = null

    @Volatile
    internal var activeAccount: FakeWalletAccount = _accounts.value.first()

    @Volatile
    private var pendingDeferred: CompletableDeferred<PromptResolution>? = null

    @Volatile
    private var cancelInteraction: (() -> Unit)? = null

    internal fun registerCancelHandler(cancel: () -> Unit) {
        cancelInteraction = cancel
    }

    internal fun clearCancelHandler() {
        cancelInteraction = null
    }

    fun selectAccount(index: Int) {
        val current = _prompt.value as? FakeWalletPrompt.Authorize ?: return
        if (index in current.accounts.indices) {
            _prompt.value = current.copy(selectedIndex = index)
        }
    }

    fun generateEphemeralAccount() {
        val nextIndex = _accounts.value.size + 1
        val keyBytes = ByteArray(32).also { random.nextBytes(it) }
        val newAccount = FakeWalletAccount(
            label = "Fake Wallet $nextIndex",
            publicKey = keyBytes,
        )
        _accounts.update { it + newAccount }
        val current = _prompt.value as? FakeWalletPrompt.Authorize ?: return
        _prompt.value = current.copy(
            accounts = _accounts.value,
            selectedIndex = _accounts.value.lastIndex,
        )
    }

    fun approve() {
        val selectedIndex = (_prompt.value as? FakeWalletPrompt.Authorize)?.selectedIndex ?: 0
        val deferred = pendingDeferred
        _prompt.value = null
        pendingDeferred = null
        deferred?.complete(PromptResolution.Approved(selectedIndex))
    }

    fun decline() {
        val deferred = pendingDeferred
        _prompt.value = null
        pendingDeferred = null
        deferred?.complete(PromptResolution.Declined)
    }

    fun dismiss() {
        val deferred = pendingDeferred
        val cancel = cancelInteraction
        _prompt.value = null
        pendingDeferred = null
        deferred?.complete(PromptResolution.Cancelled)
        cancel?.invoke()
    }

    internal suspend fun awaitPrompt(prompt: FakeWalletPrompt): PromptResolution {
        pendingDeferred?.cancel()
        val deferred = CompletableDeferred<PromptResolution>()
        pendingDeferred = deferred
        _prompt.value = prompt
        return try {
            deferred.await()
        } finally {
            if (_prompt.value == prompt) {
                _prompt.value = null
            }
            if (pendingDeferred === deferred) {
                pendingDeferred = null
            }
        }
    }

    internal fun signBytes(account: FakeWalletAccount, payload: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-512")
        digest.update("FAKE_WALLET_ED25519_SIG_V1".encodeToByteArray())
        digest.update(account.publicKey)
        digest.update(payload)
        return digest.digest()
    }

    private fun deterministicAccount(label: String, seed: String): FakeWalletAccount {
        val hash = MessageDigest.getInstance("SHA-256").digest(seed.encodeToByteArray())
        return FakeWalletAccount(label = label, publicKey = hash)
    }
}

class FakeSeekerLink<H>(
    private val controller: FakeWalletController,
) : SeekerLink<H> {

    override fun walletAvailability(config: SeekerConnectConfig): WalletAvailability {
        return WalletAvailability.CERTIFIED
    }

    override suspend fun <T> transact(
        host: H,
        config: SeekerConnectConfig,
        walletUriBase: String?,
        block: suspend (SeekerWallet) -> T,
    ): T {
        val wallet = FakeSeekerWallet(config, controller)
        return block(wallet)
    }
}

private class FakeSeekerWallet(
    private val config: SeekerConnectConfig,
    private val controller: FakeWalletController,
) : SeekerWallet {

    override suspend fun authorize(
        chain: String?,
        authToken: String?,
        signInPayload: SeekerSignInPayload?,
    ): SeekerAuthorization {
        val resolvedChain = chain ?: config.chain
        // Silently re-authorize if the cached token matches the active Fake Wallet session
        // and no interactive Sign-In With Solana prompt was requested.
        if (authToken != null && authToken == controller.activeAuthToken && signInPayload == null) {
            val account = controller.activeAccount
            return SeekerAuthorization(
                accounts = listOf(SeekerAccount(account.address, account.publicKey, account.label)),
                authToken = authToken,
                walletUriBase = FAKE_WALLET_URI_BASE,
                signInResult = null,
            )
        }

        val currentAccounts = controller.accounts.value
        val currentIndex = currentAccounts.indexOf(controller.activeAccount).coerceAtLeast(0)
        val resolution = controller.awaitPrompt(
            FakeWalletPrompt.Authorize(
                identity = config.identity,
                chain = resolvedChain,
                accounts = currentAccounts,
                selectedIndex = currentIndex,
                signInPayload = signInPayload,
            )
        )

        return when (resolution) {
            is PromptResolution.Approved -> {
                val latestAccounts = controller.accounts.value
                val chosen = latestAccounts.getOrElse(resolution.selectedAccountIndex) {
                    controller.activeAccount
                }
                val newToken = "fake-auth-${UUID.randomUUID()}"
                controller.activeAccount = chosen
                controller.activeAuthToken = newToken

                val signInResult = signInPayload?.let { payload ->
                    val siwsText = buildSignInMessage(payload, chosen.address, resolvedChain)
                    val signedMessage = siwsText.encodeToByteArray()
                    val signature = controller.signBytes(chosen, signedMessage)
                    SeekerSignInResult(
                        address = chosen.address,
                        publicKey = chosen.publicKey,
                        signedMessage = signedMessage,
                        signature = signature,
                    )
                }

                SeekerAuthorization(
                    accounts = listOf(SeekerAccount(chosen.address, chosen.publicKey, chosen.label)),
                    authToken = newToken,
                    walletUriBase = FAKE_WALLET_URI_BASE,
                    signInResult = signInResult,
                )
            }
            PromptResolution.Declined -> throw SeekerConnectException(
                code = SeekerConnectException.Code.AUTHORIZATION_DECLINED,
                message = "Authorization declined in Fake Wallet",
            )
            PromptResolution.Cancelled -> throw SeekerConnectException(
                code = SeekerConnectException.Code.CANCELLED,
                message = "Fake Wallet dismissed",
            )
        }
    }

    override suspend fun deauthorize(authToken: String) {
        if (controller.activeAuthToken == authToken) {
            controller.activeAuthToken = null
        }
    }

    override suspend fun getCapabilities(): SeekerWalletCapabilities {
        return SeekerWalletCapabilities(
            maxMessagesPerRequest = 10,
            maxTransactionsPerRequest = 10,
            supportedTransactionVersions = listOf("legacy", 0),
            features = listOf(
                "solana:signInWithSolana",
                "solana:signMessages",
                "solana:signTransactions",
                "solana:signAndSendTransactions",
            ),
            supportsSignAndSendTransactions = true,
        )
    }

    override suspend fun signMessages(
        addresses: List<String>,
        payloads: List<ByteArray>,
    ): List<ByteArray> {
        val account = controller.activeAccount
        val resolution = controller.awaitPrompt(
            FakeWalletPrompt.SignMessages(
                identity = config.identity,
                chain = config.chain,
                account = account,
                messages = payloads.map { it.decodeToString() },
            )
        )

        return when (resolution) {
            is PromptResolution.Approved -> payloads.map { controller.signBytes(account, it) }
            PromptResolution.Declined -> throw SeekerConnectException(
                code = SeekerConnectException.Code.REQUEST_DECLINED,
                message = "Message signing declined in Fake Wallet",
            )
            PromptResolution.Cancelled -> throw SeekerConnectException(
                code = SeekerConnectException.Code.CANCELLED,
                message = "Fake Wallet dismissed",
            )
        }
    }

    override suspend fun signTransactions(payloads: List<ByteArray>): List<ByteArray> {
        val account = controller.activeAccount
        val resolution = controller.awaitPrompt(
            FakeWalletPrompt.SignTransactions(
                identity = config.identity,
                chain = config.chain,
                account = account,
                transactionCount = payloads.size,
                isSend = false,
            )
        )

        return when (resolution) {
            is PromptResolution.Approved -> payloads.map { tx ->
                // Return signed payload bytes (mocked signature concatenated with tx)
                controller.signBytes(account, tx) + tx
            }
            PromptResolution.Declined -> throw SeekerConnectException(
                code = SeekerConnectException.Code.REQUEST_DECLINED,
                message = "Transaction signing declined in Fake Wallet",
            )
            PromptResolution.Cancelled -> throw SeekerConnectException(
                code = SeekerConnectException.Code.CANCELLED,
                message = "Fake Wallet dismissed",
            )
        }
    }

    override suspend fun signAndSendTransactions(
        payloads: List<ByteArray>,
        options: SeekerSignAndSendOptions?,
    ): List<ByteArray> {
        val account = controller.activeAccount
        val resolution = controller.awaitPrompt(
            FakeWalletPrompt.SignTransactions(
                identity = config.identity,
                chain = config.chain,
                account = account,
                transactionCount = payloads.size,
                isSend = true,
            )
        )

        return when (resolution) {
            is PromptResolution.Approved -> payloads.map { controller.signBytes(account, it) }
            PromptResolution.Declined -> throw SeekerConnectException(
                code = SeekerConnectException.Code.REQUEST_DECLINED,
                message = "Transaction send declined in Fake Wallet",
            )
            PromptResolution.Cancelled -> throw SeekerConnectException(
                code = SeekerConnectException.Code.CANCELLED,
                message = "Fake Wallet dismissed",
            )
        }
    }

    private fun buildSignInMessage(
        payload: SeekerSignInPayload,
        address: String,
        chain: String,
    ): String {
        val domain = payload.domain ?: config.identity.name
        val header = "$domain wants you to sign in with your Solana account:\n$address"
        val statement = payload.statement?.let { "\n\n$it" } ?: ""
        val chainLine = "\n\nChain ID: ${payload.chainId ?: chain}"
        val nonceLine = payload.nonce?.let { "\nNonce: $it" } ?: ""
        return "$header$statement$chainLine$nonceLine"
    }

    companion object {
        private const val FAKE_WALLET_URI_BASE = "fakewallet://local"
    }
}
