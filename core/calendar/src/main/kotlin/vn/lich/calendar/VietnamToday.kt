package vn.lich.calendar

import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

fun vietnamToday(clock: Clock): LocalDate =
    LocalDate.now(clock.withZone(ZoneOffset.ofHours(7)))
