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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProxyConfig
import com.example.data.model.ProxyProtocol
import com.example.data.model.ServerEntity
import com.example.ui.components.NexusTopBar
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.StatusRed
import com.example.ui.viewmodel.ServerViewModel
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerEditorScreen(
    serverId: Long,
    serverViewModel: ServerViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var protocol by remember { mutableStateOf(ProxyProtocol.VLESS) }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("443") }
    var uuidOrPassword by remember { mutableStateOf("") }
    var network by remember { mutableStateOf("tcp") }
    var security by remember { mutableStateOf("reality") }
    var sni by remember { mutableStateOf("") }
    var path by remember { mutableStateOf("/") }
    var hostHeader by remember { mutableStateOf("") }
    var publicKey by remember { mutableStateOf("") }
    var shortId by remember { mutableStateOf("") }
    var fingerprint by remember { mutableStateOf("chrome") }
    var flow by remember { mutableStateOf("xtls-rprx-vision") }
    var alterId by remember { mutableStateOf("0") }
    var method by remember { mutableStateOf("chacha20-poly1305") }
    var wgAddress by remember { mutableStateOf("10.0.0.2/32") }
    var wgPrivateKey by remember { mutableStateOf("") }
    var wgPublicKey by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var protocolDropdownExpanded by remember { mutableStateOf(false) }
    var networkDropdownExpanded by remember { mutableStateOf(false) }
    var securityDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(serverId) {
        if (serverId > 0L) {
            val s = serverViewModel.uiState.value.servers.firstOrNull { it.id == serverId }
            if (s != null) {
                name = s.name
                address = s.address
                port = s.port.toString()
                val config = s.toProxyConfig()
                protocol = config.protocol
                uuidOrPassword = if (config.uuid.isNotBlank()) config.uuid else config.password
                network = config.network
                security = config.security
                sni = config.sni
                path = config.path
                hostHeader = config.host
                publicKey = config.publicKey
                shortId = config.shortId
                fingerprint = config.fingerprint
                flow = config.flow
                alterId = config.alterId.toString()
                method = config.method
                wgAddress = config.wgAddress
                wgPrivateKey = config.wgPrivateKey
                wgPublicKey = config.wgPublicKey
            }
        } else {
            // New server defaults
            uuidOrPassword = UUID.randomUUID().toString()
            name = "New Custom Node"
        }
    }

    Scaffold(
        topBar = {
            NexusTopBar(
                title = if (serverId > 0L) "Edit Server" else "New Proxy Node",
                onBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = {
                            if (name.isBlank() || address.isBlank() || port.isBlank()) {
                                errorMessage = "Please fill in server name, address, and port."
                                return@IconButton
                            }
                            val portInt = port.toIntOrNull() ?: 443
                            val config = ProxyConfig(
                                protocol = protocol,
                                serverAddress = address.trim(),
                                serverPort = portInt,
                                uuid = if (protocol == ProxyProtocol.VLESS || protocol == ProxyProtocol.VMESS) uuidOrPassword.trim() else "",
                                password = if (protocol == ProxyProtocol.TROJAN || protocol == ProxyProtocol.SHADOWSOCKS) uuidOrPassword.trim() else "",
                                network = network,
                                security = security,
                                sni = sni.trim(),
                                path = path.trim(),
                                host = hostHeader.trim(),
                                publicKey = publicKey.trim(),
                                shortId = shortId.trim(),
                                fingerprint = fingerprint.trim(),
                                flow = flow.trim(),
                                alterId = alterId.toIntOrNull() ?: 0,
                                method = method,
                                wgAddress = wgAddress.trim(),
                                wgPrivateKey = wgPrivateKey.trim(),
                                wgPublicKey = wgPublicKey.trim()
                            )

                            val entity = ServerEntity(
                                id = serverId,
                                name = name.trim(),
                                address = address.trim(),
                                port = portInt,
                                protocol = protocol.name,
                                configJson = config.toJson(),
                                updatedAt = System.currentTimeMillis()
                            )

                            coroutineScope.launch {
                                serverViewModel.saveOrUpdateServer(entity)
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.testTag("save_server_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save Server", tint = CyanPrimary)
                    }
                }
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
            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusRed.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = StatusRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Protocol Selector
            Text("PROTOCOL TYPE", style = MaterialTheme.typography.labelMedium, color = CyanPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = protocolDropdownExpanded,
                onExpandedChange = { protocolDropdownExpanded = !protocolDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = protocol.name,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = protocolDropdownExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = Slate600,
                        focusedTextColor = Slate50,
                        unfocusedTextColor = Slate50,
                        focusedContainerColor = Navy800,
                        unfocusedContainerColor = Navy800
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.menuAnchor().fillMaxWidth().testTag("protocol_selector")
                )
                ExposedDropdownMenu(
                    expanded = protocolDropdownExpanded,
                    onDismissRequest = { protocolDropdownExpanded = false },
                    modifier = Modifier.background(Navy800)
                ) {
                    ProxyProtocol.values().forEach { proto ->
                        DropdownMenuItem(
                            text = { Text(proto.name, color = Slate50) },
                            onClick = {
                                protocol = proto
                                protocolDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // General Info Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Navy800,
                modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("NODE DETAILS", style = MaterialTheme.typography.labelMedium, color = Slate400, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Server Display Name", color = Slate400) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = Slate600,
                            focusedTextColor = Slate50,
                            unfocusedTextColor = Slate50,
                            focusedContainerColor = Navy700,
                            unfocusedContainerColor = Navy700
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("input_server_name")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Host / IP", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            modifier = Modifier.weight(2f).testTag("input_server_address")
                        )

                        OutlinedTextField(
                            value = port,
                            onValueChange = { port = it },
                            label = { Text("Port", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            modifier = Modifier.weight(1f).testTag("input_server_port")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (protocol == ProxyProtocol.VLESS || protocol == ProxyProtocol.VMESS) {
                        OutlinedTextField(
                            value = uuidOrPassword,
                            onValueChange = { uuidOrPassword = it },
                            label = { Text("UUID", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_uuid")
                        )
                    } else if (protocol == ProxyProtocol.TROJAN || protocol == ProxyProtocol.SHADOWSOCKS) {
                        OutlinedTextField(
                            value = uuidOrPassword,
                            onValueChange = { uuidOrPassword = it },
                            label = { Text("Password", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("input_password")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transport & Security Card
            if (protocol != ProxyProtocol.WIREGUARD) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Navy800,
                    modifier = Modifier.fillMaxWidth().border(1.dp, Slate600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("STREAM & SECURITY SETTINGS", style = MaterialTheme.typography.labelMedium, color = Slate400, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = network,
                                onValueChange = { network = it },
                                label = { Text("Network (tcp/ws/grpc)", color = Slate400) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanPrimary,
                                    unfocusedBorderColor = Slate600,
                                    focusedTextColor = Slate50,
                                    unfocusedTextColor = Slate50,
                                    focusedContainerColor = Navy700,
                                    unfocusedContainerColor = Navy700
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = security,
                                onValueChange = { security = it },
                                label = { Text("Security (none/tls/reality)", color = Slate400) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanPrimary,
                                    unfocusedBorderColor = Slate600,
                                    focusedTextColor = Slate50,
                                    unfocusedTextColor = Slate50,
                                    focusedContainerColor = Navy700,
                                    unfocusedContainerColor = Navy700
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = sni,
                            onValueChange = { sni = it },
                            label = { Text("SNI (Server Name Indication)", color = Slate400) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = Slate600,
                                focusedTextColor = Slate50,
                                unfocusedTextColor = Slate50,
                                focusedContainerColor = Navy700,
                                unfocusedContainerColor = Navy700
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (security == "reality") {
                            OutlinedTextField(
                                value = publicKey,
                                onValueChange = { publicKey = it },
                                label = { Text("Reality Public Key (pbk)", color = Slate400) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanPrimary,
                                    unfocusedBorderColor = Slate600,
                                    focusedTextColor = Slate50,
                                    unfocusedTextColor = Slate50,
                                    focusedContainerColor = Navy700,
                                    unfocusedContainerColor = Navy700
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = shortId,
                                onValueChange = { shortId = it },
                                label = { Text("Short ID (sid)", color = Slate400) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanPrimary,
                                    unfocusedBorderColor = Slate600,
                                    focusedTextColor = Slate50,
                                    unfocusedTextColor = Slate50,
                                    focusedContainerColor = Navy700,
                                    unfocusedContainerColor = Navy700
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
