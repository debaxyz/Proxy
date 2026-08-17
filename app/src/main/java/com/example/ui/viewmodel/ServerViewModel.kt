package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NexusApplication
import com.example.data.model.ServerEntity
import com.example.data.model.ServerGroupEntity
import com.example.data.parser.UriExporter
import com.example.data.parser.UriParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ServerSortMode {
    PING,
    NAME,
    PROTOCOL,
    RECENT
}

data class ServerListUiState(
    val servers: List<ServerEntity> = emptyList(),
    val groups: List<ServerGroupEntity> = emptyList(),
    val selectedGroupId: Long = 1L,
    val searchQuery: String = "",
    val sortMode: ServerSortMode = ServerSortMode.PING,
    val isTestingPing: Boolean = false,
    val infoMessage: String? = null
)

class ServerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexusApplication
    private val serverRepo = app.serverRepository
    private val pingManager = app.pingManager

    private val _selectedGroupId = MutableStateFlow(1L)
    private val _searchQuery = MutableStateFlow("")
    private val _sortMode = MutableStateFlow(ServerSortMode.PING)
    private val _infoMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ServerListUiState> = combine(
        serverRepo.allServers,
        serverRepo.allGroups,
        _selectedGroupId,
        _searchQuery,
        _sortMode,
        pingManager.isTestingFlow,
        _infoMessage
    ) { params ->
        val rawServers = params[0] as List<ServerEntity>
        val groups = params[1] as List<ServerGroupEntity>
        val groupId = params[2] as Long
        val query = params[3] as String
        val sort = params[4] as ServerSortMode
        val isTesting = params[5] as Boolean
        val msg = params[6] as? String

        val filteredByGroup = if (groupId <= 1L) {
            rawServers
        } else if (groupId == 2L) {
            rawServers.filter { it.favorite }
        } else {
            rawServers.filter { it.groupId == groupId }
        }

        val filteredBySearch = if (query.isBlank()) {
            filteredByGroup
        } else {
            filteredByGroup.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.address.contains(query, ignoreCase = true) ||
                it.protocol.contains(query, ignoreCase = true)
            }
        }

        val sorted = when (sort) {
            ServerSortMode.PING -> filteredBySearch.sortedWith(
                compareBy<ServerEntity> { if (it.lastPing <= 0) 9999 else it.lastPing }
                    .thenByDescending { it.favorite }
            )
            ServerSortMode.NAME -> filteredBySearch.sortedBy { it.name.lowercase() }
            ServerSortMode.PROTOCOL -> filteredBySearch.sortedBy { it.protocol }
            ServerSortMode.RECENT -> filteredBySearch.sortedByDescending { it.updatedAt }
        }

        ServerListUiState(
            servers = sorted,
            groups = groups,
            selectedGroupId = groupId,
            searchQuery = query,
            sortMode = sort,
            isTestingPing = isTesting,
            infoMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ServerListUiState()
    )

    fun selectGroup(groupId: Long) {
        _selectedGroupId.value = groupId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortMode(mode: ServerSortMode) {
        _sortMode.value = mode
    }

    fun toggleFavorite(server: ServerEntity) {
        viewModelScope.launch {
            serverRepo.toggleFavorite(server.id, server.favorite)
        }
    }

    fun deleteServer(server: ServerEntity) {
        viewModelScope.launch {
            serverRepo.deleteServer(server)
            _infoMessage.value = "Deleted '${server.name}'"
        }
    }

    fun duplicateServer(server: ServerEntity) {
        viewModelScope.launch {
            serverRepo.duplicateServer(server)
            _infoMessage.value = "Duplicated '${server.name}'"
        }
    }

    fun pingServer(server: ServerEntity) {
        pingManager.testServerPing(server)
    }

    fun pingAllServers() {
        viewModelScope.launch {
            val currentServers = uiState.value.servers
            pingManager.testAllServers(currentServers)
        }
    }

    fun importConfig(rawText: String): Boolean {
        val server = UriParser.parse(rawText)
        return if (server != null) {
            viewModelScope.launch {
                serverRepo.insertServer(server)
                _infoMessage.value = "Imported '${server.name}' successfully!"
            }
            true
        } else {
            // Check if it's multiple servers subscription
            val subList = UriParser.parseSubscriptionContent(rawText)
            if (subList.isNotEmpty()) {
                viewModelScope.launch {
                    serverRepo.insertServers(subList)
                    _infoMessage.value = "Imported ${subList.size} servers successfully!"
                }
                true
            } else {
                _infoMessage.value = "Invalid configuration format."
                false
            }
        }
    }

    fun importFromUri(uri: String): Boolean = importConfig(uri)

    fun getExportUri(server: ServerEntity): String = UriExporter.exportToUri(server)

    fun getExportJson(server: ServerEntity): String = UriExporter.exportToJson(server)

    fun clearInfoMessage() {
        _infoMessage.value = null
    }

    suspend fun saveOrUpdateServer(server: ServerEntity): Long {
        return if (server.id == 0L) {
            serverRepo.insertServer(server)
        } else {
            serverRepo.updateServer(server)
            server.id
        }
    }

    fun createGroup(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                serverRepo.insertGroup(ServerGroupEntity(name = name.trim()))
            }
        }
    }
}
