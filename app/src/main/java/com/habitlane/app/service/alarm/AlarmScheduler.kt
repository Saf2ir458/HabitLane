package com.habitlane.app.service.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.domain.models.Habit
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Manages exact, power-saving-immune alarms for HabitLane using [AlarmManager.setExactAndAllowWhileIdle].
 */
class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    /**
     * Schedules an exact alarm for a [CareProtocol] based on its [CareProtocol.timeOfDay] (format "HH:mm").
     * If the time for today has already elapsed, schedules for tomorrow.
     */
    fun scheduleCareProtocolAlarm(protocol: CareProtocol) {
        if (alarmManager == null) return
        val times = if (protocol.doseTimes.isNotEmpty()) {
            protocol.doseTimes
        } else {
            listOfNotNull(protocol.timeOfDay)
        }
        val now = LocalDateTime.now()
        times.forEachIndexed { index, timeStr ->
            val targetLocalTime = parseTime(timeStr) ?: return@forEachIndexed
            var targetDateTime = LocalDateTime.of(LocalDate.now(), targetLocalTime)
            if (!targetDateTime.isAfter(now)) {
                targetDateTime = targetDateTime.plusDays(1)
            }

            val triggerMillis = targetDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val requestCode = ((protocol.id * 10L + index) and 0x7FFFFFFFL).toInt()
            val summaryInstructions = listOfNotNull(
                protocol.dosage?.takeIf { it.isNotBlank() },
                protocol.guidance.takeIf { it.isNotBlank() }
            ).joinToString(" • ").ifBlank { protocol.dosageOrInstructions }

            val intent = Intent(context, CareAlarmReceiver::class.java).apply {
                action = CareAlarmReceiver.ACTION_CARE_ALARM
                putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_ID, protocol.id)
                putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_TITLE, protocol.title)
                putExtra(CareAlarmReceiver.EXTRA_INSTRUCTIONS, summaryInstructions)
                putExtra(CareAlarmReceiver.EXTRA_TIME_OF_DAY, timeStr)
                putExtra(CareAlarmReceiver.EXTRA_NOTIFICATION_ID, requestCode)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            setExactAlarm(triggerMillis, pendingIntent)
        }
    }

    /**
     * Reschedules an alarm [delayMinutes] later (e.g. 15 minutes) for a snoozed protocol.
     */
    fun scheduleCareProtocolSnooze(
        protocolId: Long,
        protocolTitle: String,
        instructions: String?,
        delayMinutes: Int = 15
    ) {
        if (alarmManager == null) return

        val triggerMillis = System.currentTimeMillis() + delayMinutes * 60 * 1000L

        val intent = Intent(context, CareAlarmReceiver::class.java).apply {
            action = CareAlarmReceiver.ACTION_CARE_ALARM
            putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_ID, protocolId)
            putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_TITLE, protocolTitle)
            putExtra(CareAlarmReceiver.EXTRA_INSTRUCTIONS, instructions)
            putExtra(CareAlarmReceiver.EXTRA_NOTIFICATION_ID, (protocolId and 0x7FFFFFFF).toInt())
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            protocolId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setExactAlarm(triggerMillis, pendingIntent)
    }

    /**
     * Cancels any pending exact alarm for the given protocol ID.
     */
    fun cancelCareProtocolAlarm(protocolId: Long) {
        val intent = Intent(context, CareAlarmReceiver::class.java).apply {
            action = CareAlarmReceiver.ACTION_CARE_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            protocolId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null && alarmManager != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    /**
     * Legacy/general habit alarm scheduling.
     */
    fun scheduleHabitAlarm(habit: Habit) {
        val targetTime = habit.targetTime ?: return
        val alarmManager = this.alarmManager ?: return

        val triggerDateTime = LocalDateTime.of(LocalDate.now(), targetTime)
        val triggerMillis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val intent = Intent(context, CareAlarmReceiver::class.java).apply {
            action = CareAlarmReceiver.ACTION_CARE_ALARM
            putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_ID, habit.id)
            putExtra(CareAlarmReceiver.EXTRA_PROTOCOL_TITLE, habit.title)
            putExtra(CareAlarmReceiver.EXTRA_INSTRUCTIONS, habit.description.ifBlank { "Stay consistent with ${habit.title}!" })
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habit.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        setExactAlarm(triggerMillis, pendingIntent)
    }

    fun cancelHabitAlarm(habitId: Long) {
        cancelCareProtocolAlarm(habitId)
    }

    private fun setExactAlarm(triggerMillis: Long, pendingIntent: PendingIntent) {
        val alarmManager = this.alarmManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // Gracefully ignore if exact alarm permission was revoked
        }
    }

    private fun parseTime(timeStr: String): LocalTime? {
        return try {
            LocalTime.parse(timeStr.trim(), DateTimeFormatter.ofPattern("HH:mm"))
        } catch (_: Exception) {
            try {
                LocalTime.parse(timeStr.trim(), DateTimeFormatter.ofPattern("H:mm"))
            } catch (_: Exception) {
                null
            }
        }
    }
}
