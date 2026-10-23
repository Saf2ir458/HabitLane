package com.habitlane.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.habitlane.app.data.local.dao.CareProtocolDao
import com.habitlane.app.data.local.dao.FocusSessionDao
import com.habitlane.app.data.local.dao.HabitDao
import com.habitlane.app.data.local.dao.HabitLogDao
import com.habitlane.app.data.local.dao.RoutineDao
import com.habitlane.app.data.local.dao.RoutineStepDao
import com.habitlane.app.data.local.dao.TaskDao
import com.habitlane.app.data.local.dao.TaskSetDao
import com.habitlane.app.data.local.dao.TimeBlockDao
import com.habitlane.app.data.local.entity.CareLog
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.FocusSession
import com.habitlane.app.data.local.entity.Habit
import com.habitlane.app.data.local.entity.HabitLog
import com.habitlane.app.data.local.entity.Routine
import com.habitlane.app.data.local.entity.RoutineStep
import com.habitlane.app.data.local.entity.TaskItem
import com.habitlane.app.data.local.entity.TaskSet
import com.habitlane.app.data.local.entity.TimeBlock

@Database(
    entities = [
        TaskItem::class,
        TaskSet::class,
        TimeBlock::class,
        CareProtocol::class,
        CareLog::class,
        Routine::class,
        RoutineStep::class,
        Habit::class,
        HabitLog::class,
        FocusSession::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(HabitLaneTypeConverters::class)
abstract class HabitLaneDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun taskSetDao(): TaskSetDao
    abstract fun timeBlockDao(): TimeBlockDao
    abstract fun careProtocolDao(): CareProtocolDao
    abstract fun routineDao(): RoutineDao
    abstract fun routineStepDao(): RoutineStepDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        @Volatile
        private var INSTANCE: HabitLaneDatabase? = null

        fun getDatabase(context: Context): HabitLaneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitLaneDatabase::class.java,
                    "habitlane_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
