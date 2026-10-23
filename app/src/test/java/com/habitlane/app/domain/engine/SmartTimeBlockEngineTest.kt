package com.habitlane.app.domain.engine

import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class SmartTimeBlockEngineTest {

    private lateinit var engine: SmartTimeBlockEngine
    private val zoneId = ZoneId.of("UTC")
    private val testDate = LocalDate.of(2026, 10, 22)

    private fun timeMillis(hour: Int, minute: Int = 0): Long {
        return LocalDateTime.of(testDate.year, testDate.month, testDate.dayOfMonth, hour, minute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    @Before
    fun setUp() {
        engine = SmartTimeBlockEngine()
    }

    @Test
    fun test1_fitTasksInTwoHourFreeGap() {
        // Gap between 10:00 and 12:00 (120 minutes)
        val gapStart = timeMillis(10, 0)
        val gapEnd = timeMillis(12, 0)
        val gaps = listOf(TimeGap(gapStart, gapEnd))

        // 45-min math task (High priority) & 20-min work task (Medium priority)
        val mathTask = TaskItem(
            id = 1,
            title = "Math Assignment",
            durationMinutes = 45,
            priority = 3 // High
        )
        val workTask = TaskItem(
            id = 2,
            title = "Work Standup Prep",
            durationMinutes = 20,
            priority = 2 // Medium
        )

        val scheduled = engine.autoScheduleTasks(
            tasks = listOf(mathTask, workTask),
            availableGaps = gaps,
            bufferMinutes = 5
        )

        val scheduledMath = scheduled.find { it.id == 1L }
        val scheduledWork = scheduled.find { it.id == 2L }

        assertNotNull(scheduledMath?.scheduledTime)
        assertNotNull(scheduledWork?.scheduledTime)

        // Math task starts at beginning of gap: 10:00
        assertEquals(gapStart, scheduledMath!!.scheduledTime)

        // Math task duration: 45m + 5m buffer = 50m -> Work task starts at 10:50
        val expectedWorkStart = gapStart + (50 * 60_000L)
        assertEquals(expectedWorkStart, scheduledWork!!.scheduledTime)

        // Work task ends at 10:50 + 20m = 11:10, well before gap end at 12:00
        val workEnd = scheduledWork.scheduledTime!! + (20 * 60_000L)
        assertTrue(workEnd <= gapEnd)
    }

    @Test
    fun test2_inAppBlocksAreNeverOverlapped() {
        val dayStart = timeMillis(8, 0)
        val dayEnd = timeMillis(22, 0)

        // In-app commitment: "Play chess" from 21:00 to 22:00
        val chessBlock = TimeBlock(
            id = 101,
            title = "Play chess",
            startTimestamp = timeMillis(21, 0),
            endTimestamp = timeMillis(22, 0),
            isLocalOnly = true,
            colorHex = "#10B981"
        )

        // Another commitment: Team Sync from 12:00 to 13:00
        val syncBlock = TimeBlock(
            id = 102,
            title = "Team Sync",
            startTimestamp = timeMillis(12, 0),
            endTimestamp = timeMillis(13, 0),
            isLocalOnly = false,
            colorHex = "#06B6D4"
        )

        val fixedBlocks = listOf(syncBlock, chessBlock)
        val freeGaps = engine.findFreeGaps(
            fixedBlocks = fixedBlocks,
            dayStart = dayStart,
            dayEnd = dayEnd,
            bufferMinutes = 5
        )

        // Three candidate tasks
        val tasks = listOf(
            TaskItem(id = 1, title = "Reading Chapter", durationMinutes = 50, priority = 3),
            TaskItem(id = 2, title = "Gym Workout", durationMinutes = 60, priority = 3),
            TaskItem(id = 3, title = "Late Review", durationMinutes = 45, priority = 2)
        )

        val scheduledTasks = engine.autoScheduleTasks(
            tasks = tasks,
            availableGaps = freeGaps,
            bufferMinutes = 5
        )

        val chessStart = timeMillis(21, 0)
        val chessEnd = timeMillis(22, 0)

        // Verify that NO task's execution interval [scheduledTime, scheduledTime + duration]
        // intersects with the chess block [21:00, 22:00]
        for (task in scheduledTasks) {
            val start = task.scheduledTime ?: continue
            val end = start + (task.durationMinutes * 60_000L)

            val overlapsWithChess = (start < chessEnd) && (end > chessStart)
            assertFalse(
                "Task '${task.title}' ($start..$end) overlapped with Play Chess ($chessStart..$chessEnd)!",
                overlapsWithChess
            )
        }
    }

    @Test
    fun test3_shiftRemainingDayWithDelay() {
        // Current time is 13:30
        val currentTimestamp = timeMillis(13, 30)

        // Task 1 was scheduled at 14:00 (duration 30m)
        val task1 = TaskItem(
            id = 1,
            title = "Write report",
            durationMinutes = 30,
            scheduledTime = timeMillis(14, 0),
            isCompleted = false
        )

        // Task 2 was scheduled at 14:45 (duration 30m)
        val task2 = TaskItem(
            id = 2,
            title = "Call client",
            durationMinutes = 30,
            scheduledTime = timeMillis(14, 45),
            isCompleted = false
        )

        // Fixed commitment from 15:30 to 16:30 (e.g. Doctor appointment)
        val fixedBlock = TimeBlock(
            id = 201,
            title = "Doctor Appointment",
            startTimestamp = timeMillis(15, 30),
            endTimestamp = timeMillis(16, 30),
            isLocalOnly = false,
            colorHex = "#F59E0B"
        )

        // Shift by +30 minutes
        val shifted = engine.shiftRemainingDay(
            tasks = listOf(task1, task2),
            currentTimestamp = currentTimestamp,
            shiftMinutes = 30,
            fixedBlocks = listOf(fixedBlock),
            bufferMinutes = 5
        )

        val shiftedTask1 = shifted.find { it.id == 1L }!!
        val shiftedTask2 = shifted.find { it.id == 2L }!!

        // Task 1 shifted from 14:00 -> 14:30
        assertEquals(timeMillis(14, 30), shiftedTask1.scheduledTime)

        // Task 2: 14:45 + 30 min = 15:15.
        // Task 2 ends at 15:15 + 30m = 15:45, which would collide with the fixed block [15:30, 16:30]!
        // Therefore, it must be pushed past the fixed block: 16:30 + 5m buffer = 16:35.
        val expectedTask2Start = timeMillis(16, 30) + (5 * 60_000L)
        assertEquals(expectedTask2Start, shiftedTask2.scheduledTime)

        // Verify task 2 does not collide with the fixed block
        val task2End = shiftedTask2.scheduledTime!! + (shiftedTask2.durationMinutes * 60_000L)
        assertTrue(shiftedTask2.scheduledTime!! >= fixedBlock.endTimestamp)
        assertTrue(task2End > fixedBlock.endTimestamp)
    }
}
