package com.whitehhash.sysmonitor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    val appMemory by viewModel.appMemory.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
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
        Card {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Aplicaciones que más RAM consumen", style = MaterialTheme.typography.titleMedium)
                Text("Procesos detectados · actualización cada 5 segundos", style = MaterialTheme.typography.bodySmall)
                if (appMemory.isEmpty()) {
                    Text(
                        "Android no está proporcionando memoria de otros procesos. En Android 10 o posterior, el sistema limita esta información por privacidad.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    appMemory.forEach { app ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(app.appName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text("${app.memoryMb} MB", style = MaterialTheme.typography.labelLarge)
                            }
                            Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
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
            "Actualización general en vivo cada segundo. La lectura por aplicación depende de los permisos que Android permita.",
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
