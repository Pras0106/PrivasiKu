package com.privasiku.core.model

/**
 * Educational module and quiz models for UU PDP No. 27/2022
 */
data class PdpArticle(
    val id: String,
    val title: String,
    val articleNumber: String,
    val summary: String,
    val legalImplication: String,
    val userActionGuide: String
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PdpQuizSummary(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val scorePercentage: Int,
    val isPostTest: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
