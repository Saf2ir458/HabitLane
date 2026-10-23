package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitlane.app.data.local.entity.TaskSet
import kotlinx.coroutines.flow.Flow

data class TaskSetWithTaskCount(
    @Embedded val taskSet: TaskSet,
    val taskCount: Int
)

@Dao
interface TaskSetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskSet(taskSet: TaskSet): Long

    @Update
    suspend fun updateTaskSet(taskSet: TaskSet): Int

    @Delete
    suspend fun deleteTaskSet(taskSet: TaskSet): Int

    @Query("SELECT * FROM task_sets WHERE id = :id")
    suspend fun getTaskSetById(id: Long): TaskSet?

    @Query("SELECT * FROM task_sets ORDER BY id ASC")
    fun getAllTaskSetsFlow(): Flow<List<TaskSet>>

    @Query(
        """
        SELECT 
            task_sets.id AS id,
            task_sets.name AS name,
            task_sets.iconName AS iconName,
            task_sets.colorHex AS colorHex,
            task_sets.isWorkOrStudy AS isWorkOrStudy,
            COUNT(tasks.id) AS taskCount
        FROM task_sets
        LEFT JOIN tasks ON task_sets.id = tasks.taskSetId AND tasks.isCompleted = 0
        GROUP BY task_sets.id
        ORDER BY task_sets.id ASC
        """
    )
    fun getSetsWithTaskCountsFlow(): Flow<List<TaskSetWithTaskCount>>
}
