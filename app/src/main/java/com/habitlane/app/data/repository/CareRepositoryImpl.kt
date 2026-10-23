package com.habitlane.app.data.repository

import com.habitlane.app.data.local.dao.CareProtocolDao
import com.habitlane.app.data.local.entity.CareLog
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.domain.repository.CareRepository
import kotlinx.coroutines.flow.Flow

class CareRepositoryImpl(
    private val careProtocolDao: CareProtocolDao
) : CareRepository {

    override fun getAllProtocolsFlow(): Flow<List<CareProtocol>> = careProtocolDao.getAllProtocolsFlow()

    override suspend fun getProtocolById(id: Long): CareProtocol? = careProtocolDao.getProtocolById(id)

    override suspend fun insertProtocol(protocol: CareProtocol): Long {
        return careProtocolDao.insertProtocol(protocol)
    }

    override suspend fun updateProtocol(protocol: CareProtocol): Int {
        return careProtocolDao.updateProtocol(protocol)
    }

    override suspend fun deleteProtocol(protocol: CareProtocol): Int {
        return careProtocolDao.deleteProtocol(protocol)
    }

    override suspend fun logCareCompletion(protocolId: Long, timestamp: Long): Long {
        val careLog = CareLog(
            protocolId = protocolId,
            completedAtTimestamp = timestamp
        )
        return careProtocolDao.logCareCompletion(careLog)
    }

    override suspend fun toggleCareCompletion(protocolId: Long, timestamp: Long): Boolean {
        val today = java.time.LocalDate.now()
        val zoneId = java.time.ZoneId.systemDefault()
        val startOfDay = java.time.LocalDateTime.of(today, java.time.LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
        val endOfDay = java.time.LocalDateTime.of(today, java.time.LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()
        val existing = careProtocolDao.getLogForProtocolOnDate(protocolId, startOfDay, endOfDay)
        return if (existing != null) {
            careProtocolDao.deleteLogForDate(protocolId, startOfDay, endOfDay)
            false
        } else {
            careProtocolDao.logCareCompletion(CareLog(protocolId = protocolId, completedAtTimestamp = timestamp))
            true
        }
    }

    override suspend fun deleteLogForDate(protocolId: Long, startOfDay: Long, endOfDay: Long) {
        careProtocolDao.deleteLogForDate(protocolId, startOfDay, endOfDay)
    }

    override fun isCompletedOnDateFlow(
        protocolId: Long,
        startOfDay: Long,
        endOfDay: Long
    ): Flow<Boolean> {
        return careProtocolDao.isCompletedOnDateFlow(protocolId, startOfDay, endOfDay)
    }

    override suspend fun isCompletedOnDate(
        protocolId: Long,
        startOfDay: Long,
        endOfDay: Long
    ): Boolean {
        return careProtocolDao.isCompletedOnDate(protocolId, startOfDay, endOfDay)
    }

    override fun getCareLogsForProtocolFlow(protocolId: Long): Flow<List<CareLog>> {
        return careProtocolDao.getCareLogsForProtocolFlow(protocolId)
    }

    override suspend fun deleteCareLog(careLog: CareLog): Int {
        return careProtocolDao.deleteCareLog(careLog)
    }
}
