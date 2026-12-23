package vn.lich.app

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import java.time.*
import vn.lich.calendar.VietnamCalendar

private val vietnam = ZoneOffset.ofHours(7)
private const val channelId = "lunar_days"
private const val notificationId = 115

internal fun nextReminder(now: Instant, lastSent: String?): Instant? {
    val today = now.atOffset(vietnam).toLocalDate()
    var date = maxOf(today, VietnamCalendar.supported.start)
    while (date <= VietnamCalendar.supported.endInclusive) {
        val day = VietnamCalendar.toLunar(date).day
        if ((day == 1 || day == 15) && date.toString() != lastSent) {
            return maxOf(now, date.atTime(7, 0).toInstant(vietnam))
        }
        date = date.plusDays(1)
    }
    return null
}

class LunarReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = reconcile(context)

    companion object {
        private fun prefs(context: Context) = context.getSharedPreferences("lunar_reminders", Context.MODE_PRIVATE)
        fun enabled(context: Context) = prefs(context).getBoolean("enabled", false)

        fun channel(context: Context): NotificationManager {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(channelId, context.getString(R.string.lunar_reminder), NotificationManager.IMPORTANCE_DEFAULT))
            return manager
        }

        fun permitted(context: Context): Boolean {
            val manager = channel(context)
            return manager.areNotificationsEnabled() && manager.getNotificationChannel(channelId).importance != NotificationManager.IMPORTANCE_NONE
        }

        fun setEnabled(context: Context, enabled: Boolean) {
            prefs(context).edit().putBoolean("enabled", enabled).apply()
            reconcile(context)
        }

        fun reconcile(context: Context) {
            val alarm = context.getSystemService(AlarmManager::class.java)
            val pending = PendingIntent.getBroadcast(context, 0, Intent(context, LunarReminderReceiver::class.java), PendingIntent.FLAG_IMMUTABLE)
            if (!enabled(context)) {
                alarm.cancel(pending)
                context.getSystemService(NotificationManager::class.java).cancel(notificationId)
                return
            }
            val now = Instant.now()
            val preferences = prefs(context)
            val next = nextReminder(now, preferences.getString("last_sent", null)) ?: return
            val today = now.atOffset(vietnam).toLocalDate()
            val scheduled = if (next == now) {
                if (permitted(context) && (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)) {
                    val open = Intent(context, MainActivity::class.java).setAction(MainActivity.OPEN_TODAY)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    val notification = Notification.Builder(context, channelId)
                        .setSmallIcon(R.drawable.ic_moon)
                        .setContentTitle(context.getString(if (VietnamCalendar.toLunar(today).day == 1) R.string.new_moon_today else R.string.full_moon_today))
                        .setContentText(context.getString(R.string.open_calendar))
                        .setContentIntent(PendingIntent.getActivity(context, 115, open, PendingIntent.FLAG_IMMUTABLE))
                        .setAutoCancel(true).setOnlyAlertOnce(true).build()
                    channel(context).notify(notificationId, notification)
                    preferences.edit().putString("last_sent", today.toString()).apply()
                }
                nextReminder(now, today.toString()) ?: return
            } else next
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, scheduled.toEpochMilli(), pending)
        }
    }
}
