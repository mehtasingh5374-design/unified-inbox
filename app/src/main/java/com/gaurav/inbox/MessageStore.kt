package com.gaurav.inbox

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

data class Msg(
    val app: String,
    val sender: String,
    val text: String,
    val time: Long,
    val avatar: String = "",
    val image: String = ""
)

object MessageStore {
    val items = mutableStateListOf<Msg>()
    private var loaded = false
    private val main = Handler(Looper.getMainLooper())

    fun init(ctx: Context) {
        if (loaded) return
        loaded = true
        val s = ctx.applicationContext
            .getSharedPreferences("inbox", Context.MODE_PRIVATE)
            .getString("data", "[]") ?: "[]"
        try {
            val arr = JSONArray(s)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                items.add(
                    Msg(
                        o.getString("app"),
                        o.getString("sender"),
                        o.getString("text"),
                        o.getLong("time"),
                        o.optString("avatar", ""),
                        o.optString("image", "")
                    )
                )
            }
        } catch (e: Exception) {
        }
    }

    fun add(ctx: Context, m: Msg) {
        val app = ctx.applicationContext
        main.post {
            init(app)
            val last = items.firstOrNull { it.app == m.app && it.sender == m.sender }
            if (last != null && last.text == m.text && last.image == m.image) return@post
            items.add(0, m)
            while (items.size > 100) items.removeAt(items.size - 1)
            save(app)
        }
    }

    private fun save(ctx: Context) {
        val arr = JSONArray()
        for (m in items) {
            val o = JSONObject()
            o.put("app", m.app)
            o.put("sender", m.sender)
            o.put("text", m.text)
            o.put("time", m.time)
            o.put("avatar", m.avatar)
            o.put("image", m.image)
            arr.put(o)
        }
        ctx.getSharedPreferences("inbox", Context.MODE_PRIVATE)
            .edit().putString("data", arr.toString()).apply()
    }
}
