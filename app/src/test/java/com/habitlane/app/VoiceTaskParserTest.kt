package com.habitlane.app

import com.habitlane.app.domain.usecase.VoiceTaskParser
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class VoiceTaskParserTest {

    @Test
    fun `parses solve math homework tomorrow 1 hour high priority`() {
        val today = LocalDate.of(2026, 10, 24)
        val parsed = VoiceTaskParser.parse(
            input = "Solve math homework tommorow it will take 1 hour and it is high piroirty",
            referenceDate = today
        )

        assertEquals("Solve math homework", parsed.cleanTitle)
        assertEquals(today.plusDays(1), parsed.targetDate)
        assertEquals(60, parsed.durationMinutes)
        assertEquals(3, parsed.priority)
        assertEquals("Study", parsed.category)
    }

    @Test
    fun `parses 30 min workout task at 7am`() {
        val today = LocalDate.of(2026, 10, 24)
        val parsed = VoiceTaskParser.parse(
            input = "Morning gym workout today at 7am for 30 min medium priority",
            referenceDate = today
        )

        assertEquals(today, parsed.targetDate)
        assertEquals(7, parsed.scheduledHour)
        assertEquals(0, parsed.scheduledMinute)
        assertEquals(30, parsed.durationMinutes)
        assertEquals(2, parsed.priority)
        assertEquals("Health", parsed.category)
    }
}
