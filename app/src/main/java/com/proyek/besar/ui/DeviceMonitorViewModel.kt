package com.proyek.besar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.proyek.besar.data.DeviceMonitorRepository
import com.proyek.besar.data.DeviceStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DeviceMonitorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DeviceMonitorRepository(application)
    private val _stats = MutableStateFlow(DeviceStats())
    val stats: StateFlow<DeviceStats> = _stats.asStateFlow()
    private val _optimizeMessage = MutableStateFlow("")
    val optimizeMessage: StateFlow<String> = _optimizeMessage.asStateFlow()

    fun refresh() {
        viewModelScope.launch { _stats.value = repository.collectStats() }
    }

    fun optimizeMemory() {
        viewModelScope.launch {
            val freedMb = repository.clearAppCacheAndGc()
            _stats.value = repository.collectStats()
            _optimizeMessage.value = "Cache dibersihkan & RAM disegarkan (+$freedMb MB tersedia)"
        }
    }
}
