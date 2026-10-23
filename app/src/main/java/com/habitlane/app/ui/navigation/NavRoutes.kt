package com.habitlane.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface TopLevelDestination {
    val title: String
    val icon: ImageVector

    @Serializable
    data object Home : TopLevelDestination {
        override val title: String = "Home"
        override val icon: ImageVector = Icons.Default.Home
    }

    @Serializable
    data object Tasks : TopLevelDestination {
        override val title: String = "Tasks"
        override val icon: ImageVector = Icons.Default.Checklist
    }

    @Serializable
    data object Routines : TopLevelDestination {
        override val title: String = "Routines"
        override val icon: ImageVector = Icons.Default.Repeat
    }

    @Serializable
    data object Calendar : TopLevelDestination {
        override val title: String = "Calendar"
        override val icon: ImageVector = Icons.Default.CalendarMonth
    }

    @Serializable
    data object Focus : TopLevelDestination {
        override val title: String = "Focus"
        override val icon: ImageVector = Icons.Default.Timer
    }

    @Serializable
    data object Insights : TopLevelDestination {
        override val title: String = "Insights"
        override val icon: ImageVector = Icons.Default.BarChart
    }
}

@Serializable
data class RoutineDetailDestination(
    val routineId: Long,
    val routineTitle: String,
    val accentColorHex: String = "#4F46E5"
)
