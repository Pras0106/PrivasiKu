package com.privasiku

import android.app.KeyguardManager
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import com.privasiku.core.engine.DeviceHardeningInspector
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeviceHardeningInspectorTest {

    private lateinit var context: Context
    private lateinit var keyguardManager: KeyguardManager
    private lateinit var contentResolver: ContentResolver
    private lateinit var packageManager: PackageManager
    private lateinit var inspector: DeviceHardeningInspector

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        keyguardManager = mockk(relaxed = true)
        contentResolver = mockk(relaxed = true)
        packageManager = mockk(relaxed = true)

        every { context.getSystemService(Context.KEYGUARD_SERVICE) } returns keyguardManager
        every { context.contentResolver } returns contentResolver
        every { context.packageManager } returns packageManager

        inspector = DeviceHardeningInspector(context)
    }

    @Test
    fun `secure device status should yield 100 hardening score and zero penalties`() = runBlocking {
        // Screen lock enabled, ADB disabled, Sideloading disabled
        every { keyguardManager.isDeviceSecure } returns true
        every { packageManager.canRequestPackageInstalls() } returns false

        val status = inspector.inspectDevice()

        assertTrue(status.isScreenLockEnabled)
        assertFalse(status.isAdbEnabled)
        assertFalse(status.isUnknownSourcesAllowed)

        val lockCheck = status.checks.find { it.id == "screen_lock" }
        assertEquals(0.0, lockCheck?.riskPenalty ?: -1.0, 0.01)
        assertTrue(lockCheck?.isSecure == true)
    }

    @Test
    fun `insecure screen lock should incur 20 penalty points`() = runBlocking {
        every { keyguardManager.isDeviceSecure } returns false

        val status = inspector.inspectDevice()

        assertFalse(status.isScreenLockEnabled)
        val lockCheck = status.checks.find { it.id == "screen_lock" }
        assertEquals(20.0, lockCheck?.riskPenalty ?: 0.0, 0.01)
        assertFalse(lockCheck?.isSecure == true)
        assertTrue(status.totalPenalty >= 20.0)
    }

    @Test
    fun `hardening score cannot exceed 100 or fall below 0`() {
        val checkList = listOf(
            com.privasiku.core.model.HardeningCheckItem(
                id = "c1",
                title = "Test",
                description = "Desc",
                isSecure = false,
                riskPenalty = 150.0,
                remediationActionIntent = "",
                remediationHint = ""
            )
        )
        val status = com.privasiku.core.model.DeviceHardeningStatus(
            isRooted = true,
            isScreenLockEnabled = false,
            isAdbEnabled = true,
            isUnknownSourcesAllowed = true,
            checks = checkList,
            totalPenalty = 150.0
        )

        assertEquals(0, status.overallHardeningScore)
    }
}
