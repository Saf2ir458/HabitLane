package com.habitlane.app.data.local

import com.habitlane.app.data.local.entity.Routine
import com.habitlane.app.data.local.entity.RoutineStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

object DatabaseSeeder {

    const val ROUTINE_MORNING_ID = 1L
    const val ROUTINE_STUDY_ID = 2L
    const val ROUTINE_WORKOUT_ID = 3L
    const val ROUTINE_NIGHT_ID = 4L

    /**
     * Intentionally a no-op on startup: HabitLane starts from zero without auto-seeding
     * fake tasks ("Solve math homework", "Project Mayhem", etc.).
     */
    suspend fun seedIfEmpty(database: HabitLaneDatabase) {
        // No auto-seeding of fake tasks on app startup.
    }

    /**
     * Seeds only clean Morning & Night Routine templates when explicitly requested
     * during Onboarding or from Settings.
     */
    suspend fun seedMorningAndNightTemplates(database: HabitLaneDatabase) = withContext(Dispatchers.IO) {
        val routineDao = database.routineDao()
        val routineStepDao = database.routineStepDao()

        val existingRoutines = routineDao.getAllRoutinesFlow().first()
        if (existingRoutines.isEmpty()) {
            routineDao.insertRoutines(
                listOf(
                    Routine(
                        id = ROUTINE_MORNING_ID,
                        title = "Morning Routine",
                        iconName = "morning",
                        colorHex = "#FF6B2B",
                        category = "Morning",
                        targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                    ),
                    Routine(
                        id = ROUTINE_NIGHT_ID,
                        title = "Night Routine",
                        iconName = "night",
                        colorHex = "#FF6B2B",
                        category = "Night",
                        targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                    )
                )
            )

            val defaultSteps = listOf(
                // Morning Routine (ID: 1)
                RoutineStep(
                    routineId = ROUTINE_MORNING_ID,
                    title = "Drink 500ml water",
                    durationMinutes = 2,
                    isCompleted = false,
                    orderIndex = 0
                ),
                RoutineStep(
                    routineId = ROUTINE_MORNING_ID,
                    title = "Morning mobility & stretch",
                    durationMinutes = 10,
                    isCompleted = false,
                    orderIndex = 1
                ),
                RoutineStep(
                    routineId = ROUTINE_MORNING_ID,
                    title = "Review today's lane",
                    durationMinutes = 5,
                    isCompleted = false,
                    orderIndex = 2
                ),

                // Night Routine (ID: 4)
                RoutineStep(
                    routineId = ROUTINE_NIGHT_ID,
                    title = "Prepare tomorrow's top priority",
                    durationMinutes = 5,
                    isCompleted = false,
                    orderIndex = 0
                ),
                RoutineStep(
                    routineId = ROUTINE_NIGHT_ID,
                    title = "Read 10 pages",
                    durationMinutes = 15,
                    isCompleted = false,
                    orderIndex = 1
                ),
                RoutineStep(
                    routineId = ROUTINE_NIGHT_ID,
                    title = "Digital sunset / sleep mode",
                    durationMinutes = 5,
                    isCompleted = false,
                    orderIndex = 2
                )
            )
            routineStepDao.insertSteps(defaultSteps)
        }
    }

    /**
     * Clears all tables in Room so the user can reset to a 100% clean slate anytime.
     */
    suspend fun wipeAllData(database: HabitLaneDatabase) = withContext(Dispatchers.IO) {
        database.clearAllTables()
    }
}
