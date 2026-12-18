package com.alita.ai

import android.content.Context
import org.json.JSONArray

class Store(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("alita", Context.MODE_PRIVATE)

    private fun s(k: String, d: String = ""): String = p.getString(k, d) ?: d
    private fun put(k: String, v: String) { p.edit().putString(k, v).apply() }

    var callName: String
        get() = s("callName", "Sir")
        set(v) { put("callName", v) }

    var advanced: Boolean
        get() = p.getBoolean("advanced", true)
        set(v) { p.edit().putBoolean("advanced", v).apply() }

    var geminiKey: String
        get() = s("geminiKey")
        set(v) { put("geminiKey", v) }

    var elevenKey: String
        get() = s("elevenKey")
        set(v) { put("elevenKey", v) }

    var fullName: String
        get() = s("fullName")
        set(v) { put("fullName", v) }

    var details: String
        get() = s("details")
        set(v) { put("details", v) }

    var shareDetails: Boolean
        get() = p.getBoolean("shareDetails", false)
        set(v) { p.edit().putBoolean("shareDetails", v).apply() }

    fun number(i: Int): String = s("num$i")
    fun setNumber(i: Int, v: String) { put("num$i", v) }

    fun prayerOn(i: Int): Boolean = p.getBoolean("pon$i", false)
    fun setPrayerOn(i: Int, v: Boolean) { p.edit().putBoolean("pon$i", v).apply() }
    fun prayerHour(i: Int): Int = p.getInt("ph$i", -1)
    fun prayerMinute(i: Int): Int = p.getInt("pm$i", 0)
    fun setPrayerTime(i: Int, h: Int, m: Int) { p.edit().putInt("ph$i", h).putInt("pm$i", m).apply() }

    fun memories(): List<String> {
        val a = JSONArray(s("mem", "[]"))
        return List(a.length()) { a.getString(it) }
    }
    fun setMemories(l: List<String>) { put("mem", JSONArray(l).toString()) }
    fun addMemory(t: String) { setMemories(memories() + t) }
}
