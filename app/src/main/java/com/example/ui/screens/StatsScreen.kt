package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.TrafficStats
import com.example.ui.components.NexusTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.StatusGreen
import com.example.ui.viewmodel.MainViewModel

@Composable
fun StatsScreen(
    mainViewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val appState by mainViewModel.appState.collectAsStateWithLifecycle()

    val downloadHistory = remember { mutableStateListOf<Float>() }
    val uploadHistory = remember { mutableStateListOf<Float>() }

    LaunchedEffect(appState.trafficStats) {
        val downKb = appState.trafficStats.downloadSpeed / 1024f
        val upKb = appState.trafficStats.uploadSpeed / 1024f

        downloadHistory.add(downKb)
        if (downloadHistory.size > 30) downloadHistory.removeAt(0)

        uploadHistory.add(upKb)
        if (uploadHistory.size > 30) uploadHistory.removeAt(0)
    }

    Scaffold(
        topBar = {
            NexusTopBar(
                title = "Live Traffic Statistics",
                onBack = onNavigateBack
            )
        },
        containerColor = Navy900
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            StatusBadge(state = appState.connectionState)

            Spacer(modifier = Modifier.height(16.dp))

            // Real-time Waveform Canvas Chart
            Text("REAL-TIME SPEED GRAPH (KB/S)", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Navy800,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxSpeed = (downloadHistory.maxOrNull() ?: 100f).coerceAtLeast(100f)
                        val w = size.width
                        val h = size.height

                        // Grid lines
                        for (i in 1..3) {
                            val y = h * (i / 4f)
                            drawLine(
                                color = Slate600.copy(alpha = 0.2f),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                        }

                        // Draw Download Line (Cyan)
                        if (downloadHistory.size > 1) {
                            val path = Path()
                            val stepX = w / (downloadHistory.size - 1)
                            downloadHistory.forEachIndexed { i, value ->
                                val x = i * stepX
                                val y = h - ((value / maxSpeed) * (h - 20f))
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path = path, color = CyanPrimary, style = Stroke(width = 4f))
                        }

                        // Draw Upload Line (Indigo)
                        if (uploadHistory.size > 1) {
                            val path = Path()
                            val stepX = w / (uploadHistory.size - 1)
                            uploadHistory.forEachIndexed { i, value ->
                                val x = i * stepX
                                val y = h - ((value / maxSpeed) * (h - 20f))
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path = path, color = IndigoLight, style = Stroke(width = 3f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live Metrics Cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Download Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Navy800,
                    modifier = Modifier.weight(1f).border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DOWNLOAD", style = MaterialTheme.typography.labelSmall, color = Slate400, fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = TrafficStats.formatSpeed(appState.trafficStats.downloadSpeed),
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate50,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total: ${TrafficStats.formatBytes(appState.trafficStats.totalDownload)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanPrimary
                        )
                    }
                }

                // Upload Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Navy800,
                    modifier = Modifier.weight(1f).border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = IndigoLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("UPLOAD", style = MaterialTheme.typography.labelSmall, color = Slate400, fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = TrafficStats.formatSpeed(appState.trafficStats.uploadSpeed),
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate50,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total: ${TrafficStats.formatBytes(appState.trafficStats.totalUpload)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IndigoLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Duration & Session Stats Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tunnel Uptime", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                        }
                        Text(
                            text = appState.getFormattedDuration(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate50,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Sensors, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Active Node Latency", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                        }
                        Text(
                            text = "${appState.selectedServer?.lastPing ?: 0} ms",
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
