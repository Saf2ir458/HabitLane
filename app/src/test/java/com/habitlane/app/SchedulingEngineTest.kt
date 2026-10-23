package com.habitlane.app

import com.habitlane.app.domain.engine.SchedulingEngine
import com.habitlane.app.domain.models.Habit
import com.habitlane.app.domain.models.Priority
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class SchedulingEngineTest {

    private val engine = SchedulingEngine()

    @Test
    fun calculateNextScheduledTime_returnsTargetTime() {
        val habit = Habit(
            title = "Morning Run",
            targetTime = LocalTime.of(7, 0),
            priority = Priority.HIGH
        )
        val scheduledTime = engine.calculateNextScheduledTime(habit)
        assertEquals(LocalTime.of(7, 0), scheduledTime)
    }

    @Test
    fun computeEfficiencyScore_calculatesCorrectPercentage() {
        val score = engine.computeEfficiencyScore(completedCount = 3, totalCount = 4)
        assertEquals(75f, score, 0.01f)
    }

    @Test
    fun computeEfficiencyScore_zeroTotalReturnsZero() {
        val score = engine.computeEfficiencyScore(completedCount = 0, totalCount = 0)
        assertEquals(0f, score, 0.01f)
    }
}
