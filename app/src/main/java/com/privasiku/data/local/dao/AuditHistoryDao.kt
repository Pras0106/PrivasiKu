package com.privasiku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.privasiku.data.local.entity.AuditRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditRecord(record: AuditRecordEntity): Long

    @Query("SELECT * FROM audit_records ORDER BY timestamp DESC LIMIT 1")
    fun getLatestAuditRecord(): Flow<AuditRecordEntity?>

    @Query("SELECT * FROM audit_records ORDER BY timestamp DESC")
    fun getAllAuditRecords(): Flow<List<AuditRecordEntity>>

    @Query("DELETE FROM audit_records")
    suspend fun clearHistory()
}
