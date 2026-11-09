package com.privasiku.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_records")
data class AuditRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val overallSecurityScore: Int,
    val highRiskAppsCount: Int,
    val mediumRiskAppsCount: Int,
    val lowRiskAppsCount: Int,
    val deviceHardeningScore: Int,
    val isRooted: Boolean,
    val isAdbEnabled: Boolean,
    val isScreenLockEnabled: Boolean
)
