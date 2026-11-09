package com.privasiku.core.engine

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.privasiku.core.model.DeviceHardeningStatus
import com.privasiku.core.model.HardeningCheckItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * System Hardening & Security Inspector.
 * Automates inspection of device firmware, OS configurations, hardware security modules,
 * and developer backdoors in alignment with OWASP Mobile Top 10 (M8: Security Misconfiguration).
 */
class DeviceHardeningInspector(private val context: Context) {

    companion object {
        // Known root binaries and Magisk paths
        private val ROOT_PATHS = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/sbin/.magisk",
            "/data/adb/magisk"
        )
    }

    /**
     * Executes all automated hardening checks and calculates penalties.
     */
    suspend fun inspectDevice(): DeviceHardeningStatus = withContext(Dispatchers.IO) {
        val isRooted = checkRootStatus()
        val isScreenLockSecure = checkScreenLockIntegrity()
        val isAdbActive = checkAdbStatus()
        val isUnknownSourcesActive = checkUnknownSourcesStatus()

        val checkItems = mutableListOf<HardeningCheckItem>()

        // 1. Root / Jailbreak Status
        checkItems.add(
            HardeningCheckItem(
                id = "root_integrity",
                title = "Integritas Sistem Operasi (Root / Tamper)",
                description = if (isRooted) {
                    "Perangkat terdeteksi telah di-root atau memiliki binary 'su' / test-keys. Sandbox aplikasi Android terkompromi!"
                } else {
                    "Firmware OS orisinil dan utuh. Tidak ditemukan modifikasi hak akses root (su/Magisk)."
                },
                isSecure = !isRooted,
                riskPenalty = if (isRooted) 30.0 else 0.0,
                remediationActionIntent = Settings.ACTION_SETTINGS,
                remediationHint = "Gunakan perangkat dengan OS resmi yang terkunci untuk menjamin isolasi sandbox."
            )
        )

        // 2. Screen Lock & Biometrics
        checkItems.add(
            HardeningCheckItem(
                id = "screen_lock",
                title = "Kunci Layar & Kredensial Perangkat",
                description = if (isScreenLockSecure) {
                    "Kunci layar (PIN, Sandi, Pola, atau Biometrik) aktif. Enkripsi penyimpanan perangkat terlindungi."
                } else {
                    "PERINGATAN: Kunci layar dinonaktifkan! Kunci master enkripsi penyimpanan rentan diakses pihak ketiga."
                },
                isSecure = isScreenLockSecure,
                riskPenalty = if (isScreenLockSecure) 0.0 else 20.0,
                remediationActionIntent = Settings.ACTION_SECURITY_SETTINGS,
                remediationHint = "Buka Pengaturan Keamanan dan atur PIN/Sandi atau Biometrik sidik jari sekarang."
            )
        )

        // 3. ADB / USB Debugging
        checkItems.add(
            HardeningCheckItem(
                id = "usb_debugging",
                title = "Debugging USB (Android Debug Bridge)",
                description = if (isAdbActive) {
                    "USB Debugging aktif! Perangkat dapat dikendalikan dan diekstrak datanya via kabel USB tanpa interaksi."
                } else {
                    "Port USB Debugging dinonaktifkan. Akses command-line bridge luar terlindungi."
                },
                isSecure = !isAdbActive,
                riskPenalty = if (isAdbActive) 15.0 else 0.0,
                remediationActionIntent = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                remediationHint = "Buka Opsi Pengembang dan nonaktifkan 'USB Debugging' saat tidak digunakan."
            )
        )

        // 4. Sideloading / Unknown Sources
        checkItems.add(
            HardeningCheckItem(
                id = "unknown_sources",
                title = "Instalasi Sumber Tidak Dikenal (Sideloading)",
                description = if (isUnknownSourcesActive) {
                    "Izin instalasi aplikasi dari luar Google Play Store aktif pada beberapa aplikasi."
                } else {
                    "Instalasi dari sumber tidak dikenal dibatasi secara ketat oleh sistem."
                },
                isSecure = !isUnknownSourcesActive,
                riskPenalty = if (isUnknownSourcesActive) 10.0 else 0.0,
                remediationActionIntent = Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                remediationHint = "Batasi izin pemasangan APK manual hanya untuk aplikasi tepercaya."
            )
        )

        val totalPenalty = checkItems.sumOf { it.riskPenalty }

        DeviceHardeningStatus(
            isRooted = isRooted,
            isScreenLockEnabled = isScreenLockSecure,
            isAdbEnabled = isAdbActive,
            isUnknownSourcesAllowed = isUnknownSourcesActive,
            checks = checkItems,
            totalPenalty = totalPenalty
        )
    }

    /**
     * Checks for root binaries and test-keys build tags.
     */
    fun checkRootStatus(): Boolean {
        // Check 1: Build Tags
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) {
            return true
        }

        // Check 2: Binary filesystem inspection
        for (path in ROOT_PATHS) {
            try {
                if (File(path).exists()) {
                    return true
                }
            } catch (e: Exception) {
                // Security exception on restricted paths
            }
        }

        // Check 3: Check PATH environment for su
        val pathEnv = System.getenv("PATH") ?: ""
        for (dir in pathEnv.split(":")) {
            try {
                if (File(dir, "su").exists()) {
                    return true
                }
            } catch (e: Exception) {
                // Ignore
            }
        }

        return false
    }

    /**
     * Verifies if device has secure PIN/Pattern/Password/Biometric setup.
     */
    fun checkScreenLockIntegrity(): Boolean {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return keyguardManager?.isDeviceSecure ?: false
    }

    /**
     * Inspects Settings.Global for ADB_ENABLED.
     */
    fun checkAdbStatus(): Boolean {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Inspects sideloading / Unknown Sources policy.
     */
    fun checkUnknownSourcesStatus(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // On Android 8+, permission is per-app, check if current app or package manager has general sideload flags
                context.packageManager.canRequestPackageInstalls()
            } else {
                @Suppress("DEPRECATION")
                Settings.Secure.getInt(context.contentResolver, Settings.Secure.INSTALL_NON_MARKET_APPS, 0) == 1
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Creates direct setting intent for remediation shortcuts.
     */
    fun createRemediationIntent(action: String): Intent {
        return Intent(action).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }
}
