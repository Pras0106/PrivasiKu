package com.privasiku.data.repository

import com.privasiku.core.engine.BreachCheckerEngine
import com.privasiku.core.engine.DeviceHardeningInspector
import com.privasiku.core.engine.PermissionRiskEngine
import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.BreachCheckResult
import com.privasiku.core.model.DeviceHardeningStatus
import com.privasiku.core.model.QueryType
import com.privasiku.core.model.RiskLevel
import com.privasiku.data.local.dao.AuditHistoryDao
import com.privasiku.data.local.entity.AuditRecordEntity
import com.privasiku.domain.repository.AuditSummaryResult
import com.privasiku.domain.repository.SecurityAuditRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SecurityAuditRepositoryImpl(
    private val permissionRiskEngine: PermissionRiskEngine,
    private val hardeningInspector: DeviceHardeningInspector,
    private val breachCheckerEngine: BreachCheckerEngine,
    private val auditHistoryDao: AuditHistoryDao
) : SecurityAuditRepository {

    override suspend fun runFullAudit(includeSystemApps: Boolean): AuditSummaryResult =
        withContext(Dispatchers.Default) {
            val apps = permissionRiskEngine.auditInstalledApplications(includeSystemApps)
            val hardening = hardeningInspector.inspectDevice()

            val appScores = apps.map { it.calculatedScore }
            val overallScore = permissionRiskEngine.computeOverallSecurityScore(
                appRiskScores = appScores,
                deviceHardeningPenalty = hardening.totalPenalty
            )

            val highCount = apps.count { it.riskLevel == RiskLevel.CRITICAL || it.riskLevel == RiskLevel.HIGH }
            val medCount = apps.count { it.riskLevel == RiskLevel.MEDIUM }
            val lowCount = apps.count { it.riskLevel == RiskLevel.LOW }

            // Persist encrypted audit record to Room DB
            val entity = AuditRecordEntity(
                overallSecurityScore = overallScore,
                highRiskAppsCount = highCount,
                mediumRiskAppsCount = medCount,
                lowRiskAppsCount = lowCount,
                deviceHardeningScore = hardening.overallHardeningScore,
                isRooted = hardening.isRooted,
                isAdbEnabled = hardening.isAdbEnabled,
                isScreenLockEnabled = hardening.isScreenLockEnabled
            )
            auditHistoryDao.insertAuditRecord(entity)

            AuditSummaryResult(
                overallScore = overallScore,
                appRisks = apps,
                hardeningStatus = hardening,
                highRiskCount = highCount,
                mediumRiskCount = medCount,
                lowRiskCount = lowCount
            )
        }

    override suspend fun getInstalledAppsAudit(includeSystemApps: Boolean): List<AppRiskInfo> {
        return permissionRiskEngine.auditInstalledApplications(includeSystemApps)
    }

    override suspend fun getDeviceHardeningStatus(): DeviceHardeningStatus {
        return hardeningInspector.inspectDevice()
    }

    override suspend fun checkBreach(input: CharSequence, type: QueryType): Result<BreachCheckResult> {
        return breachCheckerEngine.checkBreach(input, type)
    }

    override fun getLatestAuditRecord(): Flow<AuditRecordEntity?> {
        return auditHistoryDao.getLatestAuditRecord()
    }

    override fun getAllAuditRecords(): Flow<List<AuditRecordEntity>> {
        return auditHistoryDao.getAllAuditRecords()
    }
}
