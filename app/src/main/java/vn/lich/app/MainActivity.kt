package vn.lich.app

import android.os.Bundle
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.ui.res.stringResource
import java.time.Clock
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import vn.lich.calendar.vietnamToday

class MainActivity : ComponentActivity() {
    companion object {
        const val OPEN_TODAY = "vn.lich.app.OPEN_TODAY"
    }

    private var widgetRequest by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == OPEN_TODAY) {
            today = vietnamToday(Clock.systemUTC())
            widgetRequest++
        }
    }
    private var today by mutableStateOf(vietnamToday(Clock.systemUTC()))
    private val dateChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            today = vietnamToday(Clock.systemUTC())
        }
    }

    override fun onStart() {
        super.onStart()
        if (LunarReminderReceiver.enabled(this)) LunarReminderReceiver.reconcile(this)
        today = vietnamToday(Clock.systemUTC())
        registerReceiver(dateChanges, IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
        })
    }

    override fun onStop() {
        unregisterReceiver(dateChanges)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val xiaomiBrands = setOf("xiaomi", "redmi", "poco")
        val showBackgroundSettings = listOf(Build.MANUFACTURER, Build.BRAND).any { it.lowercase() in xiaomiBrands }
        val preferences = getSharedPreferences("onboarding", MODE_PRIVATE)
        setContent {
            var prompt by rememberSaveable {
                mutableStateOf(showBackgroundSettings && !preferences.getBoolean("background_prompt_seen", false))
            }
            fun dismissPrompt() {
                preferences.edit().putBoolean("background_prompt_seen", true).apply()
                prompt = false
            }
            CalendarTheme {
                if (prompt) AlertDialog(
                    onDismissRequest = { dismissPrompt() },
                    title = { Text(stringResource(R.string.background_title)) },
                    text = { Text(stringResource(R.string.background_help)) },
                    dismissButton = { TextButton(onClick = { dismissPrompt() }) { Text(stringResource(R.string.later)) } },
                    confirmButton = { TextButton(onClick = {
                        dismissPrompt()
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                    }) { Text(stringResource(R.string.open_settings)) } }
                )
                key(widgetRequest) {
                    CalendarHome(today, showBackgroundSettings) { prompt = true }
                }
            }
        }
    }
}
