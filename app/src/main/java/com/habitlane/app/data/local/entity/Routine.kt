package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val iconName: String = "morning",
    val colorHex: String = "#FF6B2B",
    val category: String = "Custom", // Morning, Study, Workout, Night, Custom
    val targetDays: String = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
)
