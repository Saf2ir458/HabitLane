package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habitlane.app.data.local.entity.HabitLog
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {

    @Query("SELECT * FROM habit_logs")
    fun getAllLogsFlow(): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE completedDate >= :dayStart AND completedDate <= :dayEnd")
    fun getLogsForDateFlow(dayStart: Long, dayEnd: Long): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId")
    fun getLogsForHabitFlow(habitId: Long): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND completedDate >= :dayStart AND completedDate <= :dayEnd LIMIT 1")
    suspend fun getLogForHabitOnDate(habitId: Long, dayStart: Long, dayEnd: Long): HabitLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HabitLog): Long

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND completedDate >= :dayStart AND completedDate <= :dayEnd")
    suspend fun deleteLogForDate(habitId: Long, dayStart: Long, dayEnd: Long)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)
}
