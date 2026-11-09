package com.privasiku.domain.repository

import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.BreachCheckResult
import com.privasiku.core.model.DeviceHardeningStatus
import com.privasiku.core.model.QueryType
import com.privasiku.data.local.entity.AuditRecordEntity
import kotlinx.coroutines.flow.Flow

interface SecurityAuditRepository {
    suspend fun runFullAudit(includeSystemApps: Boolean): AuditSummaryResult
    suspend fun getInstalledAppsAudit(includeSystemApps: Boolean): List<AppRiskInfo>
    suspend fun getDeviceHardeningStatus(): DeviceHardeningStatus
    suspend fun checkBreach(input: CharSequence, type: QueryType): Result<BreachCheckResult>
    fun getLatestAuditRecord(): Flow<AuditRecordEntity?>
    fun getAllAuditRecords(): Flow<List<AuditRecordEntity>>
}

data class AuditSummaryResult(
    val overallScore: Int,
    val appRisks: List<AppRiskInfo>,
    val hardeningStatus: DeviceHardeningStatus,
    val highRiskCount: Int,
    val mediumRiskCount: Int,
    val lowRiskCount: Int
)
