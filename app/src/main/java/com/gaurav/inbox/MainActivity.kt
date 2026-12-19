package com.gaurav.inbox

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationManagerCompat

class MainActivity : ComponentActivity() {
    private val granted = mutableStateOf(false)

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
        val ok = NotificationManagerCompat
            .getEnabledListenerPackages(this).contains(packageName)
        granted.value = ok
        if (ok) {
            NotificationListenerService.requestRebind(
                ComponentName(this, InboxListener::class.java)
            )
        }
        Handler(Looper.getMainLooper()).postDelayed({
            val st = if (InboxListener.connected) "चालू" else "बंद"
            Toast.makeText(
                this,
                "Listener: $st | notifications देखे: ${InboxListener.seen}",
                Toast.LENGTH_LONG
            ).show()
        }, 1500)
    }
}
