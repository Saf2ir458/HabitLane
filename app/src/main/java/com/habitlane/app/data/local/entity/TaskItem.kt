package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskSet::class,
            parentColumns = ["id"],
            childColumns = ["taskSetId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["taskSetId"]),
        Index(value = ["scheduledTime"])
    ]
)
data class TaskItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val durationMinutes: Int,
    val taskSetId: Long? = null,
    val isCompleted: Boolean = false,
    val scheduledTime: Long? = null,
    val priority: Int = 2, // 1=Low, 2=Medium, 3=High
    val notes: String? = null
)
