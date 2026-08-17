package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.ConnectionState
import com.example.service.TrafficStats
import com.example.ui.components.ConnectionButton
import com.example.ui.components.PingBadge
import com.example.ui.components.ProtocolTag
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.ProtocolTrojan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.viewmodel.MainViewModel

data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val onClick: () -> Unit,
    val testTag: String
)

@Composable
fun DashboardScreen(
    mainViewModel: MainViewModel,
    onNavigateToServers: () -> Unit,
    onNavigateToSubscriptions: () -> Unit,
    onNavigateToRouting: () -> Unit,
    onNavigateToDns: () -> Unit,
    onNavigateToPerApp: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToQr: () -> Unit,
    onNavigateToActivation: () -> Unit,
    onRequestVpnPermission: () -> Unit
) {
    val appState by mainViewModel.appState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(appState.errorMessage) {
        appState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearError()
        }
    }

    val quickActions = listOf(
        QuickActionItem("Servers", "Nodes & Ping", Icons.Default.Storage, CyanPrimary, onNavigateToServers, "action_servers"),
        QuickActionItem("Subscriptions", "Auto-Feeds", Icons.Default.RssFeed, IndigoLight, onNavigateToSubscriptions, "action_subscriptions"),
        QuickActionItem("Routing", "Rules & Bypass", Icons.Default.Route, StatusGreen, onNavigateToRouting, "action_routing"),
        QuickActionItem("DNS", "DoH & Providers", Icons.Default.Dns, CyanPrimary, onNavigateToDns, "action_dns"),
        QuickActionItem("Per-App Proxy", "App Bypass", Icons.Default.Apps, ProtocolTrojan, onNavigateToPerApp, "action_per_app"),
        QuickActionItem("Statistics", "Traffic Graph", Icons.Default.BarChart, StatusGreen, onNavigateToStats, "action_stats"),
        QuickActionItem("QR / Import", "Scan & Share", Icons.Default.QrCodeScanner, CyanPrimary, onNavigateToQr, "action_qr"),
        QuickActionItem("Settings", "App & Core", Icons.Default.Settings, Slate400, onNavigateToSettings, "action_settings")
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Navy900
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_nexus_logo),
                        contentDescription = "Nexus Proxy Logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "NEXUS PROXY",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate50,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Tier: ${appState.userTier}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onNavigateToActivation,
                        modifier = Modifier.testTag("activation_key_header_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Manage Activation Key",
                            tint = CyanPrimary
                        )
                    }
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.testTag("settings_header_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Slate400
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Status & Power Button Hub
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusBadge(state = appState.connectionState)

                Spacer(modifier = Modifier.height(24.dp))

                ConnectionButton(
                    connectionState = appState.connectionState,
                    onClick = {
                        mainViewModel.toggleConnection(onNeedVpnPermission = onRequestVpnPermission)
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Connection Duration Timer
                if (appState.connectionState == ConnectionState.CONNECTED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Navy800)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = appState.getFormattedDuration(),
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate50,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Live Telemetry Speed Bar
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Navy800,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Download
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CyanPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("DOWNLOAD", style = MaterialTheme.typography.labelSmall, color = Slate400, fontSize = 10.sp)
                            Text(
                                text = TrafficStats.formatSpeed(appState.trafficStats.downloadSpeed),
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate50,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Upload
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(IndigoLight.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = IndigoLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("UPLOAD", style = MaterialTheme.typography.labelSmall, color = Slate400, fontSize = 10.sp)
                            Text(
                                text = TrafficStats.formatSpeed(appState.trafficStats.uploadSpeed),
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate50,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Active Server Selector Card
            Text(
                text = "SELECTED PROXY SERVER",
                style = MaterialTheme.typography.labelMedium,
                color = Slate400,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Navy800,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onNavigateToServers)
                    .testTag("dashboard_selected_server_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Navy700)
                            .border(1.dp, CyanPrimary.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appState.selectedServer?.name ?: "No server selected",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate50,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            appState.selectedServer?.let {
                                ProtocolTag(protocol = it.protocol)
                                PingBadge(ping = it.lastPing)
                            } ?: Text(
                                text = "Tap to choose a node",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Switch Server",
                        tint = CyanPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Access Grid
            Text(
                text = "NETWORK TOOLS & MODULES",
                style = MaterialTheme.typography.labelMedium,
                color = Slate400,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (chunk in quickActions.chunked(2)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (item in chunk) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Navy800,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, Slate600.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = item.onClick)
                                    .testTag(item.testTag)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(item.iconTint.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = item.iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Slate50,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate400,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
