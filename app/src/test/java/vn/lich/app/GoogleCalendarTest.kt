package vn.lich.app

import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class GoogleCalendarTest {
    private val date = LocalDate.of(2026, 12, 31)

    @Test fun allDayUsesUtcCalendarDates() {
        val interval = calendarInterval(date, true, 0, 0)
        assertEquals(Instant.parse("2026-12-31T00:00:00Z"), Instant.ofEpochMilli(interval.start))
        assertEquals(Instant.parse("2027-01-01T00:00:00Z"), Instant.ofEpochMilli(interval.end))
    }

    @Test fun overnightUsesVietnamTime() {
        val interval = calendarInterval(date, false, 1410, 30)
        assertEquals(Instant.parse("2026-12-31T16:30:00Z"), Instant.ofEpochMilli(interval.start))
        assertEquals(3600000L, interval.end - interval.start)
    }

    @Test fun lunarLeapMonthUsesConvertedSolarDay() {
        val interval = calendarInterval(eventSolarDate("1/6/2025", true)!!, false, 540, 600)
        assertEquals(Instant.parse("2025-07-25T02:00:00Z"), Instant.ofEpochMilli(interval.start))
        assertThrows(IllegalArgumentException::class.java) { calendarInterval(date, false, 60, 60) }
    }
}
