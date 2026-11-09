package com.privasiku.presentation.hardening

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privasiku.core.engine.DeviceHardeningInspector
import com.privasiku.core.model.DeviceHardeningStatus
import com.privasiku.core.model.PdpArticle
import com.privasiku.core.model.PdpQuizSummary
import com.privasiku.core.model.QuizQuestion
import com.privasiku.data.local.entity.PdpQuizResultEntity
import com.privasiku.domain.repository.PdpLiteracyRepository
import com.privasiku.domain.repository.SecurityAuditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeviceHardeningUiState(
    val isLoading: Boolean = false,
    val hardeningStatus: DeviceHardeningStatus? = null,
    val pdpArticles: List<PdpArticle> = emptyList(),
    val quizQuestions: List<QuizQuestion> = emptyList(),
    val isQuizDialogOpen: Boolean = false,
    val isPostTestMode: Boolean = false,
    val currentQuestionIndex: Int = 0,
    val userQuizAnswers: Map<Int, Int> = emptyMap(),
    val latestQuizSummary: PdpQuizSummary? = null,
    val preTestRecord: PdpQuizResultEntity? = null,
    val postTestRecord: PdpQuizResultEntity? = null
)

class DeviceHardeningViewModel(
    private val securityRepository: SecurityAuditRepository,
    private val pdpRepository: PdpLiteracyRepository,
    private val hardeningInspector: DeviceHardeningInspector
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeviceHardeningUiState())
    val uiState: StateFlow<DeviceHardeningUiState> = _uiState.asStateFlow()

    init {
        loadData()
        observeQuizHistory()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val status = securityRepository.getDeviceHardeningStatus()
            val articles = pdpRepository.getPdpArticles()
            val questions = pdpRepository.getQuizQuestions(isPostTest = false)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    hardeningStatus = status,
                    pdpArticles = articles,
                    quizQuestions = questions
                )
            }
        }
    }

    private fun observeQuizHistory() {
        viewModelScope.launch {
            pdpRepository.getLatestPreTestResult().collect { pre ->
                _uiState.update { it.copy(preTestRecord = pre) }
            }
        }
        viewModelScope.launch {
            pdpRepository.getLatestPostTestResult().collect { post ->
                _uiState.update { it.copy(postTestRecord = post) }
            }
        }
    }

    fun openQuizDialog(isPostTest: Boolean) {
        val questions = pdpRepository.getQuizQuestions(isPostTest)
        _uiState.update {
            it.copy(
                isQuizDialogOpen = true,
                isPostTestMode = isPostTest,
                quizQuestions = questions,
                currentQuestionIndex = 0,
                userQuizAnswers = emptyMap(),
                latestQuizSummary = null
            )
        }
    }

    fun closeQuizDialog() {
        _uiState.update { it.copy(isQuizDialogOpen = false) }
    }

    fun selectQuizAnswer(questionId: Int, optionIndex: Int) {
        val currentAnswers = _uiState.value.userQuizAnswers.toMutableMap()
        currentAnswers[questionId] = optionIndex
        _uiState.update { it.copy(userQuizAnswers = currentAnswers) }
    }

    fun nextQuizQuestion() {
        if (_uiState.value.currentQuestionIndex < _uiState.value.quizQuestions.size - 1) {
            _uiState.update { it.copy(currentQuestionIndex = it.currentQuestionIndex + 1) }
        }
    }

    fun previousQuizQuestion() {
        if (_uiState.value.currentQuestionIndex > 0) {
            _uiState.update { it.copy(currentQuestionIndex = it.currentQuestionIndex - 1) }
        }
    }

    fun submitQuiz() {
        viewModelScope.launch {
            val summary = pdpRepository.submitQuiz(
                userAnswers = _uiState.value.userQuizAnswers,
                isPostTest = _uiState.value.isPostTestMode
            )
            _uiState.update { it.copy(latestQuizSummary = summary) }
        }
    }

    fun openRemediationSetting(context: Context, action: String) {
        try {
            val intent = hardeningInspector.createRemediationIntent(action)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to general settings
            val intent = hardeningInspector.createRemediationIntent(android.provider.Settings.ACTION_SETTINGS)
            context.startActivity(intent)
        }
    }
}
