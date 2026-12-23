package com.example.autoclicker

import android.content.Context

object AppPrefs {
    private const val PREFS_NAME = "autoclicker_prefs"
    private const val KEY_INTERVAL = "interval_ms"
    private const val DEFAULT_INTERVAL = 1000L

    fun getIntervalMs(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_INTERVAL, DEFAULT_INTERVAL)
    }

    fun setIntervalMs(context: Context, value: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_INTERVAL, value).apply()
    }
}
