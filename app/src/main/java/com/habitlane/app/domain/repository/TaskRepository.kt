package com.habitlane.app.domain.repository

import com.habitlane.app.data.local.dao.TaskSetWithTaskCount
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasksFlow(): Flow<List<TaskItem>>
    fun getTasksForDateFlow(dateTimestamp: Long): Flow<List<TaskItem>>
    fun getTasksForDateRangeFlow(startOfDay: Long?, endOfDay: Long?): Flow<List<TaskItem>>
    fun getTasksBySetFlow(taskSetId: Long): Flow<List<TaskItem>>
    fun getPendingTasksFlow(): Flow<List<TaskItem>>
    suspend fun getTaskById(id: Long): TaskItem?
    suspend fun insertTask(task: TaskItem): Long
    suspend fun updateTask(task: TaskItem): Int
    suspend fun deleteTask(task: TaskItem): Int

    // TaskSet operations
    fun getAllTaskSetsFlow(): Flow<List<TaskSet>>
    fun getSetsWithTaskCountsFlow(): Flow<List<TaskSetWithTaskCount>>
    suspend fun getTaskSetById(id: Long): TaskSet?
    suspend fun insertTaskSet(taskSet: TaskSet): Long
    suspend fun updateTaskSet(taskSet: TaskSet): Int
    suspend fun deleteTaskSet(taskSet: TaskSet): Int
}
