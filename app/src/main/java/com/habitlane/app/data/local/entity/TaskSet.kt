package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_sets")
data class TaskSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // e.g. "Study", "Work", "Personal"
    val iconName: String,
    val colorHex: String,
    val isWorkOrStudy: Boolean
)
