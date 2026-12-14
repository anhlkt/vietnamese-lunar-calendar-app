package vn.lich.calendar

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

data class LunarDate(val day: Int, val month: Int, val year: Int, val isLeapMonth: Boolean = false)
data class CalendarDay(val solar: LocalDate, val lunar: LunarDate)
class OutsideCalendarRange : IllegalArgumentException("Date outside supported calendar range")
class InvalidLunarDate : IllegalArgumentException("Invalid lunar month or day")

object VietnamCalendar {
    val supported = LocalDate.of(1900, 1, 1)..LocalDate.of(2100, 12, 31)
    private data class Month(val number: Int, val leap: Boolean, val start: LocalDate, val days: Int)

    private val years = checkNotNull(javaClass.getResourceAsStream("lunar-years.csv")).bufferedReader().useLines { lines ->
        lines.associate { line ->
            val fields = line.split(',')
            var start = LocalDate.parse(fields[1])
            var number = 0
            fields.first().toInt() to fields.drop(2).map { field ->
                val length = field.toInt()
                if (length > 0) number++
                Month(number, length < 0, start, abs(length)).also { start = start.plusDays(it.days.toLong()) }
            }
        }
    }

    private fun months(year: Int) = years[year] ?: throw OutsideCalendarRange()
    private fun month(year: Int, number: Int, leap: Boolean) =
        months(year).find { it.number == number && it.leap == leap } ?: throw InvalidLunarDate()

    fun toLunar(date: LocalDate): LunarDate {
        if (date !in supported) throw OutsideCalendarRange()
        val year = if (date < months(date.year).first().start) date.year - 1 else date.year
        val month = months(year).last { it.start <= date }
        return LunarDate((date.toEpochDay() - month.start.toEpochDay()).toInt() + 1, month.number, year, month.leap)
    }

    fun toSolar(date: LunarDate): LocalDate {
        val month = month(date.year, date.month, date.isLeapMonth)
        if (date.day !in 1..month.days) throw InvalidLunarDate()
        return month.start.plusDays(date.day - 1L).also { if (it !in supported) throw OutsideCalendarRange() }
    }

    fun getDaysInLunarMonth(year: Int, month: Int, isLeapMonth: Boolean) = month(year, month, isLeapMonth).days
    fun getLeapMonth(year: Int) = months(year).find { it.leap }?.number
    fun getDayInfo(date: LocalDate) = CalendarDay(date, toLunar(date))
    fun getMonthInfo(month: YearMonth) = (1..month.lengthOfMonth()).map { getDayInfo(month.atDay(it)) }
}
