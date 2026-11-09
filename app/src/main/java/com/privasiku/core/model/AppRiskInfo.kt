package com.privasiku.core.model

import android.graphics.drawable.Drawable

/**
 * Domain representation of an inspected application with risk calculation metrics
 */
data class AppRiskInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean,
    val grantedPermissions: List<SensitivePermission>,
    val calculatedScore: Double,
    val riskLevel: RiskLevel,
    val contextualHazardReasons: List<String>,
    val installTime: Long = 0L,
    val lastUpdateTime: Long = 0L
)

/**
 * Filter mode for the Permission Audit screen
 */
enum class RiskFilter {
    ALL,
    HIGH,
    MEDIUM,
    LOW
}
