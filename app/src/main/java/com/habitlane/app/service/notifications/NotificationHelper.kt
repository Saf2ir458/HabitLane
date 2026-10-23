package com.habitlane.app.service.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.habitlane.app.service.alarm.CareAlarmReceiver

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID_ROUTINES = "habitlane_routine_reminders"
        const val CHANNEL_NAME_ROUTINES = "Habit & Routine Reminders"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val routineChannel = NotificationChannel(
                CHANNEL_ID_ROUTINES,
                CHANNEL_NAME_ROUTINES,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders for habits and scheduled routines"
            }

            val careChannel = NotificationChannel(
                CareAlarmReceiver.CHANNEL_ID_CARE,
                CareAlarmReceiver.CHANNEL_NAME_CARE,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timely reminders and alerts for medication and care routines"
                enableVibration(true)
                setShowBadge(true)
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(routineChannel)
            manager?.createNotificationChannel(careChannel)
        }
    }

    fun showHabitReminder(habitId: Long, habitTitle: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ROUTINES)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(habitTitle)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(habitId.toInt(), notification)
        } catch (_: SecurityException) {
            // Notifications permission not yet granted by user
        }
    }
}
