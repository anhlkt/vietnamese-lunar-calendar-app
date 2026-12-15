package vn.lich.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import vn.lich.calendar.LunarDate
import vn.lich.calendar.VietnamCalendar

private enum class Tool { CONVERT, LIST, DISTANCE, OFFSET }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarTools(date: LocalDate) {
    var tool by rememberSaveable { mutableStateOf<Tool?>(null) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = { tool = Tool.CONVERT }, modifier = Modifier.weight(1f)) {
            Glyph(R.drawable.ic_swap)
            Text(stringResource(R.string.convert), Modifier.padding(start = 8.dp))
        }
        OutlinedButton(onClick = { tool = Tool.LIST }, modifier = Modifier.weight(1f)) {
            Glyph(R.drawable.ic_layers)
            Text(stringResource(R.string.tools), Modifier.padding(start = 8.dp))
        }
    }
    val active = tool ?: return
    ModalBottomSheet(onDismissRequest = { tool = null },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        if (active == Tool.CONVERT) {
            ConverterPage(date)
        } else {
            Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (active == Tool.LIST) {
                    Text(stringResource(R.string.tools), style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = { tool = Tool.DISTANCE }) { Text(stringResource(R.string.distance)) }
                    TextButton(onClick = { tool = Tool.OFFSET }) { Text(stringResource(R.string.offset_days)) }
                } else {
                    TextButton(onClick = { tool = Tool.LIST }) { Text("‹ " + stringResource(R.string.tools)) }
                    DateCalculation(date, active == Tool.DISTANCE)
                }
            }
        }
    }
}

@Composable
private fun DateCalculation(initial: LocalDate, distance: Boolean) {
    val context = LocalContext.current
    var start by rememberSaveable { mutableStateOf(initial) }
    var end by rememberSaveable { mutableStateOf(initial) }
    var offset by rememberSaveable { mutableStateOf("1") }
    Text(stringResource(if (distance) R.string.distance else R.string.offset_days),
        style = MaterialTheme.typography.titleLarge)
    OutlinedButton(onClick = { pickSolar(context, start) { start = it } }) {
        Text(start.format(numericDate))
    }
    if (distance) {
        OutlinedButton(onClick = { pickSolar(context, end) { end = it } }) {
            Text(end.format(numericDate))
        }
        Text(stringResource(R.string.day_count, kotlin.math.abs(start.toEpochDay() - end.toEpochDay())))
    } else {
        val result = offset.trim().toIntOrNull()?.let { start.plusDays(it.toLong()) }
            ?.takeIf { it in VietnamCalendar.supported }
        OutlinedTextField(offset, { offset = it }, label = { Text(stringResource(R.string.day_delta)) },
            singleLine = true, isError = result == null)
        if (result == null) Text(stringResource(R.string.invalid), color = MaterialTheme.colorScheme.error)
        else Text(result.format(numericDate) + " · " + context.lunarLabel(result))
    }
}

@Composable
internal fun ConverterPage(initial: LocalDate) {
    var solar by rememberSaveable { mutableLongStateOf(initial.toEpochDay()) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    val date = LocalDate.ofEpochDay(solar)
    val lunar = VietnamCalendar.toLunar(date)
    var input by rememberSaveable(solar) { mutableStateOf("${lunar.day}/${lunar.month}/${lunar.year}") }
    var leap by rememberSaveable(solar) { mutableStateOf(lunar.isLeapMonth) }
    val parts = input.split('/')
    val candidate = if (parts.size == 3) {
        val (d, m, y) = parts.map { it.trim().toIntOrNull() }
        if (d != null && m != null && y != null) LunarDate(d, m, y) else null
    } else null
    val canLeap = candidate != null && candidate.year in 1899..2100 &&
        VietnamCalendar.getLeapMonth(candidate.year) == candidate.month
    val converted = candidate?.let {
        try { VietnamCalendar.toSolar(it.copy(isLeapMonth = canLeap && leap)) }
        catch (e: IllegalArgumentException) { null }
    }
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        OutlinedCard(colors = CardDefaults.outlinedCardColors(containerColor = colors.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Glyph(R.drawable.ic_swap)
                    Text(stringResource(R.string.convert), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(14.dp), color = colors.surfaceContainer) {
                    Row(Modifier.fillMaxWidth().padding(3.dp)) {
                        listOf(false, true).forEach { mode ->
                            Surface(onClick = { reverse = mode }, modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp), color = if (reverse == mode) vermilion else Color.Transparent) {
                                Box(Modifier.heightIn(min = 42.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                                    Text(stringResource(if (mode) R.string.lunar_solar else R.string.solar_lunar),
                                        color = if (reverse == mode) Color.White else colors.onSurface, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
                if (reverse) {
                    OutlinedTextField(input, { input = it; leap = false }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.input_lunar)) }, placeholder = { Text(stringResource(R.string.day_hint)) },
                        isError = converted == null, supportingText = if (converted == null) ({ Text(stringResource(R.string.invalid)) }) else null)
                    if (canLeap) Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(leap, { leap = it })
                        Text(stringResource(R.string.leap))
                    }
                } else {
                    Text(stringResource(R.string.input_solar))
                    OutlinedButton(onClick = { pickSolar(context, date) { solar = it.toEpochDay() } },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                        Glyph(R.drawable.ic_calendar)
                        Text(date.format(numericDate), Modifier.weight(1f).padding(horizontal = 12.dp), color = colors.onSurface)
                    }
                }
                if (!reverse || converted != null) {
                    Surface(shape = RoundedCornerShape(14.dp), color = colors.primaryContainer) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Glyph(if (reverse) R.drawable.ic_calendar else R.drawable.ic_moon)
                            Column {
                                Text(if (reverse) converted!!.format(numericDate) else lunarName(lunar),
                                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                                Text(if (reverse) weekday(converted!!) else yearName(lunar.year))
                            }
                        }
                    }
                }
            }
        }
    }
}
