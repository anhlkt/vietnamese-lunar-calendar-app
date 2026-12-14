package vn.lich.app

import android.app.DatePickerDialog
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role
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
private val NightPalette = compositionLocalOf { false }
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
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val date = selected?.let(LocalDate::ofEpochDay) ?: today
    val select: (LocalDate) -> Unit = { if (it in VietnamCalendar.supported) selected = it.toEpochDay() }
    val labels = listOf(R.string.today, R.string.month_tab, R.string.tools)
    val icons = listOf(R.drawable.ic_calendar, R.drawable.ic_month, R.drawable.ic_layers)
    val pages = rememberSaveableStateHolder()
    BackHandler(tab != 0 && !settings) { tab = 0 }
    Scaffold(topBar = {
        Row(Modifier.fillMaxWidth().background(if (NightPalette.current) MaterialTheme.colorScheme.surface else vermilion).statusBarsPadding().heightIn(min = 60.dp)
            .padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                Glyph(R.drawable.ic_calendar)
                Text(stringResource(R.string.brand), Modifier.weight(1f).padding(horizontal = 14.dp),
                    fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Glyph(R.drawable.ic_offline, stringResource(R.string.offline))
            }
        }
    }, bottomBar = {
        HorizontalDivider()
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            labels.forEachIndexed { index, label ->
                NavigationBarItem(selected = tab == index, onClick = { tab = index },
                    icon = { Glyph(icons[index]) }, label = { Text(stringResource(label)) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary))
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (date !in VietnamCalendar.supported && tab == 0) Text(stringResource(R.string.outside_calendar))
            else when (tab) {
                0 -> TodayPage(date, today, select) { selected = null }
                1 -> MonthPage(date.coerceIn(VietnamCalendar.supported), today, select)
                2 -> pages.SaveableStateProvider("converter") {
                    ConverterPage(date.coerceIn(VietnamCalendar.supported)) { settings = true }
                }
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
    WidgetToggle(R.string.widget_transparent, appearance.transparent) { update(appearance.copy(transparent = it)) }
    if (appearance.transparent) WidgetToggle(R.string.widget_contrast, appearance.contrast) {
        update(appearance.copy(contrast = it))
    }
    WidgetToggle(R.string.widget_bold, appearance.bold) { update(appearance.copy(bold = it)) }
}

@Composable
private fun WidgetToggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = checked, role = Role.Switch,
        onValueChange = change), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun TodayPage(date: LocalDate, today: LocalDate, select: (LocalDate) -> Unit, reset: () -> Unit) {
    val lunar = VietnamCalendar.toLunar(date)
    val context = LocalContext.current
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(date) {
        var distance = 0f
        detectHorizontalDragGestures(onDragStart = { distance = 0f }, onDragEnd = {
            if (kotlin.math.abs(distance) > 48.dp.toPx()) select(date.plusDays(if (distance < 0) 1 else -1))
        }) { _, delta -> distance += delta }
    }) {
        val height = maxHeight
        val night = NightPalette.current
        Image(painterResource(if (night) R.drawable.landscape_night else R.drawable.landscape_day), null,
            Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        val sky = if (night) MaterialTheme.colorScheme.background else Color(0xFFFFF5E8)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to sky.copy(alpha = .42f), .48f to sky.copy(alpha = .30f), .78f to Color.Transparent)))
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = height),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height((height * .055f).coerceIn(14.dp, 42.dp)))
            Surface(onClick = reset, shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary) {
                Row(Modifier.widthIn(min = 132.dp).heightIn(min = 48.dp).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_calendar), null, Modifier.size(18.dp))
                    Text(stringResource(if (date == today) R.string.today else R.string.back_today),
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(weekday(date), fontSize = 33.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.solar_month, date.monthValue, date.year), fontSize = 20.sp)
            TextButton(onClick = { pickSolar(context, date, select) }) {
                Crossfade(date.dayOfMonth, animationSpec = tween(160), label = "selected day") { day ->
                    Box(Modifier.widthIn(min = 172.dp), contentAlignment = Alignment.Center) {
                        Text(day.toString(), fontSize = 126.sp, lineHeight = 136.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(lunarName(lunar), Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                    color = MaterialTheme.colorScheme.primary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(yearName(lunar.year), Modifier.padding(6.dp), fontSize = 20.sp)
            if (lunar.month == 1 && lunar.day == 1 && !lunar.isLeapMonth)
                Text(stringResource(R.string.tet), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
