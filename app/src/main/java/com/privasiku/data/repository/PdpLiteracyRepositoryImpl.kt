package com.privasiku.data.repository

import com.privasiku.core.engine.PdpImpactTracker
import com.privasiku.core.model.PdpArticle
import com.privasiku.core.model.PdpQuizSummary
import com.privasiku.core.model.QuizQuestion
import com.privasiku.data.local.dao.PdpQuizResultDao
import com.privasiku.data.local.entity.PdpQuizResultEntity
import com.privasiku.domain.repository.PdpLiteracyRepository
import kotlinx.coroutines.flow.Flow

class PdpLiteracyRepositoryImpl(
    private val pdpImpactTracker: PdpImpactTracker,
    private val pdpQuizResultDao: PdpQuizResultDao
) : PdpLiteracyRepository {

    override fun getPdpArticles(): List<PdpArticle> {
        return pdpImpactTracker.getPdpArticles()
    }

    override fun getQuizQuestions(isPostTest: Boolean): List<QuizQuestion> {
        return pdpImpactTracker.getQuizQuestions(isPostTest)
    }

    override suspend fun submitQuiz(userAnswers: Map<Int, Int>, isPostTest: Boolean): PdpQuizSummary {
        val summary = pdpImpactTracker.evaluateQuiz(userAnswers, isPostTest)
        val entity = PdpQuizResultEntity(
            isPostTest = isPostTest,
            scorePercentage = summary.scorePercentage,
            correctAnswers = summary.correctAnswers,
            totalQuestions = summary.totalQuestions
        )
        pdpQuizResultDao.insertQuizResult(entity)
        return summary
    }

    override fun getLatestPreTestResult(): Flow<PdpQuizResultEntity?> {
        return pdpQuizResultDao.getLatestPreTestResult()
    }

    override fun getLatestPostTestResult(): Flow<PdpQuizResultEntity?> {
        return pdpQuizResultDao.getLatestPostTestResult()
    }
}
