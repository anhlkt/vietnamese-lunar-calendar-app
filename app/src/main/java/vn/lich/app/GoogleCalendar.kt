package vn.lich.app

import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

internal data class CalendarInterval(val start: Long, val end: Long)

internal fun calendarInterval(day: LocalDate, allDay: Boolean, start: Int, end: Int): CalendarInterval {
    if (allDay) {
        // Android stores all-day boundaries at UTC midnight with an exclusive end.
        return CalendarInterval(day.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
            day.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
    }
    require(start in 0..1439 && end in 0..1439 && start != end)
    val midnight = day.atStartOfDay().toInstant(ZoneOffset.ofHours(7))
    val endMinutes = if (end < start) end + 1440 else end
    return CalendarInterval(midnight.plusSeconds(start * 60L).toEpochMilli(),
        midnight.plusSeconds(endMinutes * 60L).toEpochMilli())
}

@Composable
internal fun GoogleCalendarButton(day: LocalDate?, title: String, note: String) {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, enabled = day != null && title.isNotBlank()) {
        Text(stringResource(R.string.google_add))
    }
    if (!open || day == null) return
    var allDay by rememberSaveable { mutableStateOf(true) }
    var start by rememberSaveable { mutableIntStateOf(540) }
    var end by rememberSaveable { mutableIntStateOf(600) }
    var unavailable by rememberSaveable { mutableStateOf(false) }
    AlertDialog(onDismissRequest = { open = false }, title = { Text("Google Calendar") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title.trim(), style = MaterialTheme.typography.titleMedium)
                Text(day.format(numericDate) + " · " + context.lunarLabel(day))
                if (note.isNotBlank()) Text(note.trim())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(allDay, { allDay = it })
                    Text(stringResource(R.string.all_day))
                }
                if (!allDay) {
                    TimeField(R.string.time_start, start) { start = it }
                    TimeField(R.string.time_end, end) { end = it }
                    if (end < start) Text(stringResource(R.string.next_day_end))
                    if (start == end) Text(stringResource(R.string.equal_times), color = MaterialTheme.colorScheme.error)
                }
                Text(stringResource(R.string.google_copy), style = MaterialTheme.typography.bodySmall)
                if (unavailable) Text(stringResource(R.string.google_missing), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = allDay || start != end, onClick = {
                val interval = calendarInterval(day, allDay, start, end)
                val intent = Intent(Intent.ACTION_INSERT).apply {
                    setDataAndType(CalendarContract.Events.CONTENT_URI, "vnd.android.cursor.dir/event")
                    setPackage("com.google.android.calendar")
                    putExtra(CalendarContract.Events.TITLE, title.trim())
                    putExtra(CalendarContract.Events.DESCRIPTION, note.trim())
                    putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, allDay)
                    putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, interval.start)
                    putExtra(CalendarContract.EXTRA_EVENT_END_TIME, interval.end)
                    putExtra(CalendarContract.Events.EVENT_TIMEZONE, if (allDay) "UTC" else "Asia/Ho_Chi_Minh")
                }
                try {
                    context.startActivity(intent)
                    open = false
                } catch (_: ActivityNotFoundException) {
                    unavailable = true
                } catch (_: SecurityException) {
                    unavailable = true
                }
            }) { Text(stringResource(R.string.google_open)) }
        },
        dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(android.R.string.cancel)) } })
}

@Composable
private fun TimeField(label: Int, minutes: Int, change: (Int) -> Unit) {
    val context = LocalContext.current
    val time = LocalTime.of(minutes / 60, minutes % 60)
    OutlinedButton(onClick = {
        TimePickerDialog(context, { _, hour, minute -> change(hour * 60 + minute) },
            time.hour, time.minute, true).show()
    }) { Text(stringResource(label) + " · " + time + " (UTC+7)") }
}
