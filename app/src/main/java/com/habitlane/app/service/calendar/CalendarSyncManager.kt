package com.habitlane.app.service.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.habitlane.app.data.local.entity.TimeBlock
import com.habitlane.app.domain.repository.TimeBlockRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Handles one-way synchronization of external device/Google Calendar events into HabitLane.
 *
 * STRICT SAFETY RULE:
 * HabitLane local blocks (where `isLocalOnly = true`) are strictly internal to the app
 * and must NEVER be exported, written, or modified in the external device/Google Calendar.
 */
class CalendarSyncManager(
    private val context: Context,
    private val timeBlockRepository: TimeBlockRepository
) {

    /**
     * Checks whether the user has granted READ_CALENDAR permission.
     */
    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Reads calendar instances for a specific date from [CalendarContract.Instances].
     * Maps them to [TimeBlock] models with `isLocalOnly = false`.
     */
    suspend fun getCalendarEventsForDate(date: LocalDate = LocalDate.now()): List<TimeBlock> =
        withContext(Dispatchers.IO) {
            if (!hasCalendarPermission()) {
                return@withContext emptyList()
            }

            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
            val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, startOfDay)
            ContentUris.appendId(builder, endOfDay)
            val uri = builder.build()

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.DISPLAY_COLOR
            )

            val events = mutableListOf<TimeBlock>()

            try {
                val cursor = context.contentResolver.query(
                    uri,
                    projection,
                    null,
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC"
                )

                cursor?.use { c ->
                    val titleCol = c.getColumnIndex(CalendarContract.Instances.TITLE)
                    val beginCol = c.getColumnIndex(CalendarContract.Instances.BEGIN)
                    val endCol = c.getColumnIndex(CalendarContract.Instances.END)
                    val allDayCol = c.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                    val colorCol = c.getColumnIndex(CalendarContract.Instances.DISPLAY_COLOR)

                    while (c.moveToNext()) {
                        val rawTitle = if (titleCol != -1) c.getString(titleCol) ?: "Calendar Event" else "Calendar Event"
                        val title = rawTitle.trim().ifBlank { "Calendar Event" }
                        val begin = if (beginCol != -1) c.getLong(beginCol) else startOfDay
                        val end = if (endCol != -1) c.getLong(endCol) else begin + 30 * 60 * 1000L
                        val isAllDay = if (allDayCol != -1) c.getInt(allDayCol) == 1 else false
                        val colorInt = if (colorCol != -1 && !c.isNull(colorCol)) c.getInt(colorCol) else null

                        val colorHex = if (colorInt != null) {
                            String.format("#%06X", 0xFFFFFF and colorInt)
                        } else {
                            "#38BDF8" // Clean Cyan default for synced calendar events
                        }

                        val eventStart = if (isAllDay) startOfDay else maxOf(begin, startOfDay)
                        val eventEnd = if (isAllDay) endOfDay else minOf(end, endOfDay)
                        val durationMinutes = (eventEnd - eventStart) / 60_000L

                        if (eventEnd > eventStart) {
                            events.add(
                                TimeBlock(
                                    id = 0,
                                    title = title,
                                    startTimestamp = eventStart,
                                    endTimestamp = eventEnd,
                                    isLocalOnly = false,
                                    colorHex = colorHex,
                                    category = if (isAllDay || durationMinutes >= 240L) "All-Day" else "Google Cal"
                                )
                            )
                        }
                    }
                }
            } catch (_: SecurityException) {
                return@withContext emptyList()
            } catch (_: Exception) {
                return@withContext emptyList()
            }

            events
        }

    suspend fun syncTodayEvents(date: LocalDate = LocalDate.now()): Result<Int> =
        syncTodayCalendarEvents(date)

    /**
     * Syncs external calendar events for [date] into the local Room database:
     * 1. Reads external instances from Android Calendar Provider.
     * 2. Clears existing external blocks for the day (`isLocalOnly = false`).
     * 3. Inserts the updated external blocks.
     *
     * In-app local blocks (`isLocalOnly = true`) are preserved and never altered.
     */
    suspend fun syncTodayCalendarEvents(date: LocalDate = LocalDate.now()): Result<Int> =
        withContext(Dispatchers.IO) {
            if (!hasCalendarPermission()) {
                return@withContext Result.failure(
                    SecurityException("READ_CALENDAR permission not granted")
                )
            }

            try {
                val zoneId = ZoneId.systemDefault()
                val startOfDay = LocalDateTime.of(date, LocalTime.MIN).atZone(zoneId).toInstant().toEpochMilli()
                val endOfDay = LocalDateTime.of(date, LocalTime.MAX).atZone(zoneId).toInstant().toEpochMilli()

                val externalEvents = getCalendarEventsForDate(date)

                // Delete existing external synced events for the target day window
                timeBlockRepository.deleteExternalBlocksInRange(startOfDay, endOfDay)

                // Insert the new external events
                if (externalEvents.isNotEmpty()) {
                    timeBlockRepository.insertTimeBlocks(externalEvents)
                }

                Result.success(externalEvents.size)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
