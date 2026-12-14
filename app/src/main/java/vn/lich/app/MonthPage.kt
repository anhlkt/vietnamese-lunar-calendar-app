package vn.lich.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import vn.lich.calendar.VietnamCalendar

@Composable
internal fun MonthPage(date: LocalDate, today: LocalDate, select: (LocalDate) -> Unit) {
    val month = YearMonth.from(date)
    val days = remember(month) { VietnamCalendar.getMonthInfo(month) }
    val offset = month.atDay(1).dayOfWeek.value - 1
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            for (step in listOf(-1L, 0L, 1L)) {
                if (step == 0L) TextButton(onClick = { pickSolar(context, date, select) }) {
                    Text(stringResource(R.string.grid_month, date.monthValue, date.year), color = colors.onSurface,
                        fontSize = 22.sp, fontWeight = FontWeight.Bold)
                } else {
                    val next = date.plusMonths(step)
                    val description = stringResource(if (step < 0) R.string.previous_month else R.string.next_month)
                    FilledTonalIconButton(onClick = { select(next) }, enabled = next in VietnamCalendar.supported,
                        modifier = Modifier.semantics { contentDescription = description }) {
                        Text(if (step < 0) "‹" else "›", fontSize = 24.sp)
                    }
                }
            }
        }
        OutlinedCard(colors = CardDefaults.outlinedCardColors(containerColor = colors.surface)) {
            Row(Modifier.fillMaxWidth().background(colors.primaryContainer)) {
                val locale = context.resources.configuration.locales[0]
                DayOfWeek.values().forEach { day ->
                    Box(Modifier.weight(1f).heightIn(min = 32.dp), contentAlignment = Alignment.Center) {
                        Text(day.getDisplayName(TextStyle.SHORT, locale), fontSize = 12.sp,
                            color = if (day == DayOfWeek.SUNDAY) colors.primary else colors.onSurface)
                    }
                }
            }
            repeat((offset + days.size + 6) / 7) { week ->
                Row {
                    repeat(7) { column ->
                        val info = days.getOrNull(week * 7 + column - offset)
                        val active = info?.solar == date
                        val cell = Modifier.weight(1f).heightIn(min = 55.dp)
                            .border(if (info?.solar == today) 1.5.dp else 0.5.dp,
                                if (info?.solar == today) colors.primary else colors.outlineVariant)
                        if (info == null) Spacer(cell) else {
                            Column(cell.background(if (active) vermilion else colors.surface)
                                .clickable { select(info.solar) }.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(info.solar.dayOfMonth.toString(), fontSize = 19.sp, fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else if (column == 6) colors.primary else colors.onSurface)
                                Text("${info.lunar.day}/${info.lunar.month}", fontSize = 11.sp,
                                    color = if (active) Color.White else colors.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        val lunar = VietnamCalendar.toLunar(date)
        OutlinedCard(colors = CardDefaults.outlinedCardColors(containerColor = colors.surface)) {
            Text(stringResource(R.string.selected_day), Modifier.fillMaxWidth().background(colors.primaryContainer)
                .padding(12.dp), color = colors.primary, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = colors.primaryContainer) {
                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(weekday(date), fontSize = 13.sp)
                        Text(date.dayOfMonth.toString(), fontSize = 32.sp, color = colors.primary, fontWeight = FontWeight.Bold)
                        Text("${date.monthValue}/${date.year}", fontSize = 13.sp)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(lunarName(lunar), fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 19.sp)
                    Text(yearName(lunar.year))
                    if (lunar.day == 1 && lunar.month == 1 && !lunar.isLeapMonth) Text(stringResource(R.string.tet))
                }
            }
        }
    }
}
