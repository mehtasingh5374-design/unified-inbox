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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat

class MainActivity : ComponentActivity() {
    private val granted = mutableStateOf(false)
    private val status = mutableStateOf("")
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000)
        }
    }

    private fun refresh() {
        granted.value = NotificationManagerCompat
            .getEnabledListenerPackages(this).contains(packageName)
        val st = if (InboxListener.connected) "चालू ✅" else "बंद ❌"
        val ac = if (granted.value) "मिला" else "नहीं"
        status.value = "Access: $ac | Listener: $st | देखे: ${InboxListener.seen}"
    }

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
            Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0B))) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                    Text(status.value, color = Color(0xFFFBBF24), fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF23242A))
                            .clickable { reconnect() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Reconnect", color = Color.White, fontSize = 13.sp)
                    }
                }
                Box(Modifier.weight(1f)) {
                    InboxScreen(granted.value) {
                        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
        if (granted.value) reconnect()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }
}
