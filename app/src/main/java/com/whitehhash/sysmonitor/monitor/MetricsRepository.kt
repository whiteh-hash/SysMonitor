package com.whitehhash.sysmonitor.monitor

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Debug
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class MetricsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private var previousCpu: Pair<Long, Long>? = null

    fun readMetrics(): SystemMetrics {
        val memory = ActivityManager.MemoryInfo()
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
        val totalMb = memory.totalMem / 1_048_576L
        val availableMb = memory.availMem / 1_048_576L
        val batteryIntent: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val battery = if (level >= 0 && scale > 0) (level * 100f / scale).roundToInt() else -1
        val cpu = readCpuPercent()
        val elapsed = SystemClock.elapsedRealtime() / 1000
        val uptime = "%02d:%02d:%02d".format(elapsed / 3600, (elapsed % 3600) / 60, elapsed % 60)
        return SystemMetrics(cpu ?: 0f, totalMb, availableMb, battery, uptime, cpu != null)
    }

    @Suppress("DEPRECATION")
    fun readTopAppMemory(): List<AppMemoryInfo> {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val processes = activityManager.runningAppProcesses ?: return emptyList()
        val candidates = processes.filter { it.pid > 0 }
        if (candidates.isEmpty()) return emptyList()

        val memoryInfo = activityManager.getProcessMemoryInfo(candidates.map { it.pid }.toIntArray())
        val totals = linkedMapOf<String, Int>()
        candidates.forEachIndexed { index, process ->
            val packageName = process.processName.substringBefore(':')
            val pssMb = memoryInfo.getOrNull(index)?.totalPss?.div(1024) ?: 0
            if (pssMb > 0) totals[packageName] = (totals[packageName] ?: 0) + pssMb
        }

        return totals.mapNotNull { (packageName, memoryMb) ->
            try {
                val app = context.packageManager.getApplicationInfo(packageName, 0)
                AppMemoryInfo(
                    packageName = packageName,
                    appName = context.packageManager.getApplicationLabel(app).toString(),
                    memoryMb = memoryMb
                )
            } catch (_: Exception) {
                null
            }
        }.sortedByDescending { it.memoryMb }.take(10)
    }

    @Synchronized
    private fun readCpuPercent(): Float? {
        return try {
            val values = java.io.File("/proc/stat").bufferedReader().use { it.readLine() }
                ?.trim()?.split(Regex("\\s+"))?.drop(1)?.mapNotNull { it.toLongOrNull() } ?: return null
            if (values.size < 4) return null
            val idle = values[3] + (values.getOrNull(4) ?: 0L)
            val total = values.sum()
            val previous = previousCpu
            previousCpu = total to idle
            if (previous == null) 0f else {
                val totalDelta = total - previous.first
                val idleDelta = idle - previous.second
                if (totalDelta <= 0) null else (((totalDelta - idleDelta).coerceAtLeast(0) * 100f) / totalDelta).coerceIn(0f, 100f)
            }
        } catch (_: Exception) {
            null
        }
    }
}
