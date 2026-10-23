package com.habitlane.app.domain.repository

import com.habitlane.app.data.local.entity.RoutineStep
import kotlinx.coroutines.flow.Flow

interface RoutineRepository {
    fun getStepsForRoutineFlow(routineId: Long): Flow<List<RoutineStep>>
    fun getAllStepsFlow(): Flow<List<RoutineStep>>
    suspend fun insertStep(step: RoutineStep): Long
    suspend fun updateStep(step: RoutineStep)
    suspend fun deleteStep(step: RoutineStep)
    suspend fun resetStepsForRoutine(routineId: Long)
}
