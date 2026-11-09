package com.privasiku.core.model

/**
 * Inspection result for device level hardening checks
 */
data class HardeningCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val isSecure: Boolean,
    val riskPenalty: Double,
    val remediationActionIntent: String,
    val remediationHint: String
)

data class DeviceHardeningStatus(
    val isRooted: Boolean,
    val isScreenLockEnabled: Boolean,
    val isAdbEnabled: Boolean,
    val isUnknownSourcesAllowed: Boolean,
    val checks: List<HardeningCheckItem>,
    val totalPenalty: Double
) {
    val overallHardeningScore: Int
        get() = (100 - totalPenalty).coerceIn(0.0, 100.0).toInt()
}
