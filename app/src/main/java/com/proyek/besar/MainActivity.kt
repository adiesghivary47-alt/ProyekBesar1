package com.proyek.besar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.proyek.besar.databinding.ActivityMainBinding
import com.proyek.besar.ui.DeviceMonitorViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: DeviceMonitorViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[DeviceMonitorViewModel::class.java]

        binding.btnOptimasi.setOnClickListener { viewModel.optimizeMemory() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.stats.collect { s ->
                        binding.progressRam.progress = s.ramUsagePercent
                        binding.txtRamDetail.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s | Memori Rendah: %s",
                            formatGb(s.usedRamBytes), formatGb(s.totalRamBytes), s.ramUsagePercent, formatGb(s.availRamBytes), if (s.lowMemory) "Ya" else "Tidak")
                        val charge = if (s.isCharging) "Mengisi daya" else "Tidak mengisi"
                        binding.txtBatteryDetail.text = String.format(Locale.US, "Level: %d%% (%s)\nSuhu: %.1f °C | Tegangan: %d mV",
                            s.batteryPercent, charge, s.batteryTempC, s.batteryVoltageMv)
                        binding.progressStorage.progress = s.storageUsagePercent
                        binding.txtStorageDetail.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s",
                            formatGb(s.usedStorageBytes), formatGb(s.totalStorageBytes), s.storageUsagePercent, formatGb(s.availStorageBytes))
                        binding.txtDeviceInfo.text = String.format(Locale.US, "Perangkat: %s\nSistem: %s\nCPU: %d Core",
                            s.deviceModel, s.androidVersion, s.cpuCores)
                    }
                }
                launch { viewModel.optimizeMessage.collect { binding.txtStatusOptimasi.text = it } }
                launch { while (true) { viewModel.refresh(); delay(2000L) } }
            }
        }
    }

    private fun formatGb(bytes: Long) = String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}
