package com.whitehhash.sysmonitor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.DateFormat
import java.util.Date

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("SysMonitor", style = MaterialTheme.typography.headlineLarge)
        Text("Monitor del sistema en tiempo real", style = MaterialTheme.typography.bodyMedium)
        MetricCard(
            "CPU",
            if (metrics.cpuAvailable) "${"%.1f".format(metrics.cpuPercent)}%" else "No disponible",
            metrics.cpuPercent / 100f
        )
        MetricCard(
            "RAM del dispositivo",
            "${metrics.totalRamMb - metrics.availableRamMb} MB usados de ${metrics.totalRamMb} MB",
            metrics.usedRamPercent / 100f
        )
        MetricCard(
            "Batería",
            if (metrics.batteryPercent >= 0) "${metrics.batteryPercent}%" else "No disponible",
            metrics.batteryPercent.coerceAtLeast(0) / 100f
        )
        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Tiempo desde el arranque", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(metrics.uptime, style = MaterialTheme.typography.headlineMedium)
            }
        }
        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Historial local", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Muestras guardadas cada 15 segundos · retención de 7 días",
                    style = MaterialTheme.typography.bodySmall
                )
                if (history.isEmpty()) {
                    Text("Recopilando la primera muestra…", style = MaterialTheme.typography.bodyMedium)
                } else {
                    history.take(5).forEach { sample ->
                        val time = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(sample.capturedAt))
                        val cpu = sample.cpuPercent?.let { "${"%.0f".format(it)}% CPU" } ?: "CPU N/D"
                        Text(
                            "$time · $cpu · ${sample.usedRamMb} MB RAM · " +
                                if (sample.batteryPercent >= 0) "${sample.batteryPercent}% batería" else "batería N/D",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        Text(
            "Actualización en vivo cada segundo. La RAM corresponde al dispositivo completo.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun MetricCard(title: String, value: String, progress: Float) {
    Card {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
