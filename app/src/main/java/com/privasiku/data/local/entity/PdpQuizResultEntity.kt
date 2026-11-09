package com.privasiku.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdp_quiz_results")
data class PdpQuizResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val isPostTest: Boolean,
    val scorePercentage: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)
