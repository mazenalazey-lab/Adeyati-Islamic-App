package com.example.data

import android.content.Context
import android.content.SharedPreferences

data class LastRead(val suraId: Int, val ayahId: Int, val page: Int)

class UserPreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("quran_prefs", Context.MODE_PRIVATE)

    fun saveLastRead(suraId: Int, ayahId: Int, page: Int) {
        prefs.edit()
            .putInt("last_sura", suraId)
            .putInt("last_ayah", ayahId)
            .putInt("last_page", page)
            .apply()
    }

    fun saveReadingFontSize(size: Float) {
        prefs.edit().putFloat("reading_font_size", size.coerceIn(16f, 42f)).apply()
    }

    fun getReadingFontSize(): Float = prefs.getFloat("reading_font_size", 24f).coerceIn(16f, 42f)

    fun setTajweedEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("tajweed_enabled", enabled).apply()
    }

    fun isTajweedEnabled(): Boolean = prefs.getBoolean("tajweed_enabled", true)

    fun getLastRead(): LastRead? {
        val page = prefs.getInt("last_page", -1)
        if (page == -1) return null
        return LastRead(
            suraId = prefs.getInt("last_sura", 1),
            ayahId = prefs.getInt("last_ayah", 1),
            page = page
        )
    }
}
