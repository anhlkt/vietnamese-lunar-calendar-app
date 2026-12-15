package vn.lich.app

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class EventDateTest {
    @Test fun upcomingUsesTodayAndSkipsTheDisplayedDayAcrossNewYear() {
        val today = LocalDate.of(2026, 12, 31)
        val events = (8 downTo -1).map { offset ->
            CalendarEvent(offset.toString(), "Event", "", today.toEpochDay() + offset, false, "OTHER")
        }
        assertEquals(listOf("1", "3", "4", "5", "6"),
            upcomingEvents(events, today, today.plusDays(2)).map { it.id })
    }

    @Test fun leapMonthAndInvalidInputs() {
        assertEquals(LocalDate.of(2025, 7, 25), eventSolarDate("1/6/2025", true))
        assertEquals(LocalDate.of(2025, 6, 25), eventSolarDate("1/6/2025", false))
        assertNull(eventSolarDate("30/12/2025", false))
        assertNull(eventSolarDate("1/6/2026", true))
        assertNull(eventSolarDate("1/6/", false))
    }
}
