package vn.lich.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.app.AlarmManager
import android.content.ComponentName
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import java.time.Clock
import java.time.ZoneOffset
import vn.lich.calendar.vietnamToday

internal enum class WidgetInk(val label: Int, val color: Int?) {
    AUTO(R.string.ink_auto, null),
    BLACK(R.string.ink_black, Color.BLACK),
    WHITE(R.string.ink_white, Color.WHITE)
}

internal data class WidgetAppearance(val transparent: Boolean, val bold: Boolean, val contrast: Boolean, val ink: WidgetInk) {
    companion object {
        fun read(context: Context): WidgetAppearance {
            val prefs = context.getSharedPreferences("widget_appearance", Context.MODE_PRIVATE)
            return WidgetAppearance(prefs.getBoolean("transparent", false), prefs.getBoolean("bold", false),
                prefs.getBoolean("contrast", true),
                WidgetInk.entries.find { it.name == prefs.getString("ink", null) } ?: WidgetInk.AUTO)
        }
    }

    fun applyToWidgets(context: Context) {
        context.getSharedPreferences("widget_appearance", Context.MODE_PRIVATE).edit()
            .putBoolean("transparent", transparent).putBoolean("bold", bold).putBoolean("contrast", contrast)
            .putString("ink", ink.name).apply()
        val manager = AppWidgetManager.getInstance(context)
        for (provider in listOf(ClockWidget(), SquareClockWidget(), TallClockWidget())) {
            val ids = manager.getAppWidgetIds(ComponentName(context, provider.javaClass))
            if (ids.isNotEmpty()) provider.onUpdate(context, manager, ids)
        }
    }

    fun styled(text: String): CharSequence = if (!bold) text else SpannableString(text).apply {
        setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    }
}

open class ClockWidget : AppWidgetProvider() {
    private fun midnightIntent(context: Context) = PendingIntent.getBroadcast(context, 0,
        Intent(context, javaClass).setAction("vn.lich.app.REFRESH_DAY"), PendingIntent.FLAG_IMMUTABLE)

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "vn.lich.app.REFRESH_DAY", Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_DATE_CHANGED -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, javaClass))
                if (ids.isNotEmpty()) onUpdate(context, manager, ids)
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(midnightIntent(context))
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.OPEN_TODAY
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openApp = PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val today = vietnamToday(Clock.systemUTC())
        val label = context.lunarLabel(today)
        val appearance = WidgetAppearance.read(context)
        for (id in ids) {
            val layout = manager.getAppWidgetInfo(id)?.initialLayout ?: continue
            val views = RemoteViews(context.packageName, layout)
            val background = when {
                appearance.transparent -> 0
                appearance.ink == WidgetInk.WHITE -> R.drawable.widget_dark
                else -> R.drawable.widget_background
            }
            val panel = when {
                !appearance.transparent || !appearance.contrast -> 0
                appearance.ink == WidgetInk.BLACK -> R.drawable.widget_light_panel
                else -> R.drawable.widget_contrast_panel
            }
            views.setInt(R.id.widget_root, "setBackgroundResource", background)
            views.setInt(R.id.widget_panel, "setBackgroundResource", panel)
            val dateFormat = when (layout) {
                R.layout.widget_wide -> "dd/MM/yyyy"
                R.layout.widget_tall -> "EEEE\ndd/MM/yyyy"
                else -> "EEE, dd/MM"
            }
            for ((viewId, pattern) in listOf(R.id.widget_time to "HH:mm", R.id.widget_date to dateFormat)) {
                val format = appearance.styled(pattern)
                views.setCharSequence(viewId, "setFormat12Hour", format)
                views.setCharSequence(viewId, "setFormat24Hour", format)
            }
            val overrideColor = appearance.ink.color ?: if (appearance.transparent) Color.WHITE else null
            val accent = overrideColor ?: Color.rgb(129, 46, 36)
            views.setTextColor(R.id.widget_time, accent)
            views.setTextColor(R.id.lunar_date, accent)
            views.setTextColor(R.id.widget_date, overrideColor ?: Color.rgb(37, 32, 30))
            views.setTextViewText(R.id.lunar_date, appearance.styled(label))
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            manager.updateAppWidget(id, views)
        }
        val midnight = today.plusDays(1).atStartOfDay().toInstant(ZoneOffset.ofHours(7)).toEpochMilli()
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, midnight, midnightIntent(context))
    }
}

class SquareClockWidget : ClockWidget()
class TallClockWidget : ClockWidget()
