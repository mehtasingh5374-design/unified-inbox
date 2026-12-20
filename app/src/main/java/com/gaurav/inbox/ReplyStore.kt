package com.gaurav.inbox

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateMapOf
import java.util.concurrent.ConcurrentHashMap

object ReplyStore {
    private val actions = ConcurrentHashMap<String, Notification.Action>()
    val available = mutableStateMapOf<String, Boolean>()
    private val main = Handler(Looper.getMainLooper())

    fun key(app: String, sender: String): String = app + "|" + sender

    fun remember(app: String, sender: String, n: Notification) {
        val list = n.actions ?: return
        for (a in list) {
            val inputs = a.remoteInputs ?: continue
            if (inputs.isEmpty()) continue
            if (inputs.none { it.allowFreeFormInput }) continue
            val k = key(app, sender)
            actions[k] = a
            main.post { available[k] = true }
            return
        }
    }

    fun send(ctx: Context, app: String, sender: String, text: String): Boolean {
        val a = actions[key(app, sender)] ?: return false
        val inputs = a.remoteInputs ?: return false
        return try {
            val intent = Intent()
            val results = Bundle()
            for (r in inputs) results.putCharSequence(r.resultKey, text)
            RemoteInput.addResultsToIntent(inputs, intent, results)
            a.actionIntent.send(ctx, 0, intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
