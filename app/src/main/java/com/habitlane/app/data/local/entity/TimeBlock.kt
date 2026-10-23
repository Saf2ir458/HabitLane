package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "time_blocks")
data class TimeBlock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // e.g. "Movie with family", "Gym session"
    val startTimestamp: Long,
    val endTimestamp: Long,
    val isLocalOnly: Boolean = true, // true for in-app blocks, false for Google Calendar synced events
    val colorHex: String = "#38BDF8",
    val category: String = "Personal" // e.g. "Leisure", "Family", "Fitness", "Rest", "Personal", "Work"
)
