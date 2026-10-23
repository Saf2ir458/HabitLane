package com.habitlane.app.domain.models

import androidx.compose.runtime.Immutable

@Immutable
data class Routine(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val isActive: Boolean = true,
    val habitIds: List<Long> = emptyList()
)
