package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val iconName: String = "check",
    val colorHex: String = "#10B981",
    val frequency: String = "DAILY", // DAILY, WEEKLY
    val streakCount: Int = 0,
    val bestStreak: Int = 0
)
