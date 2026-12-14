package vn.lich.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.app.AlarmManager
import android.content.ComponentName
import android.util.TypedValue
import java.time.Clock
import java.time.ZoneOffset
import vn.lich.calendar.vietnamToday

internal data class WidgetAppearance(val transparent: Boolean, val bold: Boolean) {
    companion object {
        fun read(context: Context): WidgetAppearance {
            val prefs = context.getSharedPreferences("widget_appearance", Context.MODE_PRIVATE)
            return WidgetAppearance(prefs.getBoolean("transparent", false), prefs.getBoolean("bold", false))
        }
    }

    fun applyToWidgets(context: Context) {
        context.getSharedPreferences("widget_appearance", Context.MODE_PRIVATE).edit()
            .putBoolean("transparent", transparent).putBoolean("bold", bold).apply()
        val manager = AppWidgetManager.getInstance(context)
        for (provider in listOf(ClockWidget(), SquareClockWidget())) {
            val ids = manager.getAppWidgetIds(ComponentName(context, provider.javaClass))
            if (ids.isNotEmpty()) provider.onUpdate(context, manager, ids)
        }
    }

    fun layout(original: Int) = when {
        transparent && bold -> R.layout.widget_clear_bold
        transparent -> R.layout.widget_clear
        bold -> R.layout.widget_solid_bold
        else -> original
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
        val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val today = vietnamToday(Clock.systemUTC())
        val label = context.lunarLabel(today)
        val appearance = WidgetAppearance.read(context)
        for (id in ids) {
            val layout = manager.getAppWidgetInfo(id)?.initialLayout ?: continue
            val views = RemoteViews(context.packageName, appearance.layout(layout))
            if (layout == R.layout.widget_square && (appearance.bold || appearance.transparent)) {
                views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 36f)
                views.setCharSequence(R.id.widget_date, "setFormat12Hour", "EEE, dd/MM")
                views.setCharSequence(R.id.widget_date, "setFormat24Hour", "EEE, dd/MM")
            }
            views.setTextViewText(R.id.lunar_date, label)
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            manager.updateAppWidget(id, views)
        }
        val midnight = today.plusDays(1).atStartOfDay().toInstant(ZoneOffset.ofHours(7)).toEpochMilli()
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, midnight, midnightIntent(context))
    }
}

class SquareClockWidget : ClockWidget()
