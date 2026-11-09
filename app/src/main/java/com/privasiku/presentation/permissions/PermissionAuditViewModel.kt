package com.privasiku.presentation.permissions

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privasiku.core.engine.PermissionRiskEngine
import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.RiskFilter
import com.privasiku.core.model.RiskLevel
import com.privasiku.domain.repository.SecurityAuditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PermissionAuditUiState(
    val isLoading: Boolean = false,
    val includeSystemApps: Boolean = false,
    val selectedFilter: RiskFilter = RiskFilter.ALL,
    val allApps: List<AppRiskInfo> = emptyList(),
    val filteredApps: List<AppRiskInfo> = emptyList(),
    val selectedAppForDetail: AppRiskInfo? = null,
    val totalHighRisk: Int = 0,
    val totalMediumRisk: Int = 0,
    val totalLowRisk: Int = 0
)

class PermissionAuditViewModel(
    private val securityRepository: SecurityAuditRepository,
    private val permissionRiskEngine: PermissionRiskEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionAuditUiState())
    val uiState: StateFlow<PermissionAuditUiState> = _uiState.asStateFlow()

    init {
        loadAuditedApplications()
    }

    fun loadAuditedApplications() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val apps = securityRepository.getInstalledAppsAudit(_uiState.value.includeSystemApps)
                val high = apps.count { it.riskLevel == RiskLevel.CRITICAL || it.riskLevel == RiskLevel.HIGH }
                val med = apps.count { it.riskLevel == RiskLevel.MEDIUM }
                val low = apps.count { it.riskLevel == RiskLevel.LOW }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        allApps = apps,
                        totalHighRisk = high,
                        totalMediumRisk = med,
                        totalLowRisk = low
                    )
                }
                applyFilter(_uiState.value.selectedFilter)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleIncludeSystemApps(include: Boolean) {
        _uiState.update { it.copy(includeSystemApps = include) }
        loadAuditedApplications()
    }

    fun applyFilter(filter: RiskFilter) {
        _uiState.update { state ->
            val filtered = when (filter) {
                RiskFilter.ALL -> state.allApps
                RiskFilter.HIGH -> state.allApps.filter { it.riskLevel == RiskLevel.CRITICAL || it.riskLevel == RiskLevel.HIGH }
                RiskFilter.MEDIUM -> state.allApps.filter { it.riskLevel == RiskLevel.MEDIUM }
                RiskFilter.LOW -> state.allApps.filter { it.riskLevel == RiskLevel.LOW }
            }
            state.copy(selectedFilter = filter, filteredApps = filtered)
        }
    }

    fun selectAppForDetail(app: AppRiskInfo?) {
        _uiState.update { it.copy(selectedAppForDetail = app) }
    }

    fun openAppSettings(context: Context, packageName: String) {
        val intent = permissionRiskEngine.createSettingsIntent(packageName)
        context.startActivity(intent)
    }
}
