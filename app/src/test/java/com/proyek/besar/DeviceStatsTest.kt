package com.proyek.besar

import com.proyek.besar.data.DeviceStats
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceStatsTest {
    @Test
    fun `ram dan storage menghitung persentase dengan benar`() {
        val stats = DeviceStats(totalRamBytes = 8000L, availRamBytes = 2000L, totalStorageBytes = 1000L, availStorageBytes = 250L)
        assertEquals(6000L, stats.usedRamBytes)
        assertEquals(75, stats.ramUsagePercent)
        assertEquals(750L, stats.usedStorageBytes)
        assertEquals(75, stats.storageUsagePercent)
    }

    @Test
    fun `nilai total nol tidak menyebabkan pembagian nol`() {
        val stats = DeviceStats()
        assertEquals(0, stats.ramUsagePercent)
        assertEquals(0, stats.storageUsagePercent)
    }

    @Test
    fun `format tegangan baterai menangani milivolt dan volt`() {
        assertEquals("3.85 V", DeviceStats(batteryVoltageMv = 3850).formattedVoltage)
        assertEquals("4 V", DeviceStats(batteryVoltageMv = 4).formattedVoltage)
        assertEquals("-", DeviceStats(batteryVoltageMv = 0).formattedVoltage)
    }
}
