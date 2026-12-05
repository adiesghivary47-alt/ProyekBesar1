package com.proyek.besar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.proyek.besar.databinding.ActivityMainBinding
import com.proyek.besar.ui.DeviceMonitorViewModel
import com.proyek.besar.worker.DeviceHealthWorker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: DeviceMonitorViewModel
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        DeviceHealthWorker.ensureChannel(this)
        requestNotificationPermissionIfNeeded()
        scheduleBackgroundMonitor()

        viewModel = ViewModelProvider(this)[DeviceMonitorViewModel::class.java]
        binding.btnOptimasi.setOnClickListener { viewModel.optimizeMemory() }
        binding.btnSimpanSnapshot.setOnClickListener { viewModel.saveCurrentSnapshot() }
        binding.btnHapusRiwayat.setOnClickListener { viewModel.clearHistory() }
        binding.btnBukaDiagnostik.setOnClickListener { startActivity(Intent(this, DiagnosticsActivity::class.java)) }
        binding.btnTesNotif.setOnClickListener {
            requestNotificationPermissionIfNeeded()
            val s = viewModel.stats.value
            DeviceHealthWorker.sendAlert(
                this,
                "Tes Peringatan Performa",
                String.format(Locale.US, "RAM saat ini %d%% | Suhu %.1f°C", s.ramUsagePercent, s.batteryTempC)
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.stats.collect { s ->
                        binding.progressRam.progress = s.ramUsagePercent
                        binding.txtRamDetail.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s | Memori Rendah: %s",
                            formatGb(s.usedRamBytes), formatGb(s.totalRamBytes), s.ramUsagePercent, formatGb(s.availRamBytes), if (s.lowMemory) "Ya" else "Tidak")
                        val charge = if (s.isCharging) "Mengisi daya" else "Tidak mengisi"
                        binding.txtBatteryDetail.text = String.format(Locale.US, "Level: %d%% (%s)\nSuhu: %.1f °C | Tegangan: %s",
                            s.batteryPercent, charge, s.batteryTempC, s.formattedVoltage)
                        binding.progressStorage.progress = s.storageUsagePercent
                        binding.txtStorageDetail.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s",
                            formatGb(s.usedStorageBytes), formatGb(s.totalStorageBytes), s.storageUsagePercent, formatGb(s.availStorageBytes))
                        binding.txtDeviceInfo.text = String.format(Locale.US, "Perangkat: %s\nSistem: %s\nCPU: %d Core | Monitor Latar: Aktif",
                            s.deviceModel, s.androidVersion, s.cpuCores)
                    }
                }
                launch { viewModel.optimizeMessage.collect { binding.txtStatusOptimasi.text = it } }
                launch {
                    viewModel.recentSnapshots.collect { list ->
                        binding.chartHistory.submitData(list)
                        binding.txtHistoryList.text = if (list.isEmpty()) "Belum ada data tersimpan."
                        else list.joinToString("\n") { item ->
                            String.format(Locale.US, "• %s — RAM %d%% (%d MB) | Suhu %.1f°C (%d%%)",
                                timeFmt.format(Date(item.timestampMs)), item.ramUsagePercent, item.usedRamMb, item.batteryTempC, item.batteryPercent)
                        }
                    }
                }
                launch { while (true) { viewModel.refresh(); delay(2000L) } }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun scheduleBackgroundMonitor() {
        val request = PeriodicWorkRequestBuilder<DeviceHealthWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "device_health_monitor",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun formatGb(bytes: Long) = String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}
