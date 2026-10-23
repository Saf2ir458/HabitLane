package com.habitlane.app.data.repository

import com.habitlane.app.data.local.dao.RoutineStepDao
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow

class RoutineRepositoryImpl(
    private val routineStepDao: RoutineStepDao
) : RoutineRepository {

    override fun getStepsForRoutineFlow(routineId: Long): Flow<List<RoutineStep>> {
        return routineStepDao.getStepsForRoutineFlow(routineId)
    }

    override fun getAllStepsFlow(): Flow<List<RoutineStep>> {
        return routineStepDao.getAllStepsFlow()
    }

    override suspend fun insertStep(step: RoutineStep): Long {
        return routineStepDao.insertStep(step)
    }

    override suspend fun updateStep(step: RoutineStep) {
        routineStepDao.updateStep(step)
    }

    override suspend fun deleteStep(step: RoutineStep) {
        routineStepDao.deleteStep(step)
    }

    override suspend fun resetStepsForRoutine(routineId: Long) {
        routineStepDao.resetStepsForRoutine(routineId)
    }
}
