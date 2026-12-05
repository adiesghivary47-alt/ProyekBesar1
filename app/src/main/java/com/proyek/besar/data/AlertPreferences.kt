package com.proyek.besar.data

import android.content.Context

class AlertPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("device_monitor_prefs", Context.MODE_PRIVATE)

    fun getRamThreshold(): Int = prefs.getInt("ram_threshold", 85)
    fun setRamThreshold(value: Int) { prefs.edit().putInt("ram_threshold", value.coerceIn(50, 95)).apply() }

    fun getTempThreshold(): Int = prefs.getInt("temp_threshold", 42)
    fun setTempThreshold(value: Int) { prefs.edit().putInt("temp_threshold", value.coerceIn(35, 50)).apply() }
}
