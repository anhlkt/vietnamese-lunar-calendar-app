package vn.lich.calendar

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class VietnamTodayTest {
    @Test fun changesDateAtVietnamMidnight() {
        val before = Instant.parse("2026-01-01T16:59:59Z")
        val clock = Clock.fixed(before, ZoneOffset.ofHours(-8))
        assertEquals(LocalDate.of(2026, 1, 1), vietnamToday(clock))
        assertEquals(LocalDate.of(2026, 1, 2), vietnamToday(Clock.fixed(before.plusSeconds(1), clock.zone)))
    }
}
