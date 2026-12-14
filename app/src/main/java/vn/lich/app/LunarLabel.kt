package vn.lich.app

import android.content.Context
import java.time.LocalDate
import vn.lich.calendar.VietnamCalendar

fun Context.lunarLabel(date: LocalDate): String {
    if (date !in VietnamCalendar.supported) return getString(R.string.outside_calendar)
    val lunar = VietnamCalendar.toLunar(date)
    val format = if (lunar.isLeapMonth) R.string.lunar_date_leap else R.string.lunar_date
    return getString(format, lunar.day, lunar.month, lunar.year)
}
