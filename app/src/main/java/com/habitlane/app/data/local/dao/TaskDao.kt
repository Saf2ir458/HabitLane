package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitlane.app.data.local.entity.TaskItem
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem): Long

    @Update
    suspend fun updateTask(task: TaskItem): Int

    @Delete
    suspend fun deleteTask(task: TaskItem): Int

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): TaskItem?

    @Query(
        """
        SELECT * FROM tasks 
        WHERE (:startOfDay IS NULL OR scheduledTime >= :startOfDay) 
          AND (:endOfDay IS NULL OR scheduledTime <= :endOfDay)
        ORDER BY priority DESC, scheduledTime ASC
        """
    )
    fun getTasksForDateRangeFlow(startOfDay: Long?, endOfDay: Long?): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE taskSetId = :taskSetId ORDER BY priority DESC, id ASC")
    fun getTasksBySetFlow(taskSetId: Long): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, scheduledTime ASC")
    fun getPendingTasksFlow(): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks ORDER BY priority DESC, id ASC")
    fun getAllTasksFlow(): Flow<List<TaskItem>>
}
