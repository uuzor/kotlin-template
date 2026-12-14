package com.kotlin_template

import com.kotlin_template.wallet.FakeSeekerLink
import com.kotlin_template.wallet.FakeWalletController
import com.kotlin_template.wallet.FakeWalletPrompt
import com.solanamobile.seekerconnect.DappIdentity
import com.solanamobile.seekerconnect.MemoryAuthorizationCache
import com.solanamobile.seekerconnect.SeekerConnect
import com.solanamobile.seekerconnect.SeekerConnectConfig
import com.solanamobile.seekerconnect.SeekerConnectException
import com.solanamobile.seekerconnect.SeekerConnectPresenter
import com.solanamobile.seekerconnect.SeekerSignInPayload
import com.solanamobile.seekerconnect.WalletAvailability
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeWalletTest {

    private fun createTestClient(controller: FakeWalletController): SeekerConnect<Unit> {
        val config = SeekerConnectConfig(
            identity = DappIdentity("Test DApp", "https://yourdapp.com", "favicon.ico"),
            chain = "solana:devnet",
        )
        return SeekerConnect(
            config = config,
            link = FakeSeekerLink(controller),
            authorizationCache = MemoryAuthorizationCache(),
            presenter = SeekerConnectPresenter.None,
        )
    }

    @Test
    fun walletAvailability_returnsCertified() {
        val controller = FakeWalletController()
        val client = createTestClient(controller)
        assertEquals(WalletAvailability.CERTIFIED, client.walletAvailability())
    }

    @Test
    fun connectSignMessageAndDisconnect_flowSucceeds() = runBlocking {
        val controller = FakeWalletController()
        val client = createTestClient(controller)

        // Start connect and wait for Fake Wallet prompt
        val connectJob = async { client.connect(Unit) }
        val authPrompt = controller.prompt.filterIsInstance<FakeWalletPrompt.Authorize>().first()
        controller.selectAccount(1)
        controller.approve()

        val auth = connectJob.await()
        assertEquals("Fake Wallet 2", auth.accounts.first().label)
        assertEquals(auth.accounts.first().address, client.authorization.value?.accounts?.first()?.address)

        // Sign message should NOT re-prompt authorize; it goes straight to SignMessages prompt
        val signJob = async {
            client.signMessages(
                Unit,
                listOf(auth.accounts.first().address),
                listOf("Hello Fake Wallet".encodeToByteArray()),
            )
        }
        val signPrompt = controller.prompt.filterIsInstance<FakeWalletPrompt.SignMessages>().first()
        assertEquals(listOf("Hello Fake Wallet"), signPrompt.messages)
        controller.approve()

        val signatures = signJob.await()
        assertEquals(1, signatures.size)
        assertEquals(64, signatures.single().size)

        // Disconnect clears authorization
        client.disconnect()
        assertNull(client.authorization.value)
    }

    @Test
    fun declineAuthorization_throwsAuthorizationDeclined() = runBlocking {
        val controller = FakeWalletController()
        val client = createTestClient(controller)

        val connectJob = async {
            runCatching { client.connect(Unit) }
        }
        controller.prompt.filterIsInstance<FakeWalletPrompt.Authorize>().first()
        controller.decline()

        val result = connectJob.await()
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as SeekerConnectException
        assertEquals(SeekerConnectException.Code.AUTHORIZATION_DECLINED, exception.code)
    }

    @Test
    fun signInWithSolana_returnsSignedResult() = runBlocking {
        val controller = FakeWalletController()
        val client = createTestClient(controller)

        val signInJob = async {
            client.signIn(
                Unit,
                SeekerSignInPayload(
                    domain = "yourdapp.com",
                    statement = "Sign in to Test",
                    chainId = "solana:devnet",
                ),
            )
        }
        val prompt = controller.prompt.filterIsInstance<FakeWalletPrompt.Authorize>().first()
        assertNotNull(prompt.signInPayload)
        controller.approve()

        val result = signInJob.await()
        assertEquals(64, result.signature.size)
        assertTrue(result.signedMessage.decodeToString().contains("Sign in to Test"))
    }
}
