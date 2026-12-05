package com.proyek.besar.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.proyek.besar.data.local.AppDatabase
import com.proyek.besar.data.local.PerformanceSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class DeviceMonitorRepository(private val context: Context) {
    private val dao = AppDatabase.getInstance(context).performanceDao()

    fun observeRecentSnapshots(): Flow<List<PerformanceSnapshot>> = dao.observeRecent()

    suspend fun saveSnapshot(stats: DeviceStats) = withContext(Dispatchers.IO) {
        dao.insert(
            PerformanceSnapshot(
                timestampMs = System.currentTimeMillis(),
                ramUsagePercent = stats.ramUsagePercent,
                usedRamMb = stats.usedRamBytes / (1024 * 1024),
                batteryTempC = stats.batteryTempC,
                batteryPercent = stats.batteryPercent
            )
        )
        dao.pruneOld()
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) { dao.clearAll() }

    suspend fun collectStats(): DeviceStats = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.blockSizeLong * stat.blockCountLong
        val availStorage = stat.blockSizeLong * stat.availableBlocksLong
        val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
        val scale = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (scale > 0) (level * 100) / scale else 0
        val tempTenths = bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltage = bi?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val status = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val model = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
        DeviceStats(
            totalRamBytes = memInfo.totalMem, availRamBytes = memInfo.availMem, lowMemory = memInfo.lowMemory,
            totalStorageBytes = totalStorage, availStorageBytes = availStorage,
            batteryPercent = percent, batteryTempC = tempTenths / 10f, batteryVoltageMv = voltage, isCharging = charging,
            deviceModel = model, androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            cpuCores = Runtime.getRuntime().availableProcessors()
        )
    }

    suspend fun clearAppCacheAndGc(): Long = withContext(Dispatchers.IO) {
        val before = collectStats().availRamBytes
        deleteChildren(context.cacheDir)
        System.gc()
        ((collectStats().availRamBytes - before) / (1024 * 1024)).coerceAtLeast(0L)
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) deleteChildren(child)
            child.delete()
        }
    }
}
