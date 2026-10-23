package com.habitlane.app.domain.engine

import com.habitlane.app.domain.models.Habit
import java.time.LocalTime

class SchedulingEngine {
    fun calculateNextScheduledTime(habit: Habit): LocalTime? {
        return habit.targetTime
    }

    fun computeEfficiencyScore(completedCount: Int, totalCount: Int): Float {
        if (totalCount == 0) return 0f
        return (completedCount.toFloat() / totalCount.toFloat()) * 100f
    }
}
