package com.privasiku.core.engine

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.RiskLevel
import com.privasiku.core.model.SensitivePermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Custom Native Engine for inspecting installed packages, extracting sensitive permissions,
 * and calculating dynamic contextual risk scores according to OWASP Mobile Top 10 standards.
 */
class PermissionRiskEngine(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    /**
     * Inspect installed applications on the device.
     *
     * @param includeSystemApps Whether to include pre-installed OS system applications.
     * @return List of [AppRiskInfo] sorted by calculated risk descending.
     */
    suspend fun auditInstalledApplications(
        includeSystemApps: Boolean = false
    ): List<AppRiskInfo> = withContext(Dispatchers.Default) {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_PERMISSIONS
        }

        val installedPackages = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstalledPackages(flags as Int)
            }
        } catch (e: Exception) {
            emptyList<PackageInfo>()
        }

        val auditedApps = mutableListOf<AppRiskInfo>()

        for (pkg in installedPackages) {
            val appInfo = pkg.applicationInfo ?: continue

            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            // Exclude self application to prevent score bias
            if (pkg.packageName == context.packageName) continue

            // Filter out system apps if toggled off
            if (isSystemApp && !includeSystemApps) continue

            val appName = try {
                packageManager.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                pkg.packageName
            }

            val appIcon = try {
                packageManager.getApplicationIcon(appInfo)
            } catch (e: Exception) {
                null
            }

            // Extract ONLY truly GRANTED sensitive permissions
            val requestedPermissions = pkg.requestedPermissions ?: emptyArray()
            val requestedFlags = pkg.requestedPermissionsFlags ?: IntArray(0)
            val sensitiveList = mutableListOf<SensitivePermission>()

            for (i in requestedPermissions.indices) {
                val permString = requestedPermissions[i]
                val matched = SensitivePermission.fromPermissionString(permString) ?: continue

                // Check whether permission is truly GRANTED by checking system flag and PackageManager
                val isGrantedByFlag = i < requestedFlags.size &&
                        (requestedFlags[i] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0

                val isGrantedByPm = try {
                    packageManager.checkPermission(permString, pkg.packageName) == PackageManager.PERMISSION_GRANTED
                } catch (e: Exception) {
                    false
                }

                val isGranted = isGrantedByFlag || isGrantedByPm

                if (isGranted && !sensitiveList.contains(matched)) {
                    sensitiveList.add(matched)
                }
            }

            // Only display apps that actually have granted dangerous/sensitive permissions
            // (Exclude apps that have 0 sensitive permissions granted or only hold INTERNET)
            val hasActiveSensitivePermission = sensitiveList.any { it != SensitivePermission.INTERNET }
            if (!hasActiveSensitivePermission) {
                continue
            }

            // Calculate contextual matrix risk score
            val calculation = calculateAppRisk(sensitiveList)

            auditedApps.add(
                AppRiskInfo(
                    packageName = pkg.packageName,
                    appName = appName,
                    icon = appIcon,
                    isSystemApp = isSystemApp,
                    grantedPermissions = sensitiveList,
                    calculatedScore = calculation.finalScore,
                    riskLevel = calculation.riskLevel,
                    contextualHazardReasons = calculation.hazards,
                    installTime = pkg.firstInstallTime,
                    lastUpdateTime = pkg.lastUpdateTime
                )
            )
        }

        // Sort applications by highest risk first
        auditedApps.sortedByDescending { it.calculatedScore }
    }

    /**
     * Custom Risk Scoring Matrix Algorithm:
     * Computes base weights and contextual multipliers for dangerous permission combinations.
     */
    fun calculateAppRisk(permissions: List<SensitivePermission>): RiskCalculationResult {
        if (permissions.isEmpty()) {
            return RiskCalculationResult(
                finalScore = 0.0,
                riskLevel = RiskLevel.LOW,
                hazards = emptyList()
            )
        }

        val hasInternet = permissions.contains(SensitivePermission.INTERNET)
        val hasBgLocation = permissions.contains(SensitivePermission.ACCESS_BACKGROUND_LOCATION)
        val hasFineLocation = permissions.contains(SensitivePermission.ACCESS_FINE_LOCATION)
        val hasAudio = permissions.contains(SensitivePermission.RECORD_AUDIO)
        val hasCamera = permissions.contains(SensitivePermission.CAMERA)
        val hasSms = permissions.contains(SensitivePermission.READ_SMS)
        val hasContacts = permissions.contains(SensitivePermission.READ_CONTACTS)
        val hasImages = permissions.contains(SensitivePermission.READ_MEDIA_IMAGES)

        // Base summation: Sum of base weights
        var baseScore = permissions.sumOf { it.baseWeight }
        val hazards = mutableListOf<String>()
        var multiplier = 1.0

        // Contextual Risk Multipliers (OWASP Mobile Risk Combinations)
        // 1. Background Location + Internet: Exfiltration of physical movement tracking
        if (hasBgLocation && hasInternet) {
            multiplier *= 1.6
            hazards.add("Risiko Kritis: Pelacakan lokasi latar belakang terus-menerus dikombinasikan dengan koneksi internet keluar.")
        } else if (hasFineLocation && hasInternet) {
            multiplier *= 1.3
            hazards.add("Risiko Sedang-Tinggi: Akses koordinat GPS presisi dapat diekspos melalui internet.")
        }

        // 2. Microphone + Internet: Real-time acoustic eavesdropping
        if (hasAudio && hasInternet) {
            multiplier *= 1.5
            hazards.add("Risiko Tinggi: Izin perekam suara (mikrofon) aktif bersama akses internet (potensi penyadapan suara).")
        }

        // 3. Camera + Internet: Covert image capture and exfiltration
        if (hasCamera && hasInternet) {
            multiplier *= 1.4
            hazards.add("Risiko Tinggi: Pengambilan gambar visual kamera dapat diunggah langsung ke server pihak ketiga.")
        }

        // 4. SMS (OTP) + Contacts + Internet: Identity Theft / Financial Account Takeover
        if (hasSms && hasContacts && hasInternet) {
            multiplier *= 1.8
            hazards.add("Risiko Sangat Kritis: Kombinasi akses SMS (kode OTP), Buku Kontak, dan Internet memungkinkan pengambilalihan akun perbankan / identitas digital.")
        } else if (hasSms && hasInternet) {
            multiplier *= 1.5
            hazards.add("Risiko Kritis: Akses pembacaan pesan SMS dapat menyadap token autentikasi 2FA via internet.")
        }

        // 5. Gallery / Images + Internet: Exfiltration of personal photos & EXIF metadata
        if (hasImages && hasInternet) {
            multiplier *= 1.25
            hazards.add("Risiko Privasi: Akses galeri foto dan metadata geolokasi EXIF terhubung dengan jaringan internet.")
        }

        val rawCalculatedScore = baseScore * multiplier
        val cappedScore = rawCalculatedScore.coerceIn(0.0, 100.0)

        val riskLevel = when {
            cappedScore >= 65.0 -> RiskLevel.CRITICAL
            cappedScore >= 45.0 -> RiskLevel.HIGH
            cappedScore >= 20.0 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        return RiskCalculationResult(
            finalScore = (Math.round(cappedScore * 10.0) / 10.0),
            riskLevel = riskLevel,
            hazards = hazards
        )
    }

    /**
     * Computes the Device Overall Digital Security Score (S) scaled from 0 to 100:
     * S = max(0, 100 - sum(App Risk Scores) - Device Hardening Penalties)
     *
     * We calibrate the aggregate app risk sum using a non-linear decay curve so that multiple
     * applications with permissions proportionally impact the score without instantly zeroing it.
     */
    fun computeOverallSecurityScore(
        appRiskScores: List<Double>,
        deviceHardeningPenalty: Double
    ): Int {
        if (appRiskScores.isEmpty() && deviceHardeningPenalty <= 0.0) {
            return 100
        }

        // Aggregate App Risk Score Penalty:
        // Apps with high risk (> 45) contribute heavily, while low-risk apps contribute lightly.
        var aggregatedAppPenalty = 0.0
        for (score in appRiskScores) {
            aggregatedAppPenalty += when {
                score >= 65.0 -> score * 0.35
                score >= 45.0 -> score * 0.25
                score >= 20.0 -> score * 0.12
                else -> score * 0.04
            }
        }

        // Cap maximum app penalty to 60 points to preserve room for device hardening metrics
        val boundedAppPenalty = aggregatedAppPenalty.coerceIn(0.0, 60.0)
        val boundedHardeningPenalty = deviceHardeningPenalty.coerceIn(0.0, 40.0)

        val finalScore = 100.0 - boundedAppPenalty - boundedHardeningPenalty
        return finalScore.coerceIn(0.0, 100.0).toInt()
    }

    /**
     * Generates a direct intent to open system Application Details Settings for the target app.
     */
    fun createSettingsIntent(packageName: String): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    data class RiskCalculationResult(
        val finalScore: Double,
        val riskLevel: RiskLevel,
        val hazards: List<String>
    )
}
