package com.habitlane.app.data.local.entity

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProtocolType {
    MEDICATION,
    SUPPLEMENT,
    HAIR_CARE,
    SKIN_CARE,
    CHORE
}

enum class FrequencyType {
    DAILY,
    DAILY_MULTIPLE,
    INTERVAL_DAYS,
    SPECIFIC_DAYS,
    SPECIFIC_WEEKDAYS
}

@Immutable
@Entity(tableName = "care_protocols")
data class CareProtocol(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // e.g. "Vitamin D3", "Amoxicillin"
    val dosage: String? = null, // e.g. "1000 IU", "500mg", "1 tablet"
    val protocolType: ProtocolType = ProtocolType.MEDICATION,
    val frequencyType: FrequencyType = FrequencyType.DAILY_MULTIPLE,
    val timesPerDay: Int = 1, // 1x, 2x, 3x, 4x a day
    val doseTimes: List<String> = listOf("08:00"), // e.g. ["08:00", "14:00", "20:00"]
    val intervalDays: Int? = null, // e.g. 2 for "Every 2 Days"
    val specificDaysOfWeek: String? = null, // e.g. "MON,WED,FRI"
    val guidance: String = "After breakfast", // "Before breakfast", "After breakfast", "With food", "Before bed", "Empty stomach"
    val timeOfDay: String? = doseTimes.firstOrNull(), // Primary "HH:mm" for backward compatibility
    val dosageOrInstructions: String? = listOfNotNull(dosage?.takeIf { it.isNotBlank() }, guidance.takeIf { it.isNotBlank() }).joinToString(" • ")
) {
    val name: String
        get() = title
}
