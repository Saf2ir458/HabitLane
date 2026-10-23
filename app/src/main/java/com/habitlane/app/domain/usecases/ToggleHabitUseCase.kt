package com.habitlane.app.domain.usecases

import com.habitlane.app.domain.repository.HabitRepository

class ToggleHabitUseCase(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(id: Long) = repository.toggleHabitCompletion(id)
}
