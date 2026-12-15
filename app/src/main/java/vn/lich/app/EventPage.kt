package vn.lich.app

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.launch
import vn.lich.calendar.VietnamCalendar

private val types = mapOf("OTHER" to R.string.other_event, "BIRTHDAY" to R.string.birthday,
    "MEMORIAL" to R.string.anniversary, "NOTE" to R.string.event_note)

@Composable
internal fun EventPage(date: LocalDate, today: LocalDate, events: List<CalendarEvent>, dao: EventDao,
                      select: (LocalDate) -> Unit) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var onlyDay by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val visible = remember(events, query, date, onlyDay, today) {
        events.filter {
            (!onlyDay || it.date == date) &&
                (it.title.contains(query.trim(), true) || it.description.contains(query.trim(), true))
        }.sortedBy { if (it.date >= today) it.epochDay else Long.MAX_VALUE / 2 - it.epochDay }
    }
    LazyColumn(Modifier.fillMaxSize().imePadding(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Button(onClick = { editing = "" }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.add_event))
            }
            OutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.find_event)) })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!onlyDay, { onlyDay = false }, { Text(stringResource(R.string.all_events)) })
                FilterChip(onlyDay, { onlyDay = true }, { Text(date.format(numericDate)) })
                IconButton(onClick = { pickSolar(context, date) { select(it); onlyDay = true } }) {
                    Glyph(R.drawable.ic_calendar, stringResource(R.string.pick_date))
                }
            }
        }
        if (visible.isEmpty()) item { Text(stringResource(R.string.no_events)) }
        items(visible, key = { it.id }) { event ->
            OutlinedCard(onClick = { select(event.date); onlyDay = true }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val remaining = event.epochDay - today.toEpochDay()
                    Text(stringResource(types.getValue(event.type)), color = MaterialTheme.colorScheme.primary)
                    Text(event.title, style = MaterialTheme.typography.titleLarge)
                    Text(event.date.format(numericDate) + " · " + context.lunarLabel(event.date))
                    if (remaining == 0L) Text(stringResource(R.string.today))
                    if (remaining > 0) Text(stringResource(R.string.in_days, remaining))
                    if (event.description.isNotEmpty()) Text(event.description)
                    GoogleCalendarButton(event.date, event.title, event.description)
                    Row(Modifier.align(Alignment.End)) {
                        TextButton(onClick = { editing = event.id }) { Text(stringResource(R.string.edit)) }
                        TextButton(onClick = { deleting = event.id }) {
                            Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
    EventDialogs(date, events, dao, editing, deleting, { editing = null; deleting = null }) {
        select(it)
        query = ""
        onlyDay = true
    }
}

@Composable
internal fun EventDialogs(date: LocalDate, events: List<CalendarEvent>, dao: EventDao,
                          editing: String?, deleting: String?, close: () -> Unit, saved: (LocalDate) -> Unit) {
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun write(operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                operation()
            } catch (_: SQLiteException) {
                error = true
            } finally {
                busy = false
            }
        }
    }
    val existing = events.find { it.id == editing }
    if (editing == "" || existing != null) {
        EventEditor(existing, date, busy, close) { event ->
            write {
                dao.save(event)
                saved(event.date)
                close()
            }
        }
    }
    events.find { it.id == deleting }?.let { event ->
        AlertDialog(onDismissRequest = close, title = { Text(stringResource(R.string.remove_event)) },
            text = { Text(event.title + "\n" + event.date.format(numericDate)) },
            confirmButton = { TextButton(enabled = !busy, onClick = {
                write { dao.delete(event); close() }
            }) { Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = close) { Text(stringResource(android.R.string.cancel)) } })
    }
    if (error) AlertDialog(onDismissRequest = { error = false }, text = { Text(stringResource(R.string.event_error)) },
        confirmButton = { TextButton(onClick = { error = false }) { Text(stringResource(android.R.string.ok)) } })
}

@Composable
internal fun EventEditor(event: CalendarEvent?, initial: LocalDate, busy: Boolean,
                        dismiss: () -> Unit, save: (CalendarEvent) -> Unit) {
    val context = LocalContext.current
    val id = rememberSaveable { event?.id ?: UUID.randomUUID().toString() }
    var title by rememberSaveable { mutableStateOf(event?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(event?.description.orEmpty()) }
    var type by rememberSaveable { mutableStateOf(event?.type ?: "OTHER") }
    var solar by rememberSaveable { mutableLongStateOf(event?.epochDay ?: initial.toEpochDay()) }
    var lunar by rememberSaveable { mutableStateOf(event?.lunar ?: false) }
    val day = LocalDate.ofEpochDay(solar)
    val original = VietnamCalendar.toLunar(day)
    var input by rememberSaveable { mutableStateOf("${original.day}/${original.month}/${original.year}") }
    var leap by rememberSaveable { mutableStateOf(original.isLeapMonth) }
    val parsed = parseLunarInput(input)
    val canLeap = parsed != null && parsed.year in 1899..2100 && VietnamCalendar.getLeapMonth(parsed.year) == parsed.month
    val result = if (lunar) eventSolarDate(input, canLeap && leap) else day
    AlertDialog(onDismissRequest = { if (!busy) dismiss() },
        title = { Text(stringResource(if (event == null) R.string.add_event else R.string.edit_event)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.event_title)) })
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    types.forEach { (key, label) ->
                        FilterChip(type == key, { type = key }, { Text(stringResource(label)) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!lunar, { solar = result?.toEpochDay() ?: solar; lunar = false },
                        { Text(stringResource(R.string.solar)) })
                    FilterChip(lunar, {
                        if (!lunar) {
                            input = "${original.day}/${original.month}/${original.year}"
                            leap = original.isLeapMonth
                            lunar = true
                        }
                    }, { Text(stringResource(R.string.lunar)) })
                }
                if (lunar) {
                    OutlinedTextField(input, { input = it; leap = false }, singleLine = true,
                        label = { Text(stringResource(R.string.day_hint)) }, isError = result == null)
                    if (canLeap) Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(leap, { leap = it })
                        Text(stringResource(R.string.leap))
                    }
                    if (result == null) Text(stringResource(R.string.invalid), color = MaterialTheme.colorScheme.error)
                    else Text(stringResource(R.string.solar) + " · " + result.format(numericDate))
                } else {
                    OutlinedButton(onClick = { pickSolar(context, day) { solar = it.toEpochDay() } }) {
                        Glyph(R.drawable.ic_calendar)
                        Text(day.format(numericDate), Modifier.padding(start = 8.dp))
                    }
                    Text(context.lunarLabel(day))
                }
                OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.event_note)) })
                GoogleCalendarButton(result, title, description)
            }
        },
        confirmButton = {
            Button(enabled = title.isNotBlank() && result != null && !busy, onClick = {
                result?.let { save(CalendarEvent(id, title.trim(), description.trim(), it.toEpochDay(), lunar, type)) }
            }) { Text(stringResource(R.string.save_event)) }
        },
        dismissButton = { TextButton(onClick = dismiss, enabled = !busy) { Text(stringResource(android.R.string.cancel)) } })
}
