package com.habitlane.app.data.local

import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.HabitLog
import com.habitlane.app.data.local.entity.ProtocolType
import com.habitlane.app.data.local.entity.Routine
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import com.habitlane.app.data.local.entity.TimeBlock
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object DatabaseSeeder {

    const val ROUTINE_MORNING_ID = 1L
    const val ROUTINE_STUDY_ID = 2L
    const val ROUTINE_WORKOUT_ID = 3L
    const val ROUTINE_NIGHT_ID = 4L

    suspend fun seedIfEmpty(database: HabitLaneDatabase) {
        val routineDao = database.routineDao()
        val routineStepDao = database.routineStepDao()
        val habitDao = database.habitDao()
        val habitLogDao = database.habitLogDao()

        // 1. Seed Routines & Steps if empty
        val existingRoutines = routineDao.getAllRoutinesFlow().first()
        if (existingRoutines.isEmpty()) {
            routineDao.insertRoutines(
                listOf(
                    Routine(
                        id = ROUTINE_MORNING_ID,
                        title = "Morning Routine",
                        iconName = "morning",
                        colorHex = "#F59E0B",
                        category = "Morning",
                        targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                    ),
                    Routine(
                        id = ROUTINE_STUDY_ID,
                        title = "Study Routine",
                        iconName = "study",
                        colorHex = "#4F46E5",
                        category = "Study",
                        targetDays = "Mon,Tue,Wed,Thu,Fri"
                    ),
                    Routine(
                        id = ROUTINE_WORKOUT_ID,
                        title = "Workout Routine",
                        iconName = "workout",
                        colorHex = "#10B981",
                        category = "Workout",
                        targetDays = "Mon,Wed,Fri"
                    ),
                    Routine(
                        id = ROUTINE_NIGHT_ID,
                        title = "Night Routine",
                        iconName = "night",
                        colorHex = "#3B82F6",
                        category = "Night",
                        targetDays = "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                    )
                )
            )

            val existingSteps = routineStepDao.getAllStepsFlow().first()
            if (existingSteps.isEmpty()) {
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
                        title = "Cold face wash & skincare",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 1
                    ),
                    RoutineStep(
                        routineId = ROUTINE_MORNING_ID,
                        title = "10m stretching",
                        durationMinutes = 10,
                        isCompleted = false,
                        orderIndex = 2
                    ),
                    RoutineStep(
                        routineId = ROUTINE_MORNING_ID,
                        title = "Make coffee",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 3
                    ),
                    RoutineStep(
                        routineId = ROUTINE_MORNING_ID,
                        title = "Review today's lane",
                        durationMinutes = 8,
                        isCompleted = false,
                        orderIndex = 4
                    ),

                    // Study Routine (ID: 2)
                    RoutineStep(
                        routineId = ROUTINE_STUDY_ID,
                        title = "Set clear study goal",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 0
                    ),
                    RoutineStep(
                        routineId = ROUTINE_STUDY_ID,
                        title = "Block phone notifications",
                        durationMinutes = 2,
                        isCompleted = false,
                        orderIndex = 1
                    ),
                    RoutineStep(
                        routineId = ROUTINE_STUDY_ID,
                        title = "45m Deep work sprint",
                        durationMinutes = 45,
                        isCompleted = false,
                        orderIndex = 2
                    ),
                    RoutineStep(
                        routineId = ROUTINE_STUDY_ID,
                        title = "Review notes & summarize",
                        durationMinutes = 10,
                        isCompleted = false,
                        orderIndex = 3
                    ),

                    // Workout Routine (ID: 3)
                    RoutineStep(
                        routineId = ROUTINE_WORKOUT_ID,
                        title = "Hydrate & warm up",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 0
                    ),
                    RoutineStep(
                        routineId = ROUTINE_WORKOUT_ID,
                        title = "Main exercise set",
                        durationMinutes = 40,
                        isCompleted = false,
                        orderIndex = 1
                    ),
                    RoutineStep(
                        routineId = ROUTINE_WORKOUT_ID,
                        title = "Core cooldown & stretch",
                        durationMinutes = 10,
                        isCompleted = false,
                        orderIndex = 2
                    ),

                    // Night Routine (ID: 4)
                    RoutineStep(
                        routineId = ROUTINE_NIGHT_ID,
                        title = "Brush teeth & skincare",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 0
                    ),
                    RoutineStep(
                        routineId = ROUTINE_NIGHT_ID,
                        title = "Prepare clothes for tomorrow",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 1
                    ),
                    RoutineStep(
                        routineId = ROUTINE_NIGHT_ID,
                        title = "Read 10 pages",
                        durationMinutes = 15,
                        isCompleted = false,
                        orderIndex = 2
                    ),
                    RoutineStep(
                        routineId = ROUTINE_NIGHT_ID,
                        title = "Phone away / sleep mode",
                        durationMinutes = 5,
                        isCompleted = false,
                        orderIndex = 3
                    )
                )
                routineStepDao.insertSteps(defaultSteps)
            }
        }

        // 2. Seed Habits if empty
        val existingHabits = habitDao.getAllHabitsFlow().first()
        if (existingHabits.isEmpty()) {
            habitDao.insertHabits(
                listOf(
                    Habit(
                        id = 1L,
                        title = "Drink 2L Water",
                        iconName = "water",
                        colorHex = "#06B6D4",
                        frequency = "DAILY",
                        streakCount = 5,
                        bestStreak = 14
                    ),
                    Habit(
                        id = 2L,
                        title = "Morning Sunlight",
                        iconName = "sun",
                        colorHex = "#F59E0B",
                        frequency = "DAILY",
                        streakCount = 8,
                        bestStreak = 12
                    ),
                    Habit(
                        id = 3L,
                        title = "15m Reading",
                        iconName = "book",
                        colorHex = "#6366F1",
                        frequency = "DAILY",
                        streakCount = 3,
                        bestStreak = 7
                    ),
                    Habit(
                        id = 4L,
                        title = "Gratitude Journal",
                        iconName = "check",
                        colorHex = "#10B981",
                        frequency = "DAILY",
                        streakCount = 11,
                        bestStreak = 21
                    )
                )
            )
        }

        val taskSetDao = database.taskSetDao()
        val existingSets = taskSetDao.getAllTaskSetsFlow().first()
        if (existingSets.isNotEmpty()) return

        // 3. TaskSets
        val studySetId = taskSetDao.insertTaskSet(
            TaskSet(
                name = "Study",
                iconName = "book",
                colorHex = "#6366F1", // Indigo
                isWorkOrStudy = true
            )
        )

        val workSetId = taskSetDao.insertTaskSet(
            TaskSet(
                name = "Work",
                iconName = "briefcase",
                colorHex = "#F59E0B", // Amber
                isWorkOrStudy = true
            )
        )

        val homeSetId = taskSetDao.insertTaskSet(
            TaskSet(
                name = "Home & Chores",
                iconName = "home",
                colorHex = "#10B981", // Emerald
                isWorkOrStudy = false
            )
        )

        // 4. Tasks
        val taskDao = database.taskDao()
        taskDao.insertTask(
            TaskItem(
                title = "Solve math homework",
                durationMinutes = 45,
                taskSetId = studySetId,
                priority = 3,
                notes = "Calculus problem set #4"
            )
        )

        taskDao.insertTask(
            TaskItem(
                title = "Work on Project Mayhem",
                durationMinutes = 20,
                taskSetId = workSetId,
                priority = 3,
                notes = "Refactor architecture and clean models"
            )
        )

        taskDao.insertTask(
            TaskItem(
                title = "Throw trash",
                durationMinutes = 5,
                taskSetId = homeSetId,
                priority = 1,
                notes = "Kitchen and recycling bins"
            )
        )

        taskDao.insertTask(
            TaskItem(
                title = "Call mom",
                durationMinutes = 15,
                taskSetId = homeSetId,
                priority = 2,
                notes = "Weekly catch-up call"
            )
        )

        // 5. Local TimeBlock: "Play chess" from 21:00 to 22:00
        val timeBlockDao = database.timeBlockDao()
        val today = LocalDate.now()
        val zoneId = ZoneId.systemDefault()
        val chessStart = LocalDateTime.of(today, LocalTime.of(21, 0)).atZone(zoneId).toInstant().toEpochMilli()
        val chessEnd = LocalDateTime.of(today, LocalTime.of(22, 0)).atZone(zoneId).toInstant().toEpochMilli()

        timeBlockDao.insertTimeBlock(
            TimeBlock(
                title = "Play chess",
                startTimestamp = chessStart,
                endTimestamp = chessEnd,
                isLocalOnly = true,
                colorHex = "#06B6D4" // Electric Cyan
            )
        )

        // 6. Care Protocols
        val careProtocolDao = database.careProtocolDao()
        careProtocolDao.insertProtocol(
            CareProtocol(
                title = "Vitamin D3 (1000 IU)",
                protocolType = ProtocolType.MEDICATION,
                frequencyType = FrequencyType.DAILY,
                timeOfDay = "10:00",
                dosageOrInstructions = "Take 1 softgel with morning breakfast"
            )
        )

        careProtocolDao.insertProtocol(
            CareProtocol(
                title = "Clarifying Shampoo Day",
                protocolType = ProtocolType.HAIR_CARE,
                frequencyType = FrequencyType.INTERVAL_DAYS,
                intervalDays = 3,
                timeOfDay = "20:00",
                dosageOrInstructions = "Deep scalp cleanse and hydration treatment"
            )
        )
    }
}
