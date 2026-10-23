package com.habitlane.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitlane.app.data.local.entity.RoutineStep
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineStepDao {

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY orderIndex ASC, id ASC")
    fun getStepsForRoutineFlow(routineId: Long): Flow<List<RoutineStep>>

    @Query("SELECT * FROM routine_steps ORDER BY orderIndex ASC, id ASC")
    fun getAllStepsFlow(): Flow<List<RoutineStep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: RoutineStep): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RoutineStep>)

    @Update
    suspend fun updateStep(step: RoutineStep)

    @Delete
    suspend fun deleteStep(step: RoutineStep)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: Long)

    @Query("UPDATE routine_steps SET isCompleted = 0 WHERE routineId = :routineId")
    suspend fun resetStepsForRoutine(routineId: Long)
}
