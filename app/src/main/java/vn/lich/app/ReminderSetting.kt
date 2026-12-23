package vn.lich.app

import android.Manifest
import android.os.Build
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
internal fun ReminderSetting() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(LunarReminderReceiver.enabled(context)) }
    var blocked by remember { mutableStateOf(enabled && !LunarReminderReceiver.permitted(context)) }
    fun change(value: Boolean) {
        LunarReminderReceiver.setEnabled(context, value)
        enabled = value
        blocked = false
    }
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        blocked = !LunarReminderReceiver.permitted(context)
        if (!blocked) change(true)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it && LunarReminderReceiver.permitted(context)) change(true) else blocked = true
    }
    SettingsToggle(R.string.lunar_reminder, enabled) {
        if (!it || LunarReminderReceiver.permitted(context)) change(it)
        else if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else blocked = true
    }
    Text(stringResource(R.string.reminder_time))
    if (blocked) TextButton(onClick = {
        settings.launch(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }) { Text(stringResource(R.string.allow_reminder)) }
}
