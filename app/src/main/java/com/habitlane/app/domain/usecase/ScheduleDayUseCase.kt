package com.habitlane.app.domain.usecase

import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.domain.engine.SmartTimeBlockEngine
import com.habitlane.app.domain.repository.TaskRepository
import com.habitlane.app.domain.repository.TimeBlockRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

class ScheduleDayUseCase(
    private val taskRepository: TaskRepository,
    private val timeBlockRepository: TimeBlockRepository,
    private val engine: SmartTimeBlockEngine = SmartTimeBlockEngine()
) {

    suspend operator fun invoke(
        date: LocalDate = LocalDate.now(),
        bufferMinutes: Int = SmartTimeBlockEngine.DEFAULT_BUFFER_MINUTES,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<TaskItem> {
        val (dayStart, dayEnd) = SmartTimeBlockEngine.getDefaultDayBounds(date, zoneId)

        // 1. Fetch fixed blocks (calendar events & in-app fixed commitments) for the day
        // Exclude all-day, TBD, or ultra-long (>6h) blocks so they don't consume all scheduling gaps
        val allBlocks = timeBlockRepository.getTimeBlocksInRangeFlow(dayStart, dayEnd).first()
        val fixedBlocks = allBlocks.filter { block ->
            val durationMinutes = (block.endTimestamp - block.startTimestamp) / 60_000L
            val hasTbd = block.title.contains("Time TBD", ignoreCase = true) || block.title.contains("TBD", ignoreCase = true)
            val hasAllDay = block.title.contains("All-Day", ignoreCase = true) || block.title.contains("All Day", ignoreCase = true)
            durationMinutes < 360L && !hasTbd && !hasAllDay
        }

        // 2. Fetch pending (uncompleted) tasks
        val pendingTasks = taskRepository.getPendingTasksFlow().first()

        // 3. Find free gaps in the schedule
        val freeGaps = engine.findFreeGaps(
            fixedBlocks = fixedBlocks,
            dayStart = dayStart,
            dayEnd = dayEnd,
            bufferMinutes = bufferMinutes
        )

        // 4. Auto-schedule tasks into the available gaps
        val scheduledTasks = engine.autoScheduleTasks(
            tasks = pendingTasks,
            availableGaps = freeGaps,
            bufferMinutes = bufferMinutes
        )

        // 5. Only update tasks in the repository whose scheduledTime actually changed
        val originalById = pendingTasks.associateBy { it.id }
        scheduledTasks.forEach { task ->
            val previousTime = originalById[task.id]?.scheduledTime
            if (task.scheduledTime != null && task.scheduledTime != previousTime) {
                taskRepository.updateTask(task)
            }
        }

        return scheduledTasks
    }

    /**
     * Shifts remaining tasks when the user is running late or routines are pushed forward.
     */
    suspend fun shiftRemainingDay(
        shiftMinutes: Int,
        currentTimestamp: Long = System.currentTimeMillis(),
        date: LocalDate = LocalDate.now(),
        bufferMinutes: Int = SmartTimeBlockEngine.DEFAULT_BUFFER_MINUTES,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<TaskItem> {
        val (dayStart, dayEnd) = SmartTimeBlockEngine.getDefaultDayBounds(date, zoneId)
        val fixedBlocks = timeBlockRepository.getTimeBlocksInRangeFlow(dayStart, dayEnd).first()
        val allTasks = taskRepository.getAllTasksFlow().first()
        val originalById = allTasks.associateBy { it.id }

        val shiftedTasks = engine.shiftRemainingDay(
            tasks = allTasks,
            currentTimestamp = currentTimestamp,
            shiftMinutes = shiftMinutes,
            fixedBlocks = fixedBlocks,
            dayEnd = dayEnd,
            bufferMinutes = bufferMinutes
        )

        shiftedTasks.forEach { task ->
            if (task.scheduledTime != originalById[task.id]?.scheduledTime) {
                taskRepository.updateTask(task)
            }
        }

        return shiftedTasks
    }
}
