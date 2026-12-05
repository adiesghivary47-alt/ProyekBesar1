package com.proyek.besar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "performance_snapshots")
data class PerformanceSnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMs: Long,
    val ramUsagePercent: Int,
    val usedRamMb: Long,
    val batteryTempC: Float,
    val batteryPercent: Int
)
