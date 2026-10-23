package com.habitlane.app.domain.repository

import com.habitlane.app.data.local.entity.CareLog
import com.habitlane.app.data.local.entity.CareProtocol
import kotlinx.coroutines.flow.Flow

interface CareRepository {
    fun getAllProtocolsFlow(): Flow<List<CareProtocol>>
    suspend fun getProtocolById(id: Long): CareProtocol?
    suspend fun insertProtocol(protocol: CareProtocol): Long
    suspend fun updateProtocol(protocol: CareProtocol): Int
    suspend fun deleteProtocol(protocol: CareProtocol): Int

    suspend fun logCareCompletion(protocolId: Long, timestamp: Long = System.currentTimeMillis()): Long
    suspend fun toggleCareCompletion(protocolId: Long, timestamp: Long = System.currentTimeMillis()): Boolean
    suspend fun deleteLogForDate(protocolId: Long, startOfDay: Long, endOfDay: Long)
    fun isCompletedOnDateFlow(protocolId: Long, startOfDay: Long, endOfDay: Long): Flow<Boolean>
    suspend fun isCompletedOnDate(protocolId: Long, startOfDay: Long, endOfDay: Long): Boolean
    fun getCareLogsForProtocolFlow(protocolId: Long): Flow<List<CareLog>>
    suspend fun deleteCareLog(careLog: CareLog): Int
}
