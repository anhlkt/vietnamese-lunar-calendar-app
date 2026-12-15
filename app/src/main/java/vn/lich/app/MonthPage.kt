package vn.lich.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import vn.lich.calendar.VietnamCalendar

@Composable
internal fun MonthPage(date: LocalDate, today: LocalDate, scroll: ScrollState, events: List<CalendarEvent>, dao: EventDao, select: (LocalDate) -> Unit, showAll: () -> Unit) {
    val byDay = remember(events) { events.groupBy { it.date } }
    val month = YearMonth.from(date)
    val days = remember(month) { VietnamCalendar.getMonthInfo(month) }
    val offset = month.atDay(1).dayOfWeek.value - 1
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var details by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    var viewing by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val selectedEvents = byDay[date].orEmpty()
    val upcoming = remember(events, today, date) {
        upcomingEvents(events, today, date)
    }
    Column(Modifier.fillMaxSize().pointerInput(date) {
        var drag = 0f
        detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = {
            if (kotlin.math.abs(drag) > 48.dp.toPx()) select(date.plusMonths(if (drag < 0) 1 else -1))
        }) { _, movement -> drag += movement }
    }.verticalScroll(scroll).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DayBanner(date) { details = true }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            MonthArrow(date.minusMonths(1), R.string.previous_month, "‹", select)
            TextButton(onClick = { pickSolar(context, date, select) }) {
                Text(stringResource(R.string.grid_month, date.monthValue, date.year),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            MonthArrow(date.plusMonths(1), R.string.next_month, "›", select)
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
                        val cell = Modifier.weight(1f).heightIn(min = 48.dp)
                            .border(if (info?.solar == today) 1.5.dp else 0.5.dp,
                                if (info?.solar == today) colors.primary else colors.outlineVariant)
                        if (info == null) Spacer(cell) else {
                            Column(cell.background(if (active) vermilion else colors.surface)
                                .clickable { select(info.solar) }.padding(vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(info.solar.dayOfMonth.toString(), fontSize = 18.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else if (column == 6) colors.primary else colors.onSurface)
                                Text("${info.lunar.day}/${info.lunar.month}", fontSize = 11.sp, lineHeight = 15.sp,
                                    color = if (active) Color.White else colors.onSurfaceVariant)
                                Box(Modifier.size(5.dp).background(
                                    if (info.solar !in byDay) Color.Transparent else if (active) Color.White else colors.primary,
                                    RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
        }
        CalendarTools(date)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.selected_events), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            val add = stringResource(R.string.add_event)
            FilledTonalIconButton(onClick = { adding = date.toEpochDay() },
                modifier = Modifier.semantics { contentDescription = add }) { Text("+", fontSize = 24.sp) }
        }
        if (selectedEvents.isEmpty()) Text(stringResource(R.string.empty_day), color = colors.onSurfaceVariant)
        selectedEvents.forEach { event ->
            Text(event.title, Modifier.fillMaxWidth().clickable { viewing = event.id }.padding(vertical = 6.dp))
        }
        HorizontalDivider(Modifier.padding(vertical = 6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.upcoming), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = showAll) { Text(stringResource(R.string.view_all)) }
        }
        if (upcoming.isEmpty()) Text(stringResource(R.string.empty_upcoming), color = colors.onSurfaceVariant)
        upcoming.forEach { event ->
            Row(Modifier.fillMaxWidth().clickable { viewing = event.id}.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(event.title, fontWeight = FontWeight.SemiBold)
                    Text(event.date.format(numericDate), style = MaterialTheme.typography.bodySmall)
                }
                Text(stringResource(R.string.in_days, event.epochDay - today.toEpochDay()), color = colors.primary)
            }
        }
    }
    if (details) {
        AlertDialog(onDismissRequest = { details = false },
            title = { Text(weekday(date) + " · " + date.format(numericDate)) },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(context.lunarLabel(date))
                Text(yearName(VietnamCalendar.toLunar(date).year))
                selectedEvents.forEach {
                    HorizontalDivider()
                    Text(it.title, fontWeight = FontWeight.Bold)
                    if (it.description.isNotBlank()) Text(it.description)
                }
            } },
            confirmButton = { TextButton(onClick = { details = false; adding = date.toEpochDay() }) {
                Text(stringResource(R.string.add_event))
            } },
            dismissButton = { TextButton(onClick = { details = false }) { Text(stringResource(R.string.done)) } })
    }
    events.find { it.id == viewing }?.let { event ->
        AlertDialog(onDismissRequest = { viewing = null }, title = { Text(event.title, maxLines = 3) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                TextButton(onClick = {
                    select(event.date)
                    viewing = null
                    scope.launch { scroll.animateScrollTo(0) }
                }) { Text(event.date.format(numericDate) + " · " + context.lunarLabel(event.date)) }
                Text(event.description)
                GoogleCalendarButton(event.date, event.title, event.description)
            } },
            confirmButton = { Button(onClick = { viewing = null; editing = event.id }) { Text(stringResource(R.string.edit)) } },
            dismissButton = { TextButton(onClick = { viewing = null; deleting = event.id }) {
                Text(stringResource(R.string.remove), color = colors.error)
            } })
    }
    EventDialogs(adding?.let(LocalDate::ofEpochDay) ?: date, events, dao,
        if (adding != null) "" else editing, deleting,
        { adding = null; deleting = null; editing = null }, select)
}

@Composable
private fun MonthArrow(target: LocalDate, label: Int, symbol: String, select: (LocalDate) -> Unit) {
    val description = stringResource(label)
    IconButton(onClick = { select(target) }, enabled = target in VietnamCalendar.supported,
        modifier = Modifier.semantics { contentDescription = description }) { Text(symbol, fontSize = 26.sp) }
}

@Composable
private fun DayBanner(date: LocalDate, open: () -> Unit) {
    val night = NightPalette.current
    val sky = if (night) Color(0xFF132733) else Color(0xFFFFECD6)
    Surface(onClick = open, shape = RoundedCornerShape(20.dp)) {
        Box(Modifier.fillMaxWidth()) {
            Image(painterResource(if (night) R.drawable.landscape_night else R.drawable.landscape_day),
                null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alignment = Alignment.BottomCenter)
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                0f to sky, .64f to sky.copy(alpha = .93f), 1f to sky.copy(alpha = .18f))))
            Crossfade(date, label = "Day overview") { day ->
                val lunar = VietnamCalendar.toLunar(day)
                Row(Modifier.fillMaxWidth().heightIn(min = 116.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(day.dayOfMonth.toString(), fontSize = 56.sp, lineHeight = 62.sp,
                        fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(weekday(day), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(lunarName(lunar), fontWeight = FontWeight.SemiBold)
                        Text(yearName(lunar.year), style = MaterialTheme.typography.bodyMedium)
                        if (lunar.day == 1 && lunar.month == 1 && !lunar.isLeapMonth) Text(stringResource(R.string.tet))
                    }
                }
            }
        }
    }
}
