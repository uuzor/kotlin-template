package com.kotlin_template

import com.kotlin_template.data.TailBriefApiService
import com.kotlin_template.system.SolanaAddressParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolanaAndPlannerTest {

    @Test
    fun parseInput_validSolanaMint_succeeds() {
        val mint = "So11111111111111111111111111111111111111112"
        val parsed = SolanaAddressParser.parseInput(mint)
        assertNotNull(parsed)
        assertEquals(mint, parsed?.addressOrMint)
        assertFalse(parsed!!.isInvalidEthereumAddress)
    }

    @Test
    fun parseInput_solanaPayUri_extractsAmountAndSplMint() {
        val uri = "solana:9xQeWvG816bUx9EPjHmaT23yvVM2ZWbrrpZb9PusVFin?amount=2.5&spl-token=EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v"
        val parsed = SolanaAddressParser.parseInput(uri)
        assertNotNull(parsed)
        assertEquals("EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v", parsed?.addressOrMint)
        assertEquals(2.5, parsed?.amountToken ?: 0.0, 0.0001)
        assertFalse(parsed!!.isInvalidEthereumAddress)
    }

    @Test
    fun parseInput_solscanUrl_extractsAddress() {
        val url = "https://solscan.io/token/JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN"
        val parsed = SolanaAddressParser.parseInput(url)
        assertNotNull(parsed)
        assertEquals("JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN", parsed?.addressOrMint)
        assertFalse(parsed!!.isInvalidEthereumAddress)
    }

    @Test
    fun parseInput_evmAddress_flagsWrongNetwork() {
        val evm = "0x71C7656EC7ab88b098defB751B7401B5f6d8976F"
        val parsed = SolanaAddressParser.parseInput(evm)
        assertNotNull(parsed)
        assertTrue(parsed!!.isInvalidEthereumAddress)
    }

    @Test
    fun parseInput_nonAddressText_returnsNull() {
        assertNull(SolanaAddressParser.parseInput("hello crypin markets"))
    }

    @Test
    fun buildDerivedPools_recommendsLowestSlippageAndPositiveExitTime() {
        val service = TailBriefApiService()
        val pools = service.buildDerivedPools(
            symbol = "SOL",
            totalLiquidityUsd = 10_000_000.0,
            volume24hUsd = 25_000_000.0,
            sellUsd = 5_000.0,
        )
        assertEquals(3, pools.size)
        val recommended = pools.firstOrNull { it.isRecommended }
        assertNotNull(recommended)
        val minSlippage = pools.minOf { it.estimatedSlippagePct }
        assertEquals(minSlippage, recommended!!.estimatedSlippagePct, 0.0001)
        assertTrue(pools.all { it.estimatedExitMinutes > 0.0 })
    }
}
