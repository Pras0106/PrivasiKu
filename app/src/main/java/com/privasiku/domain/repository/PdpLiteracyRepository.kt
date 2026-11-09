package com.privasiku.domain.repository

import com.privasiku.core.model.PdpArticle
import com.privasiku.core.model.PdpQuizSummary
import com.privasiku.core.model.QuizQuestion
import com.privasiku.data.local.entity.PdpQuizResultEntity
import kotlinx.coroutines.flow.Flow

interface PdpLiteracyRepository {
    fun getPdpArticles(): List<PdpArticle>
    fun getQuizQuestions(isPostTest: Boolean = false): List<QuizQuestion>
    suspend fun submitQuiz(userAnswers: Map<Int, Int>, isPostTest: Boolean): PdpQuizSummary
    fun getLatestPreTestResult(): Flow<PdpQuizResultEntity?>
    fun getLatestPostTestResult(): Flow<PdpQuizResultEntity?>
}
