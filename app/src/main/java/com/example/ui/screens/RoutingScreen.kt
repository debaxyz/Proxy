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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.RoutingRuleEntity
import com.example.ui.components.NexusTopBar
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.ProtocolTrojan
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutingScreen(
    settingsViewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    var ruleName by remember { mutableStateOf("") }
    var ruleType by remember { mutableStateOf("DOMAIN") } // DOMAIN, IP, GEOIP, GEOSITE
    var ruleTarget by remember { mutableStateOf("") }
    var ruleOutbound by remember { mutableStateOf("DIRECT") } // DIRECT, PROXY, BLOCK
    var typeDropdownExpanded by remember { mutableStateOf(false) }
    var outboundDropdownExpanded by remember { mutableStateOf(false) }

    val routingModes = listOf("Global Proxy", "Rule Based", "Bypass LAN & China", "Direct")

    Scaffold(
        topBar = {
            NexusTopBar(
                title = "Routing Rules",
                onBack = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = CyanPrimary,
                contentColor = Navy900,
                modifier = Modifier.testTag("add_routing_rule_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Rule")
            }
        },
        containerColor = Navy900
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Routing Mode Selector
            Text("GLOBAL ROUTING MODE", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    routingModes.forEach { mode ->
                        val isSelected = uiState.routingMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Navy700 else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isSelected) CyanPrimary else Color.Transparent, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("routing_mode_$mode")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, if (isSelected) CyanPrimary else Slate500, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CyanPrimary))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = mode,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) Slate50 else Slate400,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("CUSTOM TRAFFIC RULES", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.routingRules, key = { it.id }) { rule ->
                    val (outboundColor, outboundBg) = when (rule.outbound.uppercase()) {
                        "DIRECT" -> StatusGreen to StatusGreen.copy(alpha = 0.15f)
                        "PROXY" -> CyanPrimary to CyanPrimary.copy(alpha = 0.15f)
                        "BLOCK" -> StatusRed to StatusRed.copy(alpha = 0.15f)
                        else -> Slate400 to Slate600.copy(alpha = 0.15f)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Navy800,
                        modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = rule.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Slate50,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(outboundBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = rule.outbound.uppercase(),
                                            color = outboundColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${rule.type}: ${rule.value}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = rule.enabled,
                                    onCheckedChange = { settingsViewModel.toggleRoutingRule(rule) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = CyanPrimary,
                                        checkedTrackColor = Navy700
                                    )
                                )
                                IconButton(onClick = { settingsViewModel.deleteRoutingRule(rule) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Rule", tint = StatusRed)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Routing Rule", color = Slate50) },
            text = {
                Column {
                    OutlinedTextField(
                        value = ruleName,
                        onValueChange = { ruleName = it },
                        label = { Text("Rule Description", color = Slate400) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = Slate600,
                            focusedTextColor = Slate50,
                            unfocusedTextColor = Slate50
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = ruleTarget,
                        onValueChange = { ruleTarget = it },
                        label = { Text("Target Domains / IPs (comma separated)", color = Slate400) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = Slate600,
                            focusedTextColor = Slate50,
                            unfocusedTextColor = Slate50
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { ruleOutbound = "DIRECT" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ruleOutbound == "DIRECT") StatusGreen else Navy700
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Direct", color = if (ruleOutbound == "DIRECT") Navy900 else Slate400, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { ruleOutbound = "PROXY" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ruleOutbound == "PROXY") CyanPrimary else Navy700
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Proxy", color = if (ruleOutbound == "PROXY") Navy900 else Slate400, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { ruleOutbound = "BLOCK" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ruleOutbound == "BLOCK") StatusRed else Navy700
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Block", color = if (ruleOutbound == "BLOCK") Slate50 else Slate400, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ruleName.isNotBlank() && ruleTarget.isNotBlank()) {
                            settingsViewModel.addRoutingRule(
                                RoutingRuleEntity(
                                    name = ruleName.trim(),
                                    type = ruleType,
                                    value = ruleTarget.trim(),
                                    outbound = ruleOutbound
                                )
                            )
                            ruleName = ""
                            ruleTarget = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                ) {
                    Text("Add Rule", color = Navy900, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = Slate400)
                }
            },
            containerColor = Navy800
        )
    }
}
