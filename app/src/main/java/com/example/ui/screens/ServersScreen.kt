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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ServerEntity
import com.example.ui.components.NexusTopBar
import com.example.ui.components.ServerCard
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusRed
import com.example.ui.viewmodel.ServerSortMode
import com.example.ui.viewmodel.ServerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServersScreen(
    serverViewModel: ServerViewModel,
    selectedServerId: Long,
    onSelectServer: (ServerEntity) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: (Long) -> Unit,
    onNavigateToQr: () -> Unit
) {
    val uiState by serverViewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var isSearchActive by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showAddFabMenu by remember { mutableStateOf(false) }
    var selectedServerForSheet by remember { mutableStateOf<ServerEntity?>(null) }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            serverViewModel.clearInfoMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NexusTopBar(
                title = "Proxy Nodes",
                onBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = { isSearchActive = !isSearchActive },
                        modifier = Modifier.testTag("toggle_search_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search Nodes", tint = Slate50)
                    }

                    IconButton(
                        onClick = { serverViewModel.pingAllServers() },
                        enabled = !uiState.isTestingPing,
                        modifier = Modifier.testTag("ping_all_servers_btn")
                    ) {
                        if (uiState.isTestingPing) {
                            CircularProgressIndicator(color = CyanPrimary, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(imageVector = Icons.Default.NetworkCheck, contentDescription = "Test All Pings", tint = CyanPrimary)
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier.testTag("sort_servers_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Sort, contentDescription = "Sort Servers", tint = Slate50)
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(Navy800)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Lowest Ping", color = Slate50) },
                                onClick = {
                                    serverViewModel.setSortMode(ServerSortMode.PING)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Server Name", color = Slate50) },
                                onClick = {
                                    serverViewModel.setSortMode(ServerSortMode.NAME)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Protocol", color = Slate50) },
                                onClick = {
                                    serverViewModel.setSortMode(ServerSortMode.PROTOCOL)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Recently Added", color = Slate50) },
                                onClick = {
                                    serverViewModel.setSortMode(ServerSortMode.RECENT)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(
                    onClick = { showAddFabMenu = true },
                    containerColor = CyanPrimary,
                    contentColor = Navy900,
                    modifier = Modifier.testTag("add_server_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Proxy Node")
                }

                DropdownMenu(
                    expanded = showAddFabMenu,
                    onDismissRequest = { showAddFabMenu = false },
                    modifier = Modifier.background(Navy800)
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = CyanPrimary) },
                        text = { Text("Add Manual Config", color = Slate50) },
                        onClick = {
                            showAddFabMenu = false
                            onNavigateToEditor(0L)
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null, tint = CyanPrimary) },
                        text = { Text("Import from Clipboard", color = Slate50) },
                        onClick = {
                            showAddFabMenu = false
                            clipboardManager.getText()?.text?.let { text ->
                                serverViewModel.importConfig(text)
                            }
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = CyanPrimary) },
                        text = { Text("Scan QR Code", color = Slate50) },
                        onClick = {
                            showAddFabMenu = false
                            onNavigateToQr()
                        }
                    )
                }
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
            // Search Input if toggled
            if (isSearchActive) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { serverViewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search by name, IP, or protocol...", color = Slate400) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = Slate600,
                        focusedTextColor = Slate50,
                        unfocusedTextColor = Slate50,
                        focusedContainerColor = Navy800,
                        unfocusedContainerColor = Navy800
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("server_search_input")
                )
            }

            // Group Tabs Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                items(uiState.groups) { group ->
                    val isGroupSelected = group.id == uiState.selectedGroupId
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (isGroupSelected) CyanPrimary else Navy800,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .border(
                                1.dp,
                                if (isGroupSelected) CyanPrimary else Slate600.copy(alpha = 0.4f),
                                RoundedCornerShape(100.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("group_chip_${group.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isGroupSelected) Navy900 else Slate400,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Server Count & Test Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.servers.size} NODES AVAILABLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            // Server Cards List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.servers, key = { it.id }) { server ->
                    ServerCard(
                        server = server,
                        isSelected = server.id == selectedServerId,
                        onSelect = {
                            onSelectServer(server)
                        },
                        onFavoriteToggle = {
                            serverViewModel.toggleFavorite(server)
                        },
                        onEdit = {
                            onNavigateToEditor(server.id)
                        },
                        onDelete = {
                            serverViewModel.deleteServer(server)
                        },
                        onDuplicate = {
                            serverViewModel.duplicateServer(server)
                        },
                        onTestPing = {
                            serverViewModel.pingServer(server)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
