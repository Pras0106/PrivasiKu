package com.privasiku

import com.privasiku.core.engine.PdpImpactTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PdpImpactTrackerTest {

    private lateinit var tracker: PdpImpactTracker

    @Before
    fun setUp() {
        tracker = PdpImpactTracker()
    }

    @Test
    fun `pre-test and post-test questions must be distinct and non-overlapping`() {
        val preQuestions = tracker.getPreTestQuestions()
        val postQuestions = tracker.getPostTestQuestions()

        assertEquals(5, preQuestions.size)
        assertEquals(5, postQuestions.size)

        // Verify questions text are completely different
        for (i in 0 until 5) {
            assertNotEquals(preQuestions[i].question, postQuestions[i].question)
        }
    }

    @Test
    fun `evaluateQuiz for pre-test should calculate correct percentage against pre-test questions`() {
        val preQuestions = tracker.getPreTestQuestions()
        val userAnswers = mapOf(
            preQuestions[0].id to preQuestions[0].correctIndex,
            preQuestions[1].id to preQuestions[1].correctIndex,
            preQuestions[2].id to preQuestions[2].correctIndex
        ) // 3 out of 5 correct = 60%

        val summary = tracker.evaluateQuiz(userAnswers, isPostTest = false)

        assertEquals(5, summary.totalQuestions)
        assertEquals(3, summary.correctAnswers)
        assertEquals(60, summary.scorePercentage)
    }

    @Test
    fun `evaluateQuiz for post-test should calculate correct percentage against post-test questions`() {
        val postQuestions = tracker.getPostTestQuestions()
        val userAnswers = postQuestions.associate { it.id to it.correctIndex } // 5 out of 5 = 100%

        val summary = tracker.evaluateQuiz(userAnswers, isPostTest = true)

        assertEquals(5, summary.totalQuestions)
        assertEquals(5, summary.correctAnswers)
        assertEquals(100, summary.scorePercentage)
    }

    @Test
    fun `calculateImprovement should return positive delta when post-test score improves`() {
        val preScore = 60
        val postScore = 100
        val delta = tracker.calculateImprovement(preScore, postScore)
        assertEquals(40, delta)
    }
}
