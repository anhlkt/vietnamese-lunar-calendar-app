package vn.lich.app

import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class LunarReminderTest {
    @Test fun leapMonthReminderUsesVietnamMorningAndSkipsSentDate() {
        val before = Instant.parse("2025-07-24T23:59:59Z")
        assertEquals(Instant.parse("2025-07-25T00:00:00Z"), nextReminder(before, null))
        val afternoon = Instant.parse("2025-07-25T08:00:00Z")
        assertEquals(afternoon, nextReminder(afternoon, null))
        assertEquals(Instant.parse("2025-08-08T00:00:00Z"), nextReminder(afternoon, "2025-07-25"))
    }

    @Test fun pastCalendarEndHasNoAlarm() {
        assertNull(nextReminder(Instant.parse("2100-12-31T17:00:00Z"), null))
    }
}
