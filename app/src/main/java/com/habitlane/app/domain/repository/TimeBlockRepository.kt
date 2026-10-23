package com.habitlane.app.domain.repository

import com.habitlane.app.data.local.entity.TimeBlock
import kotlinx.coroutines.flow.Flow

interface TimeBlockRepository {
    fun getAllTimeBlocksFlow(): Flow<List<TimeBlock>>
    fun getTimeBlocksInRangeFlow(start: Long, end: Long): Flow<List<TimeBlock>>
    fun getTimeBlocksForDateFlow(start: Long, end: Long): Flow<List<TimeBlock>> = getTimeBlocksInRangeFlow(start, end)
    suspend fun getTimeBlockById(id: Long): TimeBlock?
    suspend fun insertTimeBlock(timeBlock: TimeBlock): Long
    suspend fun insertTimeBlocks(timeBlocks: List<TimeBlock>): List<Long>
    suspend fun updateTimeBlock(timeBlock: TimeBlock): Int
    suspend fun deleteTimeBlock(timeBlock: TimeBlock): Int
    suspend fun deleteTimeBlockById(id: Long): Int
    suspend fun deleteExternalBlocksInRange(start: Long, end: Long): Int
}
