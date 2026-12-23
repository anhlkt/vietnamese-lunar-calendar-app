package vn.lich.app

import android.app.DatePickerDialog
import kotlinx.coroutines.launch
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import vn.lich.calendar.LunarDate
import vn.lich.calendar.VietnamCalendar

internal val vermilion = Color(0xFFB63627)
private val themeLabels = listOf(R.string.system_theme, R.string.light_theme, R.string.dark_theme)
private val ThemeChoice = compositionLocalOf { 0 }
internal val NightPalette = compositionLocalOf { false }
private val ChangeTheme = compositionLocalOf<(Int) -> Unit> { {} }
internal val numericDate = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)

@Composable
fun CalendarTheme(content: @Composable () -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    var choice by remember { mutableIntStateOf(prefs.getInt("theme", 1)) }
    val dark = choice == 2 || (choice == 0 && isSystemInDarkTheme())
    val colors = if (dark) darkColorScheme(primary = Color(0xFFFFB79A), primaryContainer = Color(0xFF46322F),
            background = Color(0xFF14242E), surface = Color(0xFF172A35), surfaceContainer = Color(0xFF223845),
            onBackground = Color(0xFFF6F1EA), onSurface = Color(0xFFF6F1EA),
            onSurfaceVariant = Color(0xFFD1C9C2), outlineVariant = Color(0xFF41525A))
        else lightColorScheme(primary = vermilion, primaryContainer = Color(0xFFFBE9E5),
            background = Color.White, surface = Color.White, onSurface = Color(0xFF241F1E),
            outlineVariant = Color(0xFFE8E0DD))
    CompositionLocalProvider(NightPalette provides dark, ThemeChoice provides choice, ChangeTheme provides { value ->
        choice = value
        prefs.edit().putInt("theme", value).apply()
    }) { MaterialTheme(colorScheme = colors, content = content) }
}

@Composable
internal fun Glyph(id: Int, description: String? = null) {
    Icon(painterResource(id), description)
}

@Composable
internal fun lunarName(date: LunarDate): String {
    val day = if (date.day <= 10) stringResource(R.string.early_day, date.day) else date.day.toString()
    val month = when (date.month) {
        1 -> stringResource(R.string.lunar_first)
        12 -> stringResource(R.string.lunar_last)
        else -> date.month.toString()
    }
    val name = stringResource(R.string.lunar_name, day, month)
    return if (date.isLeapMonth) stringResource(R.string.leap_suffix, name) else name
}

private val stems = "Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý".split(" ")
private val branches = "Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi".split(" ")
@Composable
internal fun yearName(year: Int) = stringResource(R.string.cyclic_year,
    stems[(year - 4) % 10] + " " + branches[(year - 4) % 12])

@Composable
internal fun weekday(date: LocalDate): String {
    val locale = LocalContext.current.resources.configuration.locales[0]
    return date.dayOfWeek.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.titlecase(locale) }
}

internal fun pickSolar(context: Context, initial: LocalDate, select: (LocalDate) -> Unit) {
    val picker = DatePickerDialog(context, { _, y, m, d -> select(LocalDate.of(y, m + 1, d)) },
        initial.year, initial.monthValue - 1, initial.dayOfMonth)
    val zone = ZoneId.systemDefault()
    picker.datePicker.minDate = VietnamCalendar.supported.start.atStartOfDay(zone).toInstant().toEpochMilli()
    picker.datePicker.maxDate = VietnamCalendar.supported.endInclusive.atStartOfDay(zone).toInstant().toEpochMilli()
    picker.show()
}

@Composable
fun CalendarHome(today: LocalDate, xiaomi: Boolean, backgroundSettings: () -> Unit) {
    var managing by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val date = selected?.let(LocalDate::ofEpochDay) ?: today
    val select: (LocalDate) -> Unit = { if (it in VietnamCalendar.supported) selected = it.toEpochDay() }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val dao = remember { EventDatabase.get(context.applicationContext).events() }
    val events by remember(dao) { dao.observe() }.collectAsState(emptyList())
    BackHandler(managing && !settings) { managing = false }
    Scaffold(topBar = {
        Row(Modifier.fillMaxWidth().background(if (NightPalette.current) MaterialTheme.colorScheme.surface else vermilion).statusBarsPadding().heightIn(min = 60.dp)
            .padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                if (!managing) {
                    TextButton(onClick = { pickSolar(context, date.coerceIn(VietnamCalendar.supported), select) },
                        modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.grid_month, date.monthValue, date.year),
                            color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { selected = null; scope.launch { scroll.animateScrollTo(0) } }, border = BorderStroke(1.dp, Color.White.copy(alpha = .65f)),
                        contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Text(stringResource(R.string.today), color = Color.White)
                    }
                } else {
                    val backLabel = stringResource(R.string.calendar_tab)
                    IconButton(onClick = { managing = false }) {
                        Text("‹", Modifier.semantics { contentDescription = backLabel }, fontSize = 30.sp)
                    }
                    Text(stringResource(R.string.events_tab), Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { settings = true }) {
                    Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                }
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                managing -> EventPage(date.coerceIn(VietnamCalendar.supported), today, events, dao, select)
                date !in VietnamCalendar.supported -> Text(stringResource(R.string.outside_calendar))
                else -> MonthPage(date, today, scroll, events, dao, select) { managing = true }
            }
        }
    }
    if (settings) {
        val change = ChangeTheme.current
        AlertDialog(onDismissRequest = { settings = false }, title = { Text(stringResource(R.string.settings)) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.theme), fontWeight = FontWeight.Bold)
                themeLabels.forEachIndexed { index, label ->
                    Row(Modifier.fillMaxWidth().clickable { change(index) }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = ThemeChoice.current == index, onClick = { change(index) })
                        Text(stringResource(label))
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                ReminderSetting()
                WidgetAppearanceSettings()
                if (xiaomi) TextButton(onClick = { settings = false; backgroundSettings() }) {
                    Text(stringResource(R.string.background_title))
                }
            } }, confirmButton = { TextButton(onClick = { settings = false }) { Text(stringResource(R.string.done)) } })
    }
}

@Composable
private fun WidgetAppearanceSettings() {
    val context = LocalContext.current
    var appearance by remember { mutableStateOf(WidgetAppearance.read(context)) }
    fun update(value: WidgetAppearance) {
        value.applyToWidgets(context)
        appearance = value
    }
    Text(stringResource(R.string.widget_settings), fontWeight = FontWeight.Bold)
    SettingsToggle(R.string.widget_transparent, appearance.transparent) { update(appearance.copy(transparent = it)) }
    if (appearance.transparent) SettingsToggle(R.string.widget_contrast, appearance.contrast) {
        update(appearance.copy(contrast = it))
    }
    SettingsToggle(R.string.widget_bold, appearance.bold) { update(appearance.copy(bold = it)) }
    Text(stringResource(R.string.widget_ink), fontWeight = FontWeight.SemiBold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        WidgetInk.entries.forEach { ink ->
            FilterChip(selected = appearance.ink == ink, onClick = { update(appearance.copy(ink = ink)) },
                label = { Text(stringResource(ink.label)) })
        }
    }
}

@Composable
internal fun SettingsToggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = checked, role = Role.Switch,
        onValueChange = change), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
