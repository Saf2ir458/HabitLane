package com.habitlane.app.service.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habitlane.app.data.local.HabitLaneDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Automatically reschedules exact care protocol alarms when the device reboots.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val pendingResult = goAsync()
            val scope = CoroutineScope(Dispatchers.IO)
            scope.launch {
                try {
                    val db = HabitLaneDatabase.getDatabase(context)
                    val protocols = db.careProtocolDao().getAllProtocolsFlow().first()
                    val scheduler = AlarmScheduler(context)

                    protocols.forEach { protocol ->
                        if (!protocol.timeOfDay.isNullOrBlank()) {
                            scheduler.scheduleCareProtocolAlarm(protocol)
                        }
                    }
                } catch (_: Exception) {
                    // Suppress exceptions during boot
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
