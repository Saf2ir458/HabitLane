package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProtocolType {
    MEDICATION,
    HAIR_CARE,
    SKIN_CARE,
    CHORE
}

enum class FrequencyType {
    DAILY,
    INTERVAL_DAYS,
    SPECIFIC_WEEKDAYS
}

@Entity(tableName = "care_protocols")
data class CareProtocol(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // e.g. "Iron Pill", "Clarifying Shampoo"
    val protocolType: ProtocolType,
    val frequencyType: FrequencyType,
    val intervalDays: Int? = null,
    val specificDaysOfWeek: String? = null, // e.g. "TUE,SAT"
    val timeOfDay: String? = null, // "HH:mm"
    val dosageOrInstructions: String? = null
)
