package com.privasiku.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.DeviceHardeningStatus
import com.privasiku.data.local.entity.AuditRecordEntity
import com.privasiku.domain.repository.PdpLiteracyRepository
import com.privasiku.domain.repository.SecurityAuditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isScanning: Boolean = false,
    val overallSecurityScore: Int = 100,
    val activeRisksCount: Int = 0,
    val highRiskCount: Int = 0,
    val dataBreachStatusText: String = "Belum Diuji",
    val deviceHardeningScore: Int = 100,
    val isRooted: Boolean = false,
    val isAdbActive: Boolean = false,
    val isScreenLockSecure: Boolean = true,
    val preTestScore: Int? = null,
    val postTestScore: Int? = null,
    val auditedApps: List<AppRiskInfo> = emptyList(),
    val hardeningStatus: DeviceHardeningStatus? = null,
    val lastScanTime: Long? = null,
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val securityRepository: SecurityAuditRepository,
    private val pdpRepository: PdpLiteracyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    val latestAuditRecord: StateFlow<AuditRecordEntity?> = securityRepository
        .getLatestAuditRecord()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        observeLiteracyScores()
        runFullAudit(includeSystemApps = false)
    }

    private fun observeLiteracyScores() {
        viewModelScope.launch {
            pdpRepository.getLatestPreTestResult().collect { pre ->
                _uiState.update { it.copy(preTestScore = pre?.scorePercentage) }
            }
        }
        viewModelScope.launch {
            pdpRepository.getLatestPostTestResult().collect { post ->
                _uiState.update { it.copy(postTestScore = post?.scorePercentage) }
            }
        }
    }

    fun runFullAudit(includeSystemApps: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, errorMessage = null) }
            try {
                val result = securityRepository.runFullAudit(includeSystemApps)
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        overallSecurityScore = result.overallScore,
                        activeRisksCount = result.highRiskCount + result.mediumRiskCount,
                        highRiskCount = result.highRiskCount,
                        deviceHardeningScore = result.hardeningStatus.overallHardeningScore,
                        isRooted = result.hardeningStatus.isRooted,
                        isAdbActive = result.hardeningStatus.isAdbEnabled,
                        isScreenLockSecure = result.hardeningStatus.isScreenLockEnabled,
                        auditedApps = result.appRisks,
                        hardeningStatus = result.hardeningStatus,
                        lastScanTime = System.currentTimeMillis()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        errorMessage = e.localizedMessage ?: "Terjadi kesalahan saat pemindaian"
                    )
                }
            }
        }
    }
}
