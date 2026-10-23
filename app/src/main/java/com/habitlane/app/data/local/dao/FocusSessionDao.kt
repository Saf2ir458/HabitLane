package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habitlane.app.data.local.entity.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSession): Long

    @Query("SELECT * FROM focus_sessions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp ASC")
    fun getSessionsInRangeFlow(startTime: Long, endTime: Long): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp ASC")
    fun getAllSessionsFlow(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions ORDER BY timestamp ASC")
    suspend fun getAllSessions(): List<FocusSession>
}
