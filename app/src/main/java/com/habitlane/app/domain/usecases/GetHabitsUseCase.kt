package com.habitlane.app.domain.usecases

import com.habitlane.app.domain.models.Habit
import com.habitlane.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow

class GetHabitsUseCase(
    private val repository: HabitRepository
) {
    operator fun invoke(): Flow<List<Habit>> = repository.getAllHabits()
}
