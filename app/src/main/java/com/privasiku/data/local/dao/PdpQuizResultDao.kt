package com.privasiku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.privasiku.data.local.entity.PdpQuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PdpQuizResultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: PdpQuizResultEntity): Long

    @Query("SELECT * FROM pdp_quiz_results WHERE isPostTest = 0 ORDER BY timestamp DESC LIMIT 1")
    fun getLatestPreTestResult(): Flow<PdpQuizResultEntity?>

    @Query("SELECT * FROM pdp_quiz_results WHERE isPostTest = 1 ORDER BY timestamp DESC LIMIT 1")
    fun getLatestPostTestResult(): Flow<PdpQuizResultEntity?>

    @Query("SELECT * FROM pdp_quiz_results ORDER BY timestamp DESC")
    fun getAllQuizResults(): Flow<List<PdpQuizResultEntity>>
}
