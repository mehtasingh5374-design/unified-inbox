package com.gaurav.inbox

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    private val screen = mutableStateOf(1)
    private val dark = mutableStateOf(true)
    private val lang = mutableStateOf("en")
    private val handler = Handler(Looper.getMainLooper())

    private fun prefs() = getSharedPreferences("inbox", MODE_PRIVATE)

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

    private fun openAppInfo(markLaunched: Boolean) {
        if (markLaunched) prefs().edit().putBoolean("r_launched", true).apply()
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            )
        )
    }

    private fun applyBars(isDark: Boolean, color: Int) {
        window.statusBarColor = color
        window.navigationBarColor = color
        val ctrl = WindowCompat.getInsetsController(window, window.decorView)
        ctrl.isAppearanceLightStatusBars = !isDark
        ctrl.isAppearanceLightNavigationBars = !isDark
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MessageStore.init(this)
        dark.value = prefs().getBoolean("dark", true)
        lang.value = prefs().getString("lang", "en") ?: "en"
        setContent {
            val d = dark.value
            val colors = if (d) DarkColors else LightColors
            val strings = if (lang.value == "hi") HiStrings else EnStrings
            SideEffect { applyBars(d, colors.bg.toArgb()) }
            CompositionLocalProvider(
                LocalColors provides colors,
                LocalStrings provides strings
            ) {
                when (screen.value) {
                    0 -> Onboarding(0, { openAppInfo(true) }, { openAppInfo(false) })
                    1 -> Onboarding(
                        1,
                        { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                        { openAppInfo(false) }
                    )
                    else -> InboxScreen(
                        dark = d,
                        lang = lang.value,
                        onToggleTheme = {
                            val n = !dark.value
                            dark.value = n
                            prefs().edit().putBoolean("dark", n).apply()
                        },
                        onReadAll = {
                            MessageStore.items.clear()
                            prefs().edit().putString("data", "[]").apply()
                        },
                        onLang = { l ->
                            lang.value = l
                            prefs().edit().putString("lang", l).apply()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val granted = NotificationManagerCompat
            .getEnabledListenerPackages(this).contains(packageName)
        if (granted) {
            screen.value = 2
            if (!InboxListener.connected) {
                reconnect()
                handler.postDelayed({
                    if (!InboxListener.connected) reconnect()
                }, 2000)
            }
        } else {
            val p = prefs()
            if (p.getBoolean("r_launched", false)) {
                p.edit().putBoolean("r_done", true).apply()
            }
            val needR = Build.VERSION.SDK_INT >= 33 && !p.getBoolean("r_done", false)
            screen.value = if (needR) 0 else 1
        }
    }
}
