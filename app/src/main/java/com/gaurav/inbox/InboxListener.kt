package com.gaurav.inbox

import android.app.Notification
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.graphics.drawable.toBitmap
import java.io.File
import java.io.FileOutputStream

class InboxListener : NotificationListenerService() {
    companion object {
        var connected = false
        var seen = 0
    }

    override fun onListenerConnected() {
        connected = true
    }

    override fun onListenerDisconnected() {
        connected = false
        try {
            requestRebind(ComponentName(this, InboxListener::class.java))
        } catch (e: Exception) {
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        seen++
        val app = when (sbn.packageName) {
            "com.whatsapp", "com.whatsapp.w4b" -> "WhatsApp"
            "com.instagram.android", "com.instagram.lite" -> "Instagram"
            "com.google.android.gm" -> "Email"
            else -> return
        }
        val n = sbn.notification
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (n.flags and Notification.FLAG_ONGOING_EVENT != 0) return
        val ex = n.extras
        val title = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        ReplyStore.remember(app, title, n)
        val text = pickText(app, ex) ?: return
        val avatar = saveAvatar(n, title)
        val image = saveImage(ex, title, sbn.postTime)
        MessageStore.add(applicationContext, Msg(app, title, text, sbn.postTime, avatar, image))
    }

    private fun pickText(app: String, ex: Bundle): String? {
        if (app != "Email") {
            val arr = ex.getParcelableArray(Notification.EXTRA_MESSAGES)
            val last = arr?.lastOrNull() as? Bundle
            val t = last?.getCharSequence("text")?.toString()
            if (!t.isNullOrBlank()) return t
            val s = ex.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            if (!s.isNullOrBlank()) return s
        }
        return (ex.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: ex.getCharSequence(Notification.EXTRA_TEXT))?.toString()
    }

    private fun saveAvatar(n: Notification, sender: String): String {
        try {
            val icon = n.getLargeIcon() ?: return ""
            val drawable = icon.loadDrawable(this) ?: return ""
            val bmp = drawable.toBitmap(96, 96, Bitmap.Config.ARGB_8888)
            val dir = File(filesDir, "avatars")
            dir.mkdirs()
            val name = "a" + sender.hashCode().toString().replace("-", "m") + ".png"
            val f = File(dir, name)
            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            return f.absolutePath
        } catch (e: Exception) {
            return ""
        }
    }

    private fun saveImage(ex: Bundle, sender: String, time: Long): String {
        try {
            var bmp: Bitmap? = null
            val pic = ex.get(Notification.EXTRA_PICTURE)
            if (pic is Bitmap) bmp = pic
            if (bmp == null) {
                val pi = ex.get("android.pictureIcon")
                if (pi is Icon) bmp = pi.loadDrawable(this)?.toBitmap()
            }
            if (bmp == null) {
                val arr = ex.getParcelableArray(Notification.EXTRA_MESSAGES)
                val last = arr?.lastOrNull() as? Bundle
                val type = last?.getString("type") ?: ""
                val uri = last?.get("uri") as? Uri
                if (uri != null && type.startsWith("image")) {
                    contentResolver.openInputStream(uri)?.use {
                        bmp = BitmapFactory.decodeStream(it)
                    }
                }
            }
            val b = bmp ?: return ""
            val maxW = 900
            val out = if (b.width > maxW) {
                Bitmap.createScaledBitmap(
                    b, maxW, (b.height * (maxW.toFloat() / b.width)).toInt(), true
                )
            } else b
            val dir = File(filesDir, "images")
            dir.mkdirs()
            val name = "i" + time + "_" + sender.hashCode().toString().replace("-", "m") + ".jpg"
            val f = File(dir, name)
            FileOutputStream(f).use { out.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            return f.absolutePath
        } catch (e: Exception) {
            return ""
        }
    }
}
