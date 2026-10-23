package com.habitlane.app.data.repository

import com.habitlane.app.data.local.dao.TimeBlockDao
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.domain.repository.TimeBlockRepository
import kotlinx.coroutines.flow.Flow

class TimeBlockRepositoryImpl(
    private val timeBlockDao: TimeBlockDao
) : TimeBlockRepository {

    override fun getAllTimeBlocksFlow(): Flow<List<TimeBlock>> = timeBlockDao.getAllTimeBlocksFlow()

    override fun getTimeBlocksInRangeFlow(start: Long, end: Long): Flow<List<TimeBlock>> {
        return timeBlockDao.getTimeBlocksInRangeFlow(start, end)
    }

    override suspend fun getTimeBlockById(id: Long): TimeBlock? = timeBlockDao.getTimeBlockById(id)

    override suspend fun insertTimeBlock(timeBlock: TimeBlock): Long = timeBlockDao.insertTimeBlock(timeBlock)

    override suspend fun insertTimeBlocks(timeBlocks: List<TimeBlock>): List<Long> {
        return timeBlockDao.insertTimeBlocks(timeBlocks)
    }

    override suspend fun updateTimeBlock(timeBlock: TimeBlock): Int = timeBlockDao.updateTimeBlock(timeBlock)

    override suspend fun deleteTimeBlock(timeBlock: TimeBlock): Int = timeBlockDao.deleteTimeBlock(timeBlock)

    override suspend fun deleteTimeBlockById(id: Long): Int = timeBlockDao.deleteTimeBlockById(id)

    override suspend fun deleteExternalBlocksInRange(start: Long, end: Long): Int {
        return timeBlockDao.deleteExternalBlocksInRange(start, end)
    }
}
