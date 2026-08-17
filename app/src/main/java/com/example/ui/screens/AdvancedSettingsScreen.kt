package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSettingsScreen(
    settingsViewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    var mtuInput by remember { mutableStateOf(uiState.mtu) }
    var sniffing by remember { mutableStateOf(uiState.sniffing) }
    var muxEnabled by remember { mutableStateOf(uiState.muxEnabled) }
    var logLevel by remember { mutableStateOf(uiState.logLevel) }
    var logDropdownExpanded by remember { mutableStateOf(false) }

    val logLevels = listOf("debug", "info", "warning", "error", "none")

    Scaffold(
        topBar = {
            NexusTopBar(
                title = "Advanced Core Settings",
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
            Text("PACKET & INTERFACE TUNING", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = mtuInput,
                        onValueChange = { mtuInput = it },
                        label = { Text("TUN Interface MTU (1280 - 1500)", color = Slate400) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = Slate600,
                            focusedTextColor = Slate50,
                            unfocusedTextColor = Slate50
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("mtu_input")
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Traffic Sniffing & Domain Resolution", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                            Text("Inspect TLS/HTTP packets to extract exact destination domains", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        }
                        Switch(
                            checked = sniffing,
                            onCheckedChange = { sniffing = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = Navy700)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Multiplexing (Mux.Cool)", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)
                            Text("Combine multiple TCP streams over a single connection", style = MaterialTheme.typography.bodySmall, color = Slate400)
                        }
                        Switch(
                            checked = muxEnabled,
                            onCheckedChange = { muxEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanPrimary, checkedTrackColor = Navy700)
                        )
                    }

                    // Log Level
                    Text("Core Diagnostics Log Level", style = MaterialTheme.typography.titleSmall, color = Slate50, fontWeight = FontWeight.SemiBold)

                    ExposedDropdownMenuBox(
                        expanded = logDropdownExpanded,
                        onExpandedChange = { logDropdownExpanded = !logDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = logLevel.uppercase(),
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = logDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = logDropdownExpanded,
                            onDismissRequest = { logDropdownExpanded = false },
                            modifier = Modifier.background(Navy800)
                        ) {
                            logLevels.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(level.uppercase(), color = Slate50) },
                                    onClick = {
                                        logLevel = level
                                        logDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            settingsViewModel.setAdvancedOptions(
                                mtu = mtuInput.trim(),
                                sniffing = sniffing,
                                mux = muxEnabled,
                                logLevel = logLevel
                            )
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                        modifier = Modifier.fillMaxWidth().testTag("save_advanced_settings_btn")
                    ) {
                        Text("Apply & Save Settings", color = Navy900, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
