package com.habitlane.app.domain.models

import androidx.compose.runtime.Immutable
import java.time.LocalTime

enum class Priority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

@Immutable
data class Habit(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val targetTime: LocalTime? = null,
    val priority: Priority = Priority.MEDIUM,
    val isCompletedToday: Boolean = false,
    val streakCount: Int = 0,
    val category: String = "Daily Routine"
)
