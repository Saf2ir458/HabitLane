package com.habitlane.app.ui.screens.calendar

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.data.repository.TaskRepositoryImpl
import com.habitlane.app.data.repository.TimeBlockRepositoryImpl
import com.habitlane.app.service.calendar.CalendarSyncManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

enum class CalendarViewMode {
    DAY,
    WEEK,
    MONTH
}

sealed interface AgendaItem {
    val id: Long
    val title: String
    val timestamp: Long
    val durationText: String
    val colorHex: String

    data class BlockItem(val timeBlock: TimeBlock) : AgendaItem {
        override val id: Long = timeBlock.id
        override val title: String = timeBlock.title
        override val timestamp: Long = timeBlock.startTimestamp
        override val durationText: String = "${((timeBlock.endTimestamp - timeBlock.startTimestamp) / 60000)}m"
        override val colorHex: String = timeBlock.colorHex
    }

    data class TaskScheduleItem(val task: TaskItem) : AgendaItem {
        override val id: Long = task.id
        override val title: String = task.title
        override val timestamp: Long = task.scheduledTime ?: 0L
        override val durationText: String = "${task.durationMinutes}m"
        override val colorHex: String = "#6366F1"
    }
}

@Immutable
data class CalendarUiState(
    val viewMode: CalendarViewMode = CalendarViewMode.DAY,
    val selectedDate: LocalDate = LocalDate.now(),
    val agendaItems: List<AgendaItem> = emptyList(),
    val pinnedAllDayBlocks: List<TimeBlock> = emptyList(),
    val isSyncing: Boolean = false,
    val syncStatus: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HabitLaneDatabase.getDatabase(application)
    private val timeBlockRepository = TimeBlockRepositoryImpl(db.timeBlockDao())
    private val taskRepository = TaskRepositoryImpl(db.taskDao(), db.taskSetDao())
    private val calendarSyncManager = CalendarSyncManager(application, timeBlockRepository)

    private val viewModeFlow = MutableStateFlow(CalendarViewMode.DAY)
    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val isSyncingFlow = MutableStateFlow(false)
    private val syncStatusFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        viewModeFlow,
        selectedDateFlow,
        isSyncingFlow,
        syncStatusFlow
    ) { mode, date, syncing, status ->
        Quadruple(mode, date, syncing, status)
    }.flatMapLatest { (mode, date, syncing, status) ->
        val zoneId = ZoneId.systemDefault()
        val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
        val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

        combine(
            timeBlockRepository.getTimeBlocksInRangeFlow(startOfDay, endOfDay),
            taskRepository.getAllTasksFlow()
        ) { blocks, tasks ->
            val (pinnedBlocks, normalBlocks) = blocks.partition { block ->
                val durationMinutes = (block.endTimestamp - block.startTimestamp) / 60_000L
                val hasTbd = block.title.contains("Time TBD", ignoreCase = true) || block.title.contains("TBD", ignoreCase = true)
                val hasAllDay = block.title.contains("All-Day", ignoreCase = true) || block.title.contains("All Day", ignoreCase = true)
                durationMinutes >= 240L || hasTbd || hasAllDay
            }

            val items = mutableListOf<AgendaItem>()
            normalBlocks.forEach { items.add(AgendaItem.BlockItem(it)) }
            tasks.filter { it.scheduledTime != null && it.scheduledTime in startOfDay..endOfDay }
                .forEach { items.add(AgendaItem.TaskScheduleItem(it)) }

            val sorted = items.sortedBy { it.timestamp }
            CalendarUiState(
                viewMode = mode,
                selectedDate = date,
                agendaItems = sorted,
                pinnedAllDayBlocks = pinnedBlocks,
                isSyncing = syncing,
                syncStatus = status
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun setViewMode(mode: CalendarViewMode) {
        viewModeFlow.value = mode
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun nextDate() {
        selectedDateFlow.value = when (viewModeFlow.value) {
            CalendarViewMode.DAY -> selectedDateFlow.value.plusDays(1)
            CalendarViewMode.WEEK -> selectedDateFlow.value.plusWeeks(1)
            CalendarViewMode.MONTH -> selectedDateFlow.value.plusMonths(1)
        }
    }

    fun previousDate() {
        selectedDateFlow.value = when (viewModeFlow.value) {
            CalendarViewMode.DAY -> selectedDateFlow.value.minusDays(1)
            CalendarViewMode.WEEK -> selectedDateFlow.value.minusWeeks(1)
            CalendarViewMode.MONTH -> selectedDateFlow.value.minusMonths(1)
        }
    }

    fun syncGoogleCalendar() {
        viewModelScope.launch {
            isSyncingFlow.value = true
            syncStatusFlow.value = "Syncing Google Calendar..."
            val result = calendarSyncManager.syncTodayEvents(selectedDateFlow.value)
            isSyncingFlow.value = false
            syncStatusFlow.value = if (result.isSuccess) {
                "Synced ${result.getOrNull() ?: 0} external events"
            } else {
                result.exceptionOrNull()?.message ?: "Calendar sync failed"
            }
        }
    }

    fun addTimeBlock(
        title: String,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int,
        colorHex: String,
        category: String = "Personal"
    ) {
        viewModelScope.launch {
            val date = selectedDateFlow.value
            val zoneId = ZoneId.systemDefault()
            val startTime = LocalDateTime.of(date, LocalTime.of(startHour, startMinute)).atZone(zoneId).toInstant().toEpochMilli()
            val endTime = startTime + (durationMinutes * 60 * 1000L)

            timeBlockRepository.insertTimeBlock(
                TimeBlock(
                    title = title.trim(),
                    startTimestamp = startTime,
                    endTimestamp = endTime,
                    isLocalOnly = true,
                    colorHex = colorHex,
                    category = category
                )
            )
        }
    }

    fun deleteTimeBlock(timeBlockId: Long) {
        viewModelScope.launch {
            timeBlockRepository.deleteTimeBlockById(timeBlockId)
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
