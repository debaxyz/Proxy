package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.NexusTopBar
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onNavigateToAdvanced: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToActivation: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            NexusTopBar(
                title = "Settings",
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
            // General Settings Card
            Text("AUTOMATION & CONNECTION", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Start on Boot", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                                Text("Automatically establish VPN after device restarts", style = MaterialTheme.typography.bodySmall, color = Slate400)
                            }
                        }
                        Switch(
                            checked = uiState.startOnBoot,
                            onCheckedChange = { settingsViewModel.setStartOnBoot(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = Navy700),
                            modifier = Modifier.testTag("switch_start_on_boot")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Autorenew, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Auto Reconnect", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                                Text("Resume tunnel when switching WiFi or Mobile networks", style = MaterialTheme.typography.bodySmall, color = Slate400)
                            }
                        }
                        Switch(
                            checked = uiState.autoReconnect,
                            onCheckedChange = { settingsViewModel.setAutoReconnect(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = Navy700),
                            modifier = Modifier.testTag("switch_auto_reconnect")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Navigation Links Card
            Text("ADVANCED & IDENTITY", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    // Activation Key Management
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToActivation)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("link_activation_screen")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Activation Key & Tier", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                            Text("Check subscription validity and hardware tokens", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                    }

                    // Advanced Network Settings
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToAdvanced)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("link_advanced_screen")
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Advanced Core Settings", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                            Text("MTU, TCP/UDP sniffing, multiplexing, log levels", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                    }

                    // About App
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToAbout)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("link_about_screen")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("About Nexus Proxy", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                            Text("Version 2.0.14 • Clean architecture build", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
