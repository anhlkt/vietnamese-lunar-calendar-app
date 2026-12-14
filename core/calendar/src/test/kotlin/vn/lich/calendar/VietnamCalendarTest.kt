package vn.lich.calendar

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class VietnamCalendarTest {
    private val calendar = VietnamCalendar

    @Test fun matchesIndependentDates() {
        javaClass.getResourceAsStream("/lunar-reference.csv")!!.bufferedReader().useLines { rows ->
            rows.drop(1).forEach { row ->
                val (solar, day, month, year, leap) = row.split(',')
                assertEquals(solar, LunarDate(day.toInt(), month.toInt(), year.toInt(), leap.toBoolean()),
                    calendar.toLunar(LocalDate.parse(solar)))
            }
        }
    }

    @Test fun bothDirectionsAndContinuityAcrossEveryMonth() {
        var expected = calendar.supported.start
        var count = 0
        for (year in 1899..2100) for (month in 1..12) {
            val variants = if (calendar.getLeapMonth(year) == month) listOf(false, true) else listOf(false)
            for (leap in variants) for (day in 1..calendar.getDaysInLunarMonth(year, month, leap)) {
                val lunar = LunarDate(day, month, year, leap)
                val solar = try { calendar.toSolar(lunar) } catch (e: OutsideCalendarRange) { continue }
                assertEquals(expected, solar)
                assertEquals(lunar, calendar.toLunar(expected))
                expected = expected.plusDays(1)
                count++
            }
        }
        assertEquals(73414, count)
        assertEquals(calendar.supported.endInclusive.plusDays(1), expected)
    }

    @Test fun rejectsInvalidAndOutOfRangeDates() {
        for (date in listOf(LunarDate(0, 1, 2026), LunarDate(1, 13, 2026),
            LunarDate(30, 12, 2025), LunarDate(1, 1, 2026, true))) {
            assertThrows(InvalidLunarDate::class.java) { calendar.toSolar(date) }
        }
        assertThrows(OutsideCalendarRange::class.java) { calendar.toSolar(LunarDate(1, 1, 1899)) }
        assertThrows(OutsideCalendarRange::class.java) { calendar.toLunar(LocalDate.of(2101, 1, 1)) }
    }
}
