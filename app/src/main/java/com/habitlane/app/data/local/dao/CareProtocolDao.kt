package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitlane.app.data.local.entity.CareLog
import com.habitlane.app.data.local.entity.CareProtocol
import kotlinx.coroutines.flow.Flow

@Dao
interface CareProtocolDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProtocol(protocol: CareProtocol): Long

    @Update
    suspend fun updateProtocol(protocol: CareProtocol): Int

    @Delete
    suspend fun deleteProtocol(protocol: CareProtocol): Int

    @Query("SELECT * FROM care_protocols WHERE id = :id")
    suspend fun getProtocolById(id: Long): CareProtocol?

    @Query("SELECT * FROM care_protocols ORDER BY id ASC")
    fun getAllProtocolsFlow(): Flow<List<CareProtocol>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun logCareCompletion(careLog: CareLog): Long

    @Query(
        """
        SELECT COUNT(*) > 0 FROM care_logs 
        WHERE protocolId = :protocolId 
          AND completedAtTimestamp >= :startOfDay 
          AND completedAtTimestamp <= :endOfDay
        """
    )
    fun isCompletedOnDateFlow(protocolId: Long, startOfDay: Long, endOfDay: Long): Flow<Boolean>

    @Query(
        """
        SELECT COUNT(*) > 0 FROM care_logs 
        WHERE protocolId = :protocolId 
          AND completedAtTimestamp >= :startOfDay 
          AND completedAtTimestamp <= :endOfDay
        """
    )
    suspend fun isCompletedOnDate(protocolId: Long, startOfDay: Long, endOfDay: Long): Boolean

    @Query("SELECT * FROM care_logs WHERE protocolId = :protocolId ORDER BY completedAtTimestamp DESC")
    fun getCareLogsForProtocolFlow(protocolId: Long): Flow<List<CareLog>>

    @Query("SELECT * FROM care_logs WHERE completedAtTimestamp >= :startOfDay AND completedAtTimestamp <= :endOfDay")
    fun getLogsForDateFlow(startOfDay: Long, endOfDay: Long): Flow<List<CareLog>>

    @Query("SELECT * FROM care_logs WHERE protocolId = :protocolId AND completedAtTimestamp >= :startOfDay AND completedAtTimestamp <= :endOfDay LIMIT 1")
    suspend fun getLogForProtocolOnDate(protocolId: Long, startOfDay: Long, endOfDay: Long): CareLog?

    @Query("DELETE FROM care_logs WHERE protocolId = :protocolId AND completedAtTimestamp >= :startOfDay AND completedAtTimestamp <= :endOfDay")
    suspend fun deleteLogForDate(protocolId: Long, startOfDay: Long, endOfDay: Long)

    @Delete
    suspend fun deleteCareLog(careLog: CareLog): Int
}
