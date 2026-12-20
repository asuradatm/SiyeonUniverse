package com.siyeon.universe

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Settings shared by the whole app. Kept on the phone only.
 * Reading them from Compose redraws screens when they change.
 */
object AppSettings {
    private const val PREFS = "settings"

    var childName by mutableStateOf("시연")
    var timerSound by mutableStateOf<String?>(null)
    var wallpaperPath by mutableStateOf<String?>(null)
    var wallpaperFill by mutableStateOf(true)
    var pin by mutableStateOf<String?>(null)

    fun load(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        childName = p.getString("childName", "시연") ?: "시연"
        timerSound = p.getString("timerSound", null)
        wallpaperPath = p.getString("wallpaperPath", null)
        wallpaperFill = p.getBoolean("wallpaperFill", true)
        pin = p.getString("pin", null)
    }

    fun save(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("childName", childName)
            .putString("timerSound", timerSound)
            .putString("wallpaperPath", wallpaperPath)
            .putBoolean("wallpaperFill", wallpaperFill)
            .putString("pin", pin)
            .apply()
    }

    /** "시연" -> "시연아", "하나" -> "하나야" (Korean calling particle). */
    fun calling(): String {
        val name = childName.ifBlank { "친구" }
        val last = name.last()
        val hasFinal = last in '가'..'힣' && (last - '가') % 28 != 0
        return name + if (hasFinal) "아" else "야"
    }
}
