package com.habitlane.app.data.local

import androidx.room.TypeConverter
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.ProtocolType

class HabitLaneTypeConverters {

    @TypeConverter
    fun fromProtocolType(value: ProtocolType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toProtocolType(value: String?): ProtocolType? {
        return value?.let {
            runCatching { enumValueOf<ProtocolType>(it) }.getOrNull()
        }
    }

    @TypeConverter
    fun fromFrequencyType(value: FrequencyType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toFrequencyType(value: String?): FrequencyType? {
        return value?.let {
            runCatching { enumValueOf<FrequencyType>(it) }.getOrNull()
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return if (value.isNullOrBlank()) emptyList() else value.split(",").map { it.trim() }
    }

    @TypeConverter
    fun fromLongList(list: List<Long>?): String? {
        return list?.joinToString(separator = ",")
    }

    @TypeConverter
    fun toLongList(value: String?): List<Long>? {
        return if (value.isNullOrBlank()) {
            emptyList()
        } else {
            value.split(",").mapNotNull { it.trim().toLongOrNull() }
        }
    }
}
