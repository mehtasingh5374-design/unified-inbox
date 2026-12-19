package com.gaurav.inbox

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationManagerCompat

class MainActivity : ComponentActivity() {
    private val granted = mutableStateOf(false)
    private val handler = Handler(Looper.getMainLooper())

    private fun reconnect() {
        val cn = ComponentName(this, InboxListener::class.java)
        packageManager.setComponentEnabledSetting(
            cn, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP
        )
        packageManager.setComponentEnabledSetting(
            cn, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP
        )
        NotificationListenerService.requestRebind(cn)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MessageStore.init(this)
        setContent {
            InboxScreen(granted.value) {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        granted.value = NotificationManagerCompat
            .getEnabledListenerPackages(this).contains(packageName)
        if (granted.value && !InboxListener.connected) {
            reconnect()
            handler.postDelayed({
                if (!InboxListener.connected) reconnect()
            }, 2000)
        }
    }
}
