package com.proyek.besar.data

import java.util.Locale

data class DeviceStats(
    val totalRamBytes: Long = 0L,
    val availRamBytes: Long = 0L,
    val lowMemory: Boolean = false,
    val totalStorageBytes: Long = 0L,
    val availStorageBytes: Long = 0L,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val isCharging: Boolean = false,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val cpuCores: Int = 0
) {
    val usedRamBytes: Long get() = (totalRamBytes - availRamBytes).coerceAtLeast(0L)
    val ramUsagePercent: Int
        get() = if (totalRamBytes > 0) ((usedRamBytes * 100) / totalRamBytes).toInt() else 0
    val usedStorageBytes: Long get() = (totalStorageBytes - availStorageBytes).coerceAtLeast(0L)
    val storageUsagePercent: Int
        get() = if (totalStorageBytes > 0) ((usedStorageBytes * 100) / totalStorageBytes).toInt() else 0
    val formattedVoltage: String
        get() = when {
            batteryVoltageMv >= 1000 -> String.format(Locale.US, "%.2f V", batteryVoltageMv / 1000f)
            batteryVoltageMv in 1..99 -> "$batteryVoltageMv V"
            else -> "-"
        }
}
