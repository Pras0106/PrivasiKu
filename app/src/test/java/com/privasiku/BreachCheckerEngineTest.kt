package com.privasiku

import com.privasiku.core.engine.BreachCheckerEngine
import com.privasiku.core.model.QueryType
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BreachCheckerEngineTest {

    private lateinit var engine: BreachCheckerEngine

    @Before
    fun setUp() {
        engine = BreachCheckerEngine()
    }

    @Test
    fun `computeSha1 for password string should match official NIST SHA1 test vector`() {
        // Standard known SHA-1 hash for "password":
        // 5baa61e4c9b93f3f0682250b6cf8331b7ee68fd8
        val input = "password"
        val hash = engine.computeSha1(input)

        assertEquals("5BAA61E4C9B93F3F0682250B6CF8331B7EE68FD8", hash)
        assertEquals(40, hash.length)
    }

    @Test
    fun `splitKAnonymityHash should strictly yield 5 char prefix and 35 char suffix`() {
        val knownHash = "5BAA61E4C9B93F3F0682250B6CF8331B7EE68FD8"
        val (prefix, suffix) = engine.splitKAnonymityHash(knownHash)

        assertEquals("5BAA6", prefix)
        assertEquals(5, prefix.length)

        assertEquals("1E4C9B93F3F0682250B6CF8331B7EE68FD8", suffix)
        assertEquals(35, suffix.length)

        // Concatenation reconstructs the original hash without data loss
        assertEquals(knownHash, prefix + suffix)
    }

    @Test
    fun `checkBreach with mock HTTP response should find match and parse breach count`() = runBlocking {
        val mockHttpClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()

        val testInput = "password"
        val targetSuffix = "1E4C9B93F3F0682250B6CF8331B7EE68FD8"

        // Mock Have I Been Pwned range API response
        val mockResponseBodyContent = """
            003D68EB55068C33ACE09247EE4C639306B:3
            $targetSuffix:9656110
            1E4D0000000000000000000000000000000:1
        """.trimIndent()

        val mockResponse = Response.Builder()
            .request(Request.Builder().url("https://api.pwnedpasswords.com/range/5BAA6").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(mockResponseBodyContent.toResponseBody("text/plain".toMediaTypeOrNull()))
            .build()

        every { mockHttpClient.newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val mockEngine = BreachCheckerEngine(mockHttpClient)
        val result = mockEngine.checkBreach(testInput, QueryType.PASSWORD)

        assertTrue(result.isSuccess)
        val breachData = result.getOrThrow()
        assertTrue(breachData.isPwned)
        assertEquals(9656110L, breachData.breachCount)
        assertEquals("5BAA6", breachData.sha1Prefix)
    }

    @Test
    fun `checkBreach should return safe result when suffix is not present in API response`() = runBlocking {
        val mockHttpClient = mockk<OkHttpClient>()
        val mockCall = mockk<Call>()

        val mockResponseBodyContent = """
            003D68EB55068C33ACE09247EE4C639306B:3
            AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA:12
        """.trimIndent()

        val mockResponse = Response.Builder()
            .request(Request.Builder().url("https://api.pwnedpasswords.com/range/5BAA6").build())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(mockResponseBodyContent.toResponseBody("text/plain".toMediaTypeOrNull()))
            .build()

        every { mockHttpClient.newCall(any()) } returns mockCall
        every { mockCall.execute() } returns mockResponse

        val mockEngine = BreachCheckerEngine(mockHttpClient)
        val result = mockEngine.checkBreach("password", QueryType.PASSWORD)

        assertTrue(result.isSuccess)
        val breachData = result.getOrThrow()
        assertFalse(breachData.isPwned)
        assertEquals(0L, breachData.breachCount)
    }
}
