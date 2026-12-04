package com.whitehhash.sysmonitor.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whitehhash.sysmonitor.monitor.MetricsRepository
import com.whitehhash.sysmonitor.monitor.SystemMetrics
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
@HiltViewModel
class DashboardViewModel @Inject constructor(private val repository: MetricsRepository) : ViewModel() {
 private val _metrics = MutableStateFlow(SystemMetrics())
 val metrics: StateFlow<SystemMetrics> = _metrics.asStateFlow()
 init {
  viewModelScope.launch {
   while (isActive) {
    _metrics.value = repository.readMetrics()
    delay(1_000)
   }
  }
 }
}
