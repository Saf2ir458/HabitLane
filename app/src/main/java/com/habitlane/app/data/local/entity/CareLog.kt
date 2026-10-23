package com.habitlane.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = CareProtocol::class,
            parentColumns = ["id"],
            childColumns = ["protocolId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["protocolId"]),
        Index(value = ["completedAtTimestamp"])
    ]
)
data class CareLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val protocolId: Long,
    val completedAtTimestamp: Long
)
