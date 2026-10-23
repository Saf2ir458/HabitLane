package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "routine_steps",
    indices = [Index(value = ["routineId"])]
)
data class RoutineStep(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long,
    val title: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0
)
