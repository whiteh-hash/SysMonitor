package com.whitehhash.sysmonitor.monitor
data class SystemMetrics(
 val cpuPercent: Float = 0f,
 val totalRamMb: Long = 0,
 val availableRamMb: Long = 0,
 val batteryPercent: Int = -1,
 val uptime: String = "--:--:--",
 val cpuAvailable: Boolean = false
) {
 val usedRamPercent: Int
  get() = if (totalRamMb > 0) (((totalRamMb - availableRamMb).coerceAtLeast(0) * 100) / totalRamMb).toInt() else 0
}
