package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitlane.app.data.local.entity.TimeBlock
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeBlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeBlock(timeBlock: TimeBlock): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimeBlocks(timeBlocks: List<TimeBlock>): List<Long>

    @Update
    suspend fun updateTimeBlock(timeBlock: TimeBlock): Int

    @Delete
    suspend fun deleteTimeBlock(timeBlock: TimeBlock): Int

    @Query("SELECT * FROM time_blocks WHERE id = :id")
    suspend fun getTimeBlockById(id: Long): TimeBlock?

    @Query(
        """
        SELECT * FROM time_blocks 
        WHERE startTimestamp <= :end AND endTimestamp >= :start 
        ORDER BY startTimestamp ASC
        """
    )
    fun getTimeBlocksInRangeFlow(start: Long, end: Long): Flow<List<TimeBlock>>

    @Query(
        """
        SELECT * FROM time_blocks 
        WHERE startTimestamp <= :end AND endTimestamp >= :start 
        ORDER BY startTimestamp ASC
        """
    )
    fun getTimeBlocksForDateFlow(start: Long, end: Long): Flow<List<TimeBlock>> = getTimeBlocksInRangeFlow(start, end)

    @Query("DELETE FROM time_blocks WHERE id = :id")
    suspend fun deleteTimeBlockById(id: Long): Int

    @Query("SELECT * FROM time_blocks ORDER BY startTimestamp ASC")
    fun getAllTimeBlocksFlow(): Flow<List<TimeBlock>>

    @Query("DELETE FROM time_blocks WHERE isLocalOnly = 0 AND startTimestamp <= :end AND endTimestamp >= :start")
    suspend fun deleteExternalBlocksInRange(start: Long, end: Long): Int
}
