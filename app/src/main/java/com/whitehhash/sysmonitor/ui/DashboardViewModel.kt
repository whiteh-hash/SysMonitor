package com.whitehhash.sysmonitor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whitehhash.sysmonitor.data.MetricSnapshot
import com.whitehhash.sysmonitor.data.MetricSnapshotDao
import com.whitehhash.sysmonitor.monitor.AppMemoryInfo
import com.whitehhash.sysmonitor.monitor.MetricsRepository
import com.whitehhash.sysmonitor.monitor.SystemMetrics
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: MetricsRepository,
    historyDao: MetricSnapshotDao
) : ViewModel() {
    private val _metrics = MutableStateFlow(SystemMetrics())
    val metrics: StateFlow<SystemMetrics> = _metrics.asStateFlow()

    private val _appMemory = MutableStateFlow<List<AppMemoryInfo>>(emptyList())
    val appMemory: StateFlow<List<AppMemoryInfo>> = _appMemory.asStateFlow()

    val history: StateFlow<List<MetricSnapshot>> = historyDao.observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            var lastSavedAt = 0L
            var lastAppScanAt = 0L
            while (isActive) {
                val current = withContext(Dispatchers.IO) { repository.readMetrics() }
                _metrics.value = current

                val now = System.currentTimeMillis()
                if (now - lastAppScanAt >= 5_000L) {
                    _appMemory.value = withContext(Dispatchers.IO) { repository.readTopAppMemory() }
                    lastAppScanAt = now
                }

                if (now - lastSavedAt >= 15_000L) {
                    withContext(Dispatchers.IO) {
                        historyDao.insert(
                            MetricSnapshot(
                                capturedAt = now,
                                cpuPercent = if (current.cpuAvailable) current.cpuPercent else null,
                                usedRamMb = (current.totalRamMb - current.availableRamMb).coerceAtLeast(0),
                                totalRamMb = current.totalRamMb,
                                batteryPercent = current.batteryPercent
                            )
                        )
                        historyDao.deleteOlderThan(now - 7L * 24 * 60 * 60 * 1000)
                    }
                    lastSavedAt = now
                }
                delay(1_000)
            }
        }
    }
}
