package com.proyek.besar

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.proyek.besar.ui.DeviceMonitorViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: DeviceMonitorViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        viewModel = ViewModelProvider(this)[DeviceMonitorViewModel::class.java]

        val txtRam = findViewById<TextView>(R.id.txtRamDetail)
        val progRam = findViewById<LinearProgressIndicator>(R.id.progressRam)
        val btnOpt = findViewById<MaterialButton>(R.id.btnOptimasi)
        val txtStatus = findViewById<TextView>(R.id.txtStatusOptimasi)
        val txtBat = findViewById<TextView>(R.id.txtBatteryDetail)
        val txtSto = findViewById<TextView>(R.id.txtStorageDetail)
        val progSto = findViewById<LinearProgressIndicator>(R.id.progressStorage)
        val txtDev = findViewById<TextView>(R.id.txtDeviceInfo)

        btnOpt.setOnClickListener { viewModel.optimizeMemory() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.stats.collect { s ->
                        progRam.progress = s.ramUsagePercent
                        txtRam.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s | Memori Rendah: %s",
                            formatGb(s.usedRamBytes), formatGb(s.totalRamBytes), s.ramUsagePercent, formatGb(s.availRamBytes), if (s.lowMemory) "Ya" else "Tidak")
                        val charge = if (s.isCharging) "Mengisi daya" else "Tidak mengisi"
                        txtBat.text = String.format(Locale.US, "Level: %d%% (%s)\nSuhu: %.1f °C | Tegangan: %d mV",
                            s.batteryPercent, charge, s.batteryTempC, s.batteryVoltageMv)
                        progSto.progress = s.storageUsagePercent
                        txtSto.text = String.format(Locale.US, "Terpakai: %s / %s (%d%%)\nTersedia: %s",
                            formatGb(s.usedStorageBytes), formatGb(s.totalStorageBytes), s.storageUsagePercent, formatGb(s.availStorageBytes))
                        txtDev.text = String.format(Locale.US, "Perangkat: %s\nSistem: %s\nCPU: %d Core",
                            s.deviceModel, s.androidVersion, s.cpuCores)
                    }
                }
                launch { viewModel.optimizeMessage.collect { txtStatus.text = it } }
                launch { while (true) { viewModel.refresh(); delay(2000L) } }
            }
        }
    }

    private fun formatGb(bytes: Long) = String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}
