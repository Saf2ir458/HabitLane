package com.habitlane.app.domain.usecase

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Immutable
data class ParsedVoiceTask(
    val rawTranscript: String,
    val cleanTitle: String,
    val targetDate: LocalDate,
    val dateLabel: String,
    val scheduledHour: Int,
    val scheduledMinute: Int,
    val timeLabel: String,
    val durationMinutes: Int,
    val durationLabel: String,
    val priority: Int, // 3 = High, 2 = Medium, 1 = Low
    val priorityLabel: String,
    val category: String
)

/**
 * Intelligent Natural Language Voice-to-Task Parser.
 * Parses phrases like:
 * - "Solve math homework tomorrow it will take 1 hour and it is high priority"
 * - "Solve math homework tommorow it will take 1 hour and it is high piroirty"
 * - "Finish UI design on Friday at 2pm for 45 minutes urgent"
 * - "Morning run tomorrow at 7am for 30 min medium priority"
 */
object VoiceTaskParser {

    private val wordNumbers = mapOf(
        "one" to 1,
        "an" to 1,
        "a" to 1,
        "two" to 2,
        "three" to 3,
        "four" to 4,
        "five" to 5,
        "six" to 6,
        "seven" to 7,
        "eight" to 8,
        "nine" to 9,
        "ten" to 10,
        "fifteen" to 15,
        "twenty" to 20,
        "thirty" to 30,
        "forty" to 40,
        "forty-five" to 45,
        "fifty" to 50,
        "sixty" to 60,
        "ninety" to 90
    )

