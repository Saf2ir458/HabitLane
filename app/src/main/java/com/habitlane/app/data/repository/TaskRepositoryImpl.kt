package com.habitlane.app.data.repository

import com.habitlane.app.data.local.dao.TaskDao
import com.habitlane.app.data.local.dao.TaskSetDao
import com.habitlane.app.data.local.dao.TaskSetWithTaskCount
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import com.habitlane.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val taskSetDao: TaskSetDao
) : TaskRepository {

    override fun getAllTasksFlow(): Flow<List<TaskItem>> = taskDao.getAllTasksFlow()

    override fun getTasksForDateFlow(dateTimestamp: Long): Flow<List<TaskItem>> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = dateTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        val endOfDay = startOfDay + 86_400_000L - 1L
        return taskDao.getTasksForDateRangeFlow(startOfDay, endOfDay)
    }

    override fun getTasksForDateRangeFlow(startOfDay: Long?, endOfDay: Long?): Flow<List<TaskItem>> {
        return taskDao.getTasksForDateRangeFlow(startOfDay, endOfDay)
    }

    override fun getTasksBySetFlow(taskSetId: Long): Flow<List<TaskItem>> {
        return taskDao.getTasksBySetFlow(taskSetId)
    }

    override fun getPendingTasksFlow(): Flow<List<TaskItem>> {
        return taskDao.getPendingTasksFlow()
    }

    override suspend fun getTaskById(id: Long): TaskItem? = taskDao.getTaskById(id)

    override suspend fun insertTask(task: TaskItem): Long = taskDao.insertTask(task)

    override suspend fun updateTask(task: TaskItem): Int = taskDao.updateTask(task)

    override suspend fun deleteTask(task: TaskItem): Int = taskDao.deleteTask(task)

    // TaskSet operations
    override fun getAllTaskSetsFlow(): Flow<List<TaskSet>> = taskSetDao.getAllTaskSetsFlow()

    override fun getSetsWithTaskCountsFlow(): Flow<List<TaskSetWithTaskCount>> {
        return taskSetDao.getSetsWithTaskCountsFlow()
    }

    override suspend fun getTaskSetById(id: Long): TaskSet? = taskSetDao.getTaskSetById(id)

    override suspend fun insertTaskSet(taskSet: TaskSet): Long = taskSetDao.insertTaskSet(taskSet)

    override suspend fun updateTaskSet(taskSet: TaskSet): Int = taskSetDao.updateTaskSet(taskSet)

    override suspend fun deleteTaskSet(taskSet: TaskSet): Int = taskSetDao.deleteTaskSet(taskSet)
}
