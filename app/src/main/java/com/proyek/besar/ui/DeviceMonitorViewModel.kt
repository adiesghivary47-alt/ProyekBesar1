package com.proyek.besar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.proyek.besar.data.DeviceMonitorRepository
import com.proyek.besar.data.DeviceStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DeviceMonitorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DeviceMonitorRepository(application)
    private val _stats = MutableStateFlow(repository.collectStats())
    val stats: StateFlow<DeviceStats> = _stats.asStateFlow()
    private val _optimizeMessage = MutableStateFlow("")
    val optimizeMessage: StateFlow<String> = _optimizeMessage.asStateFlow()

    fun refresh() { _stats.value = repository.collectStats() }

    fun optimizeMemory() {
        val freedMb = repository.clearAppCacheAndGc()
        refresh()
        _optimizeMessage.value = "Cache dibersihkan & RAM disegarkan (+$freedMb MB tersedia)"
    }
}
