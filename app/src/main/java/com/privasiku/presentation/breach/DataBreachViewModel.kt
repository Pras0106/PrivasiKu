package com.privasiku.presentation.breach

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privasiku.core.engine.BreachCheckerEngine
import com.privasiku.core.model.BreachCheckResult
import com.privasiku.core.model.QueryType
import com.privasiku.domain.repository.SecurityAuditRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DataBreachUiState(
    val inputQuery: String = "",
    val queryType: QueryType = QueryType.PASSWORD,
    val isChecking: Boolean = false,
    val localSha1Preview: String = "",
    val prefixPreview: String = "",
    val suffixPreview: String = "",
    val checkResult: BreachCheckResult? = null,
    val errorMessage: String? = null
)

class DataBreachViewModel(
    private val securityRepository: SecurityAuditRepository,
    private val breachEngine: BreachCheckerEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(DataBreachUiState())
    val uiState: StateFlow<DataBreachUiState> = _uiState.asStateFlow()

    private var debounceJob: Job? = null

    fun onInputChanged(newInput: String) {
        _uiState.update { it.copy(inputQuery = newInput, errorMessage = null) }

        if (newInput.isNotBlank()) {
            val sha1 = breachEngine.computeSha1(newInput)
            val (prefix, suffix) = breachEngine.splitKAnonymityHash(sha1)
            val maskedSuffix = "${suffix.take(4)}••••••••••••••••••••••••••••${suffix.takeLast(3)}"
            _uiState.update {
                it.copy(
                    localSha1Preview = sha1,
                    prefixPreview = prefix,
                    suffixPreview = maskedSuffix
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    localSha1Preview = "",
                    prefixPreview = "",
                    suffixPreview = "",
                    checkResult = null
                )
            }
        }
    }

    fun setQueryType(type: QueryType) {
        _uiState.update { it.copy(queryType = type, checkResult = null) }
        if (_uiState.value.inputQuery.isNotBlank()) {
            checkCurrentBreach()
        }
    }

    fun checkCurrentBreach() {
        val query = _uiState.value.inputQuery
        if (query.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Silakan masukkan kata sandi atau teks untuk diperiksa") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true, errorMessage = null) }
            val result = securityRepository.checkBreach(query, _uiState.value.queryType)
            result.fold(
                onSuccess = { res ->
                    _uiState.update { it.copy(isChecking = false, checkResult = res) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isChecking = false,
                            errorMessage = err.localizedMessage ?: "Gagal memverifikasi pangkalan data kebocoran"
                        )
                    }
                }
            )
        }
    }

    fun clearInput() {
        _uiState.update {
            DataBreachUiState(queryType = it.queryType)
        }
    }
}
