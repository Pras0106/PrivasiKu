package com.privasiku.core.engine

import com.privasiku.core.model.BreachCheckResult
import com.privasiku.core.model.QueryType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedReader
import java.io.StringReader
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Zero-Knowledge k-Anonymity Breach Checker Engine.
 *
 * Implements mathematical k-Anonymity via SHA-1 prefix matching against the Have I Been Pwned API:
 * - Plaintext user inputs (password / email) NEVER leave device memory.
 * - Only the first 5 hexadecimal characters (prefix) are transmitted over TLS.
 * - Suffix comparison and frequency parsing occur exclusively in volatile memory.
 */
class BreachCheckerEngine(
    private val httpClient: OkHttpClient = defaultClient()
) {

    companion object {
        private const val API_BASE_URL = "https://api.pwnedpasswords.com/range/"

        private fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        }
    }

    /**
     * Executes the Zero-Knowledge k-Anonymity audit.
     *
     * @param rawInput The user's input (Password or text).
     * @param type Query classification (PASSWORD or EMAIL).
     * @return [BreachCheckResult] with match status and frequency count.
     */
    suspend fun checkBreach(
        rawInput: CharSequence,
        type: QueryType = QueryType.PASSWORD
    ): Result<BreachCheckResult> = withContext(Dispatchers.IO) {
        try {
            if (rawInput.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Input tidak boleh kosong"))
            }

            // Step 1: Local SHA-1 Cryptographic Hashing
            val fullHash = computeSha1(rawInput)

            // Step 2: k-Anonymity Prefix Splitting
            // Prefix: First 5 hex chars (public query)
            // Suffix: Remaining 35 hex chars (kept strictly in volatile memory)
            val prefix = fullHash.substring(0, 5).uppercase(Locale.ROOT)
            val suffix = fullHash.substring(5).uppercase(Locale.ROOT)

            // Masked suffix for UI presentation (e.g. "AB12...9F")
            val suffixMasked = "${suffix.take(4)}••••••••••••••••••••••••••••${suffix.takeLast(3)}"

            // Step 3: Zero-Knowledge Network Query with hash_prefix only
            val request = Request.Builder()
                .url("$API_BASE_URL$prefix")
                .header("User-Agent", "PrivasiKu-ZeroKnowledge-Android-Client")
                .header("Add-Padding", "true") // Mathematical padding to mitigate response-length side channels
                .get()
                .build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    Exception("Gagal menghubungi server verifikasi k-anonymity (HTTP ${response.code})")
                )
            }

            val responseBody = response.body?.string() ?: ""

            // Step 4: Local Suffix Matching in Volatile Memory
            var breachCount = 0L
            var isMatched = false

            BufferedReader(StringReader(responseBody)).useLines { lines ->
                for (line in lines) {
                    val parts = line.split(":")
                    if (parts.size >= 2) {
                        val returnedSuffix = parts[0].trim().uppercase(Locale.ROOT)
                        val count = parts[1].trim().toLongOrNull() ?: 0L

                        if (returnedSuffix == suffix) {
                            breachCount = count
                            isMatched = true
                            break
                        }
                    }
                }
            }

            // Generate contextual educational advice based on breach exposure
            val categories = mutableListOf<String>()
            val advice: String

            if (isMatched && breachCount > 0) {
                categories.addAll(listOf("Kata Sandi Terekspos", "Kredensial Login", "Potensi Serangan Brute-Force"))
                advice = "PERINGATAN KRITIS: Kredensial ini ditemukan $breachCount kali dalam basis data kebocoran publik. " +
                        "Segera ganti kata sandi ini di semua akun terkait dan aktifkan Otentikasi Dua Faktor (2FA) sesuai rekomendasi UU PDP No. 27/2022."
            } else {
                categories.add("Aman / Tidak Ditemukan")
                advice = "Kredensial tidak ditemukan dalam pangkalan data kebocoran publik global. " +
                        "Tetap jaga kebiasaan menggunakan kata sandi unik dengan kombinasi simbol dan panjang minimal 12 karakter."
            }

            // Step 5: Assemble result without retaining plaintext
            val result = BreachCheckResult(
                queryInputType = type,
                sha1Prefix = prefix,
                sha1SuffixMasked = suffixMasked,
                isPwned = isMatched,
                breachCount = breachCount,
                compromisedCategories = categories,
                educationalAdvice = advice
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Computes the SHA-1 digest locally and returns uppercase 40-character hexadecimal string.
     */
    fun computeSha1(input: CharSequence): String {
        val digest = MessageDigest.getInstance("SHA-1")
        val inputBytes = input.toString().toByteArray(Charsets.UTF_8)
        val hashBytes = digest.digest(inputBytes)

        val hexChars = CharArray(hashBytes.size * 2)
        for (i in hashBytes.indices) {
            val v = hashBytes[i].toInt() and 0xFF
            hexChars[i * 2] = Character.forDigit(v ushr 4, 16)
            hexChars[i * 2 + 1] = Character.forDigit(v and 0x0F, 16)
        }
        return String(hexChars).uppercase(Locale.ROOT)
    }

    /**
     * Splits full SHA-1 hash into k-Anonymity prefix (5 chars) and suffix (35 chars).
     */
    fun splitKAnonymityHash(sha1Hash: String): Pair<String, String> {
        require(sha1Hash.length == 40) { "SHA-1 hash harus memiliki panjang tepat 40 karakter hex" }
        val prefix = sha1Hash.substring(0, 5).uppercase(Locale.ROOT)
        val suffix = sha1Hash.substring(5).uppercase(Locale.ROOT)
        return Pair(prefix, suffix)
    }
}
