package com.privasiku

import android.content.Context
import com.privasiku.core.engine.PermissionRiskEngine
import com.privasiku.core.model.RiskLevel
import com.privasiku.core.model.SensitivePermission
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PermissionRiskEngineTest {

    private lateinit var context: Context
    private lateinit var engine: PermissionRiskEngine

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        engine = PermissionRiskEngine(context)
    }

    @Test
    fun `empty permissions should yield zero score and LOW risk`() {
        val result = engine.calculateAppRisk(emptyList())
        assertEquals(0.0, result.finalScore, 0.01)
        assertEquals(RiskLevel.LOW, result.riskLevel)
        assertTrue(result.hazards.isEmpty())
    }

    @Test
    fun `single camera permission without internet should have base weight without multiplier`() {
        val permissions = listOf(SensitivePermission.CAMERA)
        val result = engine.calculateAppRisk(permissions)

        // CAMERA base weight is 18.0
        assertEquals(18.0, result.finalScore, 0.01)
        assertEquals(RiskLevel.LOW, result.riskLevel)
        assertTrue(result.hazards.isEmpty())
    }

    @Test
    fun `background location and internet combination should trigger critical multiplier 1_6x`() {
        val permissions = listOf(
            SensitivePermission.ACCESS_BACKGROUND_LOCATION, // 25.0
            SensitivePermission.INTERNET // 5.0
        )
        // Base sum = 30.0. Multiplier = 1.6 -> 48.0
        val result = engine.calculateAppRisk(permissions)

        assertEquals(48.0, result.finalScore, 0.1)
        assertEquals(RiskLevel.HIGH, result.riskLevel)
        assertEquals(1, result.hazards.size)
        assertTrue(result.hazards[0].contains("lokasi latar belakang", ignoreCase = true))
    }

    @Test
    fun `sms and contacts and internet should trigger critical multiplier 1_8x and reach CRITICAL risk`() {
        val permissions = listOf(
            SensitivePermission.READ_SMS, // 22.0
            SensitivePermission.READ_CONTACTS, // 15.0
            SensitivePermission.INTERNET // 5.0
        )
        // Base sum = 42.0. Multiplier = 1.8 -> 75.6 (capped at 100, cappedScore >= 65 is CRITICAL)
        val result = engine.calculateAppRisk(permissions)

        assertEquals(75.6, result.finalScore, 0.1)
        assertEquals(RiskLevel.CRITICAL, result.riskLevel)
        assertTrue(result.hazards.any { it.contains("OTP", ignoreCase = true) })
    }

    @Test
    fun `overall security score computation with clean system should return 100`() {
        val score = engine.computeOverallSecurityScore(
            appRiskScores = emptyList(),
            deviceHardeningPenalty = 0.0
        )
        assertEquals(100, score)
    }

    @Test
    fun `overall security score should decrease proportionally with app risk and hardening penalties`() {
        // App scores with one high risk (70) and one medium (30)
        // Aggregated penalty: 70 * 0.35 + 30 * 0.12 = 24.5 + 3.6 = 28.1
        // Hardening penalty: 20 (no screen lock)
        // Total penalty: 48.1 -> Score ~ 51
        val score = engine.computeOverallSecurityScore(
            appRiskScores = listOf(70.0, 30.0),
            deviceHardeningPenalty = 20.0
        )
        assertTrue("Skor harus berada di rentang 50-55, didapat: $score", score in 50..55)
    }

    @Test
    fun `overall security score cannot fall below zero even under maximum penalties`() {
        val extremeAppScores = List(20) { 100.0 }
        val extremeHardeningPenalty = 100.0

        val score = engine.computeOverallSecurityScore(
            appRiskScores = extremeAppScores,
            deviceHardeningPenalty = extremeHardeningPenalty
        )
        assertEquals(0, score)
    }
}
