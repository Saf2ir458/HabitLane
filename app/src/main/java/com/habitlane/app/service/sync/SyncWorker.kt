package com.habitlane.app.service.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.repository.TimeBlockRepositoryImpl
import kotlinx.coroutines.flow.first

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val database = HabitLaneDatabase.getDatabase(applicationContext)
            val timeBlockRepository = TimeBlockRepositoryImpl(database.timeBlockDao())
            // Retrieve today's time blocks for background sync
            val currentTime = System.currentTimeMillis()
            val startTime = currentTime - 86_400_000L
            val endTime = currentTime + 86_400_000L
            val blocks = timeBlockRepository.getTimeBlocksInRangeFlow(startTime, endTime).first()
            if (blocks.isNotEmpty()) {
                // Background sync processing
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
