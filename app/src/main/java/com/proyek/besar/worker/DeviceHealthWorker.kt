package com.proyek.besar.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.proyek.besar.data.DeviceMonitorRepository
import java.util.Locale

class DeviceHealthWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = DeviceMonitorRepository(appContext)
        val stats = repo.collectStats()
        repo.saveSnapshot(stats)

        val prefs = com.proyek.besar.data.AlertPreferences(appContext)
        val highRam = stats.ramUsagePercent >= prefs.getRamThreshold()
        val highTemp = stats.batteryTempC >= prefs.getTempThreshold().toFloat()
        if (highRam || highTemp) {
            val msg = buildString {
                if (highRam) append("RAM tinggi (${stats.ramUsagePercent}%). ")
                if (highTemp) append(String.format(Locale.US, "Suhu baterai %.1f°C.", stats.batteryTempC))
            }
            sendAlert(appContext, "Peringatan Performa Perangkat", msg.trim())
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "device_alerts"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Peringatan Perangkat",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                manager.createNotificationChannel(channel)
            }
        }

        fun sendAlert(context: Context, title: String, message: String) {
            ensureChannel(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .build()
            manager.notify(1001, notification)
        }
    }
}
