package com.habitlane.app.domain.engine

import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class TimeGap(
    val startTimestamp: Long,
    val endTimestamp: Long
) {
    val durationMinutes: Long
        get() = (endTimestamp - startTimestamp) / 60_000L
}

class SmartTimeBlockEngine {

    companion object {
        const val DEFAULT_BUFFER_MINUTES = 5
        const val DEFAULT_START_HOUR = 8
        const val DEFAULT_START_MINUTE = 0
        const val DEFAULT_END_HOUR = 22
        const val DEFAULT_END_MINUTE = 0

        fun getDefaultDayBounds(
            date: LocalDate = LocalDate.now(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Pair<Long, Long> {
            val startDateTime = LocalDateTime.of(date, LocalTime.of(DEFAULT_START_HOUR, DEFAULT_START_MINUTE))
            val endDateTime = LocalDateTime.of(date, LocalTime.of(DEFAULT_END_HOUR, DEFAULT_END_MINUTE))
            val startMillis = startDateTime.atZone(zoneId).toInstant().toEpochMilli()
            val endMillis = endDateTime.atZone(zoneId).toInstant().toEpochMilli()
            return Pair(startMillis, endMillis)
        }
    }

    /**
     * Identifies all non-overlapping open intervals (gaps) within [dayStart, dayEnd]
     * where no fixed block is scheduled.
     */
    fun findFreeGaps(
        fixedBlocks: List<TimeBlock>,
        dayStart: Long,
        dayEnd: Long,
        bufferMinutes: Int = 0
    ): List<TimeGap> {
        if (dayStart >= dayEnd) return emptyList()

        val bufferMillis = bufferMinutes * 60_000L

        // Filter and clamp fixed blocks to the day window [dayStart, dayEnd]
        val clampedBlocks = fixedBlocks.mapNotNull { block ->
            val start = maxOf(block.startTimestamp, dayStart)
            val end = minOf(block.endTimestamp, dayEnd)
            if (start < end) Pair(start, end) else null
        }.sortedWith(compareBy({ it.first }, { it.second }))

        // Merge overlapping or adjacent blocks
        val mergedBlocks = mutableListOf<Pair<Long, Long>>()
        for (block in clampedBlocks) {
            if (mergedBlocks.isEmpty()) {
                mergedBlocks.add(block)
            } else {
                val last = mergedBlocks.last()
                if (block.first <= last.second) {
                    mergedBlocks[mergedBlocks.lastIndex] = Pair(last.first, maxOf(last.second, block.second))
                } else {
                    mergedBlocks.add(block)
                }
            }
        }

        // Identify free gaps
        val gaps = mutableListOf<TimeGap>()
        var pointer = dayStart

        for (block in mergedBlocks) {
            if (block.first > pointer) {
                val gapEnd = block.first
                if (gapEnd > pointer) {
                    gaps.add(TimeGap(startTimestamp = pointer, endTimestamp = gapEnd))
                }
            }
            pointer = maxOf(pointer, block.second)
        }

        if (pointer < dayEnd) {
            gaps.add(TimeGap(startTimestamp = pointer, endTimestamp = dayEnd))
        }

        return gaps
    }

    /**
     * Fits uncompleted candidate tasks into available gaps, prioritizing high priority tasks.
     * Returns a list of updated TaskItems with their newly computed scheduledTime.
     */
    fun autoScheduleTasks(
        tasks: List<TaskItem>,
        availableGaps: List<TimeGap>,
        bufferMinutes: Int = DEFAULT_BUFFER_MINUTES
    ): List<TaskItem> {
        val bufferMillis = bufferMinutes * 60_000L

        // Prioritize uncompleted tasks: priority descending (3=High, 2=Med, 1=Low), then duration descending
        val pendingTasks = tasks.filter { !it.isCompleted }
            .sortedWith(
                compareByDescending<TaskItem> { it.priority }
                    .thenByDescending { it.durationMinutes }
            )

        val scheduledResults = mutableMapOf<Long, Long>() // taskId -> scheduledStartTime
        val remainingGaps = availableGaps.map { TimeGap(it.startTimestamp, it.endTimestamp) }.toMutableList()

        for (task in pendingTasks) {
            val taskDurationMillis = task.durationMinutes * 60_000L

            for (i in remainingGaps.indices) {
                val gap = remainingGaps[i]
                val gapDuration = gap.endTimestamp - gap.startTimestamp

                if (gapDuration >= taskDurationMillis) {
                    val scheduledTime = gap.startTimestamp
                    scheduledResults[task.id] = scheduledTime

                    val nextStart = scheduledTime + taskDurationMillis + bufferMillis
                    if (nextStart < gap.endTimestamp) {
                        // Update gap with remaining space
                        remainingGaps[i] = TimeGap(nextStart, gap.endTimestamp)
                    } else {
                        // Gap is exhausted
                        remainingGaps[i] = TimeGap(gap.endTimestamp, gap.endTimestamp)
                    }
                    break
                }
            }
        }

        // Return updated task list with new scheduledTime
        return tasks.map { task ->
            val newTime = scheduledResults[task.id]
            if (newTime != null) {
                task.copy(scheduledTime = newTime)
            } else {
                task
            }
        }
    }

    /**
     * Shifts all uncompleted tasks scheduled after currentTimestamp forward by shiftMinutes,
     * ensuring no collisions with fixed commitments and maintaining proper buffer spacing.
     */
    fun shiftRemainingDay(
        tasks: List<TaskItem>,
        currentTimestamp: Long,
        shiftMinutes: Int,
        fixedBlocks: List<TimeBlock> = emptyList(),
        dayEnd: Long = Long.MAX_VALUE,
        bufferMinutes: Int = DEFAULT_BUFFER_MINUTES
    ): List<TaskItem> {
        if (shiftMinutes <= 0 && fixedBlocks.isEmpty()) return tasks

        val shiftMillis = shiftMinutes * 60_000L
        val bufferMillis = bufferMinutes * 60_000L

        val sortedFixedBlocks = fixedBlocks
            .filter { it.endTimestamp > currentTimestamp }
            .sortedBy { it.startTimestamp }

        // Partition tasks into those to shift and those to keep as-is
        val (toShift, keepAsIs) = tasks.partition { task ->
            !task.isCompleted && task.scheduledTime != null && task.scheduledTime > currentTimestamp
        }

        val sortedToShift = toShift.sortedBy { it.scheduledTime }
        val shiftedTasks = mutableListOf<TaskItem>()
        var timelineCursor = currentTimestamp

        for (task in sortedToShift) {
            val taskDurationMillis = task.durationMinutes * 60_000L
            var candidateStart = maxOf(task.scheduledTime!! + shiftMillis, timelineCursor)

            // Adjust candidateStart if it collides with any fixed block
            var hasCollision = true
            while (hasCollision) {
                hasCollision = false
                val candidateEnd = candidateStart + taskDurationMillis

                for (block in sortedFixedBlocks) {
                    if (candidateStart < block.endTimestamp && candidateEnd > block.startTimestamp) {
                        // Collision detected, jump past this fixed block
                        candidateStart = block.endTimestamp + bufferMillis
                        hasCollision = true
                        break
                    }
                }
            }

            if (candidateStart + taskDurationMillis <= dayEnd) {
                shiftedTasks.add(task.copy(scheduledTime = candidateStart))
                timelineCursor = candidateStart + taskDurationMillis + bufferMillis
            } else {
                // If it exceeds dayEnd, keep it scheduled at candidateStart or as desired
                shiftedTasks.add(task.copy(scheduledTime = candidateStart))
                timelineCursor = candidateStart + taskDurationMillis + bufferMillis
            }
        }

        val shiftedMap = shiftedTasks.associateBy { it.id }
        return tasks.map { original ->
            shiftedMap[original.id] ?: original
        }
    }
}
