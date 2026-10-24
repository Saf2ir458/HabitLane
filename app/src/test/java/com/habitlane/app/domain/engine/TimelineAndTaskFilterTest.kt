package com.habitlane.app.domain.engine

import com.habitlane.app.data.local.entity.CareLog
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.ui.components.TimelineEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class TimelineAndTaskFilterTest {

    private val zoneId = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 10, 23)

    private fun timeMillis(hour: Int, minute: Int = 0): Long {
        return LocalDateTime.of(today.year, today.month, today.dayOfMonth, hour, minute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun timelineEntries_sortChronologicallyWithUnscheduledAtEnd() {
        val block1 = TimeBlock(id = 1, title = "Block 1", startTimestamp = timeMillis(14, 0), endTimestamp = timeMillis(15, 0))
        val block2 = TimeBlock(id = 2, title = "Block 2", startTimestamp = timeMillis(9, 0), endTimestamp = timeMillis(10, 0))
        val scheduledTask = TaskItem(id = 10, title = "Scheduled Task", durationMinutes = 30, scheduledTime = timeMillis(11, 0))
        val unscheduledTask = TaskItem(id = 20, title = "Unscheduled Task", durationMinutes = 15, scheduledTime = null)

        val entries = mutableListOf<TimelineEntry>(
            TimelineEntry.BlockEntry(block1),
            TimelineEntry.TaskEntry(unscheduledTask),
            TimelineEntry.BlockEntry(block2),
            TimelineEntry.TaskEntry(scheduledTask)
        )

        val sortedEntries = entries.sortedWith(
            compareBy<TimelineEntry> { it.timestamp == 0L }
                .thenBy { it.timestamp }
        )

        // Expected order:
        // 1. block2 (9:00 AM)
        // 2. scheduledTask (11:00 AM)
        // 3. block1 (2:00 PM / 14:00)
        // 4. unscheduledTask (timestamp == 0L)
        assertEquals("Block 2", (sortedEntries[0] as TimelineEntry.BlockEntry).timeBlock.title)
        assertEquals("Scheduled Task", (sortedEntries[1] as TimelineEntry.TaskEntry).task.title)
        assertEquals("Block 1", (sortedEntries[2] as TimelineEntry.BlockEntry).timeBlock.title)
        assertEquals("Unscheduled Task", (sortedEntries[3] as TimelineEntry.TaskEntry).task.title)
    }

    @Test
    fun taskFilter_correctlyPartitionsTodayAndUpcoming() {
        val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
        val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

        val taskToday = TaskItem(id = 1, title = "Today Task", durationMinutes = 30, scheduledTime = timeMillis(10, 0), isCompleted = false)
        val taskTomorrow = TaskItem(id = 2, title = "Tomorrow Task", durationMinutes = 30, scheduledTime = endOfDay + 3600_000L, isCompleted = false)
        val taskUnscheduled = TaskItem(id = 3, title = "Backlog Task", durationMinutes = 30, scheduledTime = null, isCompleted = false)
        val taskCompleted = TaskItem(id = 4, title = "Done Task", durationMinutes = 30, scheduledTime = timeMillis(8, 0), isCompleted = true)

        val allTasks = listOf(taskToday, taskTomorrow, taskUnscheduled, taskCompleted)

        val todayFiltered = allTasks.filter { task ->
            !task.isCompleted && task.scheduledTime != null && task.scheduledTime in startOfDay..endOfDay
        }
        val upcomingFiltered = allTasks.filter { task ->
            !task.isCompleted && (task.scheduledTime == null || task.scheduledTime > endOfDay)
        }
        val completedFiltered = allTasks.filter { it.isCompleted }

        assertEquals(1, todayFiltered.size)
        assertEquals("Today Task", todayFiltered[0].title)

        assertEquals(2, upcomingFiltered.size)
        assertTrue(upcomingFiltered.any { it.title == "Tomorrow Task" })
        assertTrue(upcomingFiltered.any { it.title == "Backlog Task" })

        assertEquals(1, completedFiltered.size)
        assertEquals("Done Task", completedFiltered[0].title)
    }

    @Test
    fun careToggle_simulatedTogglingBehavior() {
        val careLogs = mutableListOf<CareLog>()
        val protocolId = 42L
        val timestamp = timeMillis(10, 0)
        val startOfDay = LocalDateTime.of(today, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
        val endOfDay = LocalDateTime.of(today, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

        fun toggle(id: Long, time: Long): Boolean {
            val existing = careLogs.firstOrNull { it.protocolId == id && it.completedAtTimestamp in startOfDay..endOfDay }
            return if (existing != null) {
                careLogs.remove(existing)
                false
            } else {
                careLogs.add(CareLog(protocolId = id, completedAtTimestamp = time))
                true
            }
        }

        // Initially not completed
        assertFalse(careLogs.any { it.protocolId == protocolId })

        // First toggle: completes it
        val firstResult = toggle(protocolId, timestamp)
        assertTrue(firstResult)
        assertEquals(1, careLogs.size)

        // Second toggle: un-completes it
        val secondResult = toggle(protocolId, timestamp)
        assertFalse(secondResult)
        assertEquals(0, careLogs.size)
    }
}
