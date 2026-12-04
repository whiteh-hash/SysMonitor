package com.whitehhash.sysmonitor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "metric_snapshots")
data class MetricSnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val capturedAt: Long,
    val cpuPercent: Float?,
    val usedRamMb: Long,
    val totalRamMb: Long,
    val batteryPercent: Int
)