    fun parse(
        input: String,
        referenceDate: LocalDate = LocalDate.now()
    ): ParsedVoiceTask {
        val raw = input.trim()
        if (raw.isBlank()) {
            return ParsedVoiceTask(
                rawTranscript = "",
                cleanTitle = "",
                targetDate = referenceDate,
                dateLabel = "Today",
                scheduledHour = 9,
                scheduledMinute = 0,
                timeLabel = "09:00 AM",
                durationMinutes = 30,
                durationLabel = "30 min",
                priority = 2,
                priorityLabel = "Medium",
                category = "Personal"
            )
        }

        var working = raw

        // 1. Extract Priority (supports common speech/typing variants including "piroirty", "priorty")
        var priority = 2
        val highRegex = Regex(
            """\b(?:and\s+)?(?:it\s+is\s+|it's\s+|with\s+|as\s+)?(?:high\s+p(?:riority|iroirty|riorty|riority)|urgent|critical|top\s+priority|important|p1|high\s+prio)\b""",
            RegexOption.IGNORE_CASE
        )
        val lowRegex = Regex(
            """\b(?:and\s+)?(?:it\s+is\s+|it's\s+|with\s+|as\s+)?(?:low\s+p(?:riority|iroirty|riorty)|minor\s+priority|low\s+prio|p3|whenever)\b""",
            RegexOption.IGNORE_CASE
        )
        val medRegex = Regex(
            """\b(?:and\s+)?(?:it\s+is\s+|it's\s+|with\s+|as\s+)?(?:medium\s+p(?:riority|iroirty|riorty)|normal\s+priority|med\s+prio|p2)\b""",
            RegexOption.IGNORE_CASE
        )

        when {
            highRegex.containsMatchIn(working) -> {
                priority = 3
                working = working.replace(highRegex, " ")
            }
            lowRegex.containsMatchIn(working) -> {
                priority = 1
                working = working.replace(lowRegex, " ")
            }
            medRegex.containsMatchIn(working) -> {
                priority = 2
                working = working.replace(medRegex, " ")
            }
        }

        // 2. Extract Duration (e.g., "it will take 1 hour 30 min", "for 1 hour", "takes 45 minutes", "30 min", "an hour and a half")
        var durationMinutes = 30

        val hourAndHalfRegex = Regex(
            """\b(?:it\s+will\s+take\s+|takes?\s+|for\s+|duration\s+)?(?:an?\s+hour\s+and\s+a\s+half|1\.5\s*h(?:ours?|rs?)?)\b""",
            RegexOption.IGNORE_CASE
        )
        val halfHourRegex = Regex(
            """\b(?:it\s+will\s+take\s+|takes?\s+|for\s+|duration\s+)?(?:half\s+an?\s+hour|0\.5\s*h(?:ours?|rs?)?)\b""",
            RegexOption.IGNORE_CASE
        )
        val combinedHourMinRegex = Regex(
            """\b(?:it\s+will\s+take\s+|takes?\s+|for\s+|duration\s+)?(\d+|one|two|three|an|a)\s*(?:hours?|hrs?|h)\s*(?:and\s*)?(\d+|fifteen|thirty|forty-five|forty\s+five)\s*(?:minutes?|mins?|m)\b""",
            RegexOption.IGNORE_CASE
        )
        val hoursOnlyRegex = Regex(
            """\b(?:it\s+will\s+take\s+|takes?\s+|for\s+|duration\s+)?(\d+(?:\.\d+)?|one|two|three|four|an)\s*(?:hours?|hrs?)\b""",
            RegexOption.IGNORE_CASE
        )
        val minutesOnlyRegex = Regex(
            """\b(?:it\s+will\s+take\s+|takes?\s+|for\s+|duration\s+)?(\d+|fifteen|twenty|thirty|forty-five|forty|fifty|sixty|ninety|ten|five)\s*(?:minutes?|mins?|m)\b""",
            RegexOption.IGNORE_CASE
        )

        when {
            hourAndHalfRegex.containsMatchIn(working) -> {
                durationMinutes = 90
                working = working.replace(hourAndHalfRegex, " ")
            }
            halfHourRegex.containsMatchIn(working) -> {
                durationMinutes = 30
                working = working.replace(halfHourRegex, " ")
            }
            combinedHourMinRegex.containsMatchIn(working) -> {
                val match = combinedHourMinRegex.find(working)!!
                val hToken = match.groupValues[1].lowercase(Locale.ROOT)
                val mToken = match.groupValues[2].lowercase(Locale.ROOT).replace(" ", "-")
                val h = hToken.toIntOrNull() ?: wordNumbers[hToken] ?: 1
                val m = mToken.toIntOrNull() ?: wordNumbers[mToken] ?: 0
                durationMinutes = (h * 60 + m).coerceIn(5, 240)
                working = working.replace(match.value, " ")
            }
            hoursOnlyRegex.containsMatchIn(working) -> {
                val match = hoursOnlyRegex.find(working)!!
                val hToken = match.groupValues[1].lowercase(Locale.ROOT)
                val hFloat = hToken.toFloatOrNull() ?: (wordNumbers[hToken]?.toFloat() ?: 1f)
                durationMinutes = (hFloat * 60f).toInt().coerceIn(5, 240)
                working = working.replace(match.value, " ")
            }
            minutesOnlyRegex.containsMatchIn(working) -> {
                val match = minutesOnlyRegex.find(working)!!
                val mToken = match.groupValues[1].lowercase(Locale.ROOT)
                val m = mToken.toIntOrNull() ?: wordNumbers[mToken] ?: 30
                durationMinutes = m.coerceIn(5, 240)
                working = working.replace(match.value, " ")
            }
        }

        // 3. Extract Date (today, tomorrow / tommorow / tmrw, day after tomorrow, in N days, next Monday..Sunday)
        var targetDate = referenceDate
        val dayAfterTomorrowRegex = Regex("""\b(?:on\s+)?(?:the\s+)?day\s+after\s+tom+or+ow\b""", RegexOption.IGNORE_CASE)
        val tomorrowRegex = Regex("""\b(?:on\s+|for\s+)?(?:tom+or+ow|tmrw|tmw)\b""", RegexOption.IGNORE_CASE)
        val todayRegex = Regex("""\b(?:on\s+|for\s+)?today\b""", RegexOption.IGNORE_CASE)
        val inDaysRegex = Regex("""\bin\s+(\d+|two|three|four|five|six|seven)\s+days?\b""", RegexOption.IGNORE_CASE)
        val nextWeekRegex = Regex("""\bnext\s+week\b""", RegexOption.IGNORE_CASE)
        val weekdayRegex = Regex(
            """\b(?:on\s+|for\s+|this\s+|next\s+)?(monday|tuesday|wednesday|thursday|friday|saturday|sunday)\b""",
            RegexOption.IGNORE_CASE
        )

        when {
            dayAfterTomorrowRegex.containsMatchIn(working) -> {
                targetDate = referenceDate.plusDays(2)
                working = working.replace(dayAfterTomorrowRegex, " ")
            }
            tomorrowRegex.containsMatchIn(working) -> {
                targetDate = referenceDate.plusDays(1)
                working = working.replace(tomorrowRegex, " ")
            }
            inDaysRegex.containsMatchIn(working) -> {
                val match = inDaysRegex.find(working)!!
                val dToken = match.groupValues[1].lowercase(Locale.ROOT)
                val days = dToken.toIntOrNull() ?: wordNumbers[dToken] ?: 1
                targetDate = referenceDate.plusDays(days.toLong())
                working = working.replace(match.value, " ")
            }
            nextWeekRegex.containsMatchIn(working) -> {
                targetDate = referenceDate.plusWeeks(1)
                working = working.replace(nextWeekRegex, " ")
            }
            weekdayRegex.containsMatchIn(working) -> {
                val match = weekdayRegex.find(working)!!
                val dayName = match.groupValues[1].uppercase(Locale.ROOT)
                val dow = runCatching { DayOfWeek.valueOf(dayName) }.getOrNull()
                if (dow != null) {
                    targetDate = referenceDate.with(TemporalAdjusters.nextOrSame(dow)).let {
                        if (it == referenceDate && match.value.lowercase(Locale.ROOT).contains("next")) {
                            it.plusWeeks(1)
                        } else it
                    }
                }
                working = working.replace(match.value, " ")
            }
            todayRegex.containsMatchIn(working) -> {
                targetDate = referenceDate
                working = working.replace(todayRegex, " ")
            }
        }

        // 4. Extract Scheduled Time (e.g., "at 3pm", "at 10:30 am", "in the morning", "tonight", "this evening")
        var scheduledHour = 9
        var scheduledMinute = 0

        val explicitTimeRegex = Regex(
            """\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm|a\.m\.|p\.m\.)\b""",
            RegexOption.IGNORE_CASE
        )
        val explicit24hRegex = Regex("""\bat\s+(\d{1,2}):(\d{2})\b""", RegexOption.IGNORE_CASE)
        val morningRegex = Regex("""\b(?:in\s+the\s+|this\s+)?morning\b""", RegexOption.IGNORE_CASE)
        val afternoonRegex = Regex("""\b(?:in\s+the\s+|this\s+)?afternoon\b""", RegexOption.IGNORE_CASE)
        val eveningRegex = Regex("""\b(?:in\s+the\s+|this\s+)?evening\b""", RegexOption.IGNORE_CASE)
        val tonightRegex = Regex("""\b(?:tonight|at\s+night)\b""", RegexOption.IGNORE_CASE)

        when {
            explicitTimeRegex.containsMatchIn(working) -> {
                val match = explicitTimeRegex.find(working)!!
                var h = match.groupValues[1].toIntOrNull() ?: 9
                val m = match.groupValues[2].toIntOrNull() ?: 0
                val ampm = match.groupValues[3].lowercase(Locale.ROOT)
                if (ampm.startsWith("p") && h in 1..11) h += 12
                if (ampm.startsWith("a") && h == 12) h = 0
                scheduledHour = h.coerceIn(0, 23)
                scheduledMinute = m.coerceIn(0, 59)
                working = working.replace(match.value, " ")
            }
            explicit24hRegex.containsMatchIn(working) -> {
                val match = explicit24hRegex.find(working)!!
                scheduledHour = (match.groupValues[1].toIntOrNull() ?: 9).coerceIn(0, 23)
                scheduledMinute = (match.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
                working = working.replace(match.value, " ")
            }
            morningRegex.containsMatchIn(working) -> {
                scheduledHour = 9
                scheduledMinute = 0
                working = working.replace(morningRegex, " ")
            }
            afternoonRegex.containsMatchIn(working) -> {
                scheduledHour = 14
                scheduledMinute = 0
                working = working.replace(afternoonRegex, " ")
            }
            eveningRegex.containsMatchIn(working) -> {
                scheduledHour = 18
                scheduledMinute = 0
                working = working.replace(eveningRegex, " ")
            }
            tonightRegex.containsMatchIn(working) -> {
                scheduledHour = 20
                scheduledMinute = 0
                working = working.replace(tonightRegex, " ")
            }
        }

        // 5. Clean up filler connectors left behind ("it will take", "and it is", "add task to", "remind me to", etc.)
        val leadingFillerRegex = Regex(
            """^\s*(?:please\s+|can\s+you\s+|i\s+need\s+to\s+|remind\s+me\s+to\s+|add\s+(?:a\s+)?task\s+(?:to\s+)?|create\s+(?:a\s+)?task\s+(?:to\s+)?|schedule\s+)""",
            RegexOption.IGNORE_CASE
        )
        val trailingConnectorRegex = Regex(
            """(?:\b(?:and|it|will|take|takes|is|with|for|at|on|in|that|which|set|as)\b\s*)+$""",
            RegexOption.IGNORE_CASE
        )
        val middleFillerRegex = Regex(
            """\b(?:it\s+will\s+take|and\s+it\s+is|it\s+is)\b""",
            RegexOption.IGNORE_CASE
        )

        working = working
            .replace(leadingFillerRegex, "")
            .replace(middleFillerRegex, " ")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', ',', '.', '-', ';')
            .replace(trailingConnectorRegex, "")
            .trim(' ', ',', '.', '-', ';')

        val finalTitle = if (working.isNotBlank()) {
            working.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        } else {
            raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }

        // 6. Auto-detect Category from keywords
        val lowerRaw = raw.lowercase(Locale.ROOT)
        val category = when {
            listOf("math", "homework", "study", "exam", "quiz", "read", "chapter", "lecture", "essay", "assignment", "course", "learn").any { lowerRaw.contains(it) } -> "Study"
            listOf("gym", "workout", "run", "jog", "yoga", "meditat", "stretch", "doctor", "dentist", "health", "walk", "sleep").any { lowerRaw.contains(it) } -> "Health"
            listOf("meeting", "client", "code", "design", "pitch", "deck", "report", "email", "invoice", "project", "sprint", "review", "work").any { lowerRaw.contains(it) } -> "Work"
            else -> "Personal"
        }

        val dateLabel = when (targetDate) {
            referenceDate -> "Today"
            referenceDate.plusDays(1) -> "Tomorrow"
            else -> targetDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
        }

        val displayHour12 = when {
            scheduledHour == 0 -> 12
            scheduledHour > 12 -> scheduledHour - 12
            else -> scheduledHour
        }
        val amPm = if (scheduledHour < 12) "AM" else "PM"
        val timeLabel = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour12, scheduledMinute, amPm)

        val durationLabel = if (durationMinutes >= 60) {
            val h = durationMinutes / 60
            val m = durationMinutes % 60
            if (m > 0) "${h}h ${m}m" else "${h}h 00m"
        } else {
            "$durationMinutes min"
        }

        val priorityLabel = when (priority) {
            3 -> "High Priority"
            1 -> "Low Priority"
            else -> "Medium"
        }

        return ParsedVoiceTask(
            rawTranscript = raw,
            cleanTitle = finalTitle,
            targetDate = targetDate,
            dateLabel = dateLabel,
            scheduledHour = scheduledHour,
            scheduledMinute = scheduledMinute,
            timeLabel = timeLabel,
            durationMinutes = durationMinutes,
            durationLabel = durationLabel,
            priority = priority,
            priorityLabel = priorityLabel,
            category = category
        )
    }
}
