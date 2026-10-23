package com.habitlane.app.service.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.habitlane.app.MainActivity
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.entity.CareLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Actionable BroadcastReceiver handling:
 * 1. ACTION_CARE_ALARM: Displays heads-up notification with "Done / Taken" and "Snooze 15m" actions.
 * 2. ACTION_CARE_DONE: Logs completion into Room database and dismisses notification without launching app.
 * 3. ACTION_CARE_SNOOZE: Reschedules the exact alarm for 15 minutes later and dismisses notification.
 */
class CareAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID_CARE = "habitlane_care_alerts"
        const val CHANNEL_NAME_CARE = "HabitLane Care Alerts"

        const val ACTION_CARE_ALARM = "com.habitlane.app.ACTION_CARE_ALARM"
        const val ACTION_CARE_DONE = "com.habitlane.app.ACTION_CARE_DONE"
        const val ACTION_CARE_SNOOZE = "com.habitlane.app.ACTION_CARE_SNOOZE"

        const val EXTRA_PROTOCOL_ID = "protocol_id"
        const val EXTRA_PROTOCOL_TITLE = "protocol_title"
        const val EXTRA_INSTRUCTIONS = "protocol_instructions"
        const val EXTRA_TIME_OF_DAY = "protocol_time_of_day"
        const val EXTRA_NOTIFICATION_ID = "notification_id"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID_CARE,
                    CHANNEL_NAME_CARE,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Timely reminders and alerts for medication and care routines"
                    enableVibration(true)
                    setShowBadge(true)
                }
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                manager?.createNotificationChannel(channel)
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val protocolId = intent.getLongExtra(EXTRA_PROTOCOL_ID, -1L)
        val title = intent.getStringExtra(EXTRA_PROTOCOL_TITLE) ?: "Care Routine"
        val instructions = intent.getStringExtra(EXTRA_INSTRUCTIONS)
        val timeOfDay = intent.getStringExtra(EXTRA_TIME_OF_DAY)
        val defaultNotifId = if (protocolId != -1L) (protocolId and 0x7FFFFFFF).toInt() else 1001
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, defaultNotifId)

        when (intent.action) {
            ACTION_CARE_ALARM -> {
                showCareNotification(context, protocolId, title, instructions, timeOfDay, notificationId)
            }

            ACTION_CARE_DONE -> {
                // Cancel the notification immediately
                NotificationManagerCompat.from(context).cancel(notificationId)

                // Log completion in Room DB
                if (protocolId != -1L) {
                    val pendingResult = goAsync()
                    val scope = CoroutineScope(Dispatchers.IO)
                    scope.launch {
                        try {
                            val db = HabitLaneDatabase.getDatabase(context)
                            db.careProtocolDao().logCareCompletion(
                                CareLog(
                                    protocolId = protocolId,
                                    completedAtTimestamp = System.currentTimeMillis()
                                )
                            )
                            // Reschedule next occurrence for this protocol
                            val protocol = db.careProtocolDao().getProtocolById(protocolId)
                            if (protocol != null && !protocol.timeOfDay.isNullOrBlank()) {
                                AlarmScheduler(context).scheduleCareProtocolAlarm(protocol)
                            }
                        } catch (_: Exception) {
                            // Suppress errors to ensure receiver finishes safely
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            ACTION_CARE_SNOOZE -> {
                // Cancel current notification
                NotificationManagerCompat.from(context).cancel(notificationId)

                // Reschedule exact alarm for 15 minutes later
                if (protocolId != -1L) {
                    AlarmScheduler(context).scheduleCareProtocolSnooze(
                        protocolId = protocolId,
                        protocolTitle = title,
                        instructions = instructions,
                        delayMinutes = 15
                    )
                }
            }
        }
    }

    private fun showCareNotification(
        context: Context,
        protocolId: Long,
        title: String,
        instructions: String?,
        timeOfDay: String?,
        notificationId: Int
    ) {
        createNotificationChannel(context)

        // Open app when user taps the notification body
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 1: "Done / Taken"
        val doneIntent = Intent(context, CareAlarmReceiver::class.java).apply {
            action = ACTION_CARE_DONE
            putExtra(EXTRA_PROTOCOL_ID, protocolId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 2: "Snooze 15m"
        val snoozeIntent = Intent(context, CareAlarmReceiver::class.java).apply {
            action = ACTION_CARE_SNOOZE
            putExtra(EXTRA_PROTOCOL_ID, protocolId)
            putExtra(EXTRA_PROTOCOL_TITLE, title)
            putExtra(EXTRA_INSTRUCTIONS, instructions)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = if (!instructions.isNullOrBlank()) {
            instructions
        } else {
            "Time to take your scheduled routine"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_CARE)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_agenda,
                "Done / Taken",
                donePendingIntent
            )
            .addAction(
                android.R.drawable.ic_popup_sync,
                "Snooze 15m",
                snoozePendingIntent
            )

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted
        }
    }
}
