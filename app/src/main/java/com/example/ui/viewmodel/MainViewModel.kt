package com.example.ui.viewmodel

import android.app.Application
import android.net.VpnService
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NexusApplication
import com.example.data.model.ServerEntity
import com.example.domain.AppState
import com.example.domain.ConnectionState
import com.example.service.ProxyVpnService
import com.example.service.TrafficStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexusApplication
    private val authManager = app.authManager
    private val serverRepo = app.serverRepository
    private val pingManager = app.pingManager

    private val _userSelectedServer = MutableStateFlow<ServerEntity?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val appState: StateFlow<AppState> = combine(
        authManager.authStateFlow,
        ProxyVpnService.connectionStateFlow,
        ProxyVpnService.activeServerFlow,
        _userSelectedServer,
        ProxyVpnService.durationSecondsFlow,
        ProxyVpnService.trafficStatsFlow,
        _errorMessage
    ) { params ->
        val isAuth = params[0] as Boolean
        val connState = params[1] as ConnectionState
        val activeServer = params[2] as? ServerEntity
        val userServer = params[3] as? ServerEntity
        val duration = params[4] as Long
        val stats = params[5] as TrafficStats
        val error = params[6] as? String

        AppState(
            isAuthenticated = isAuth,
            connectionState = connState,
            selectedServer = activeServer ?: userServer,
            trafficStats = stats,
            connectionDurationSeconds = duration,
            errorMessage = error,
            userTier = authManager.getUserTier()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState()
    )

    init {
        // Load default/favorite server on startup
        viewModelScope.launch {
            val servers = serverRepo.allServers.firstOrNull() ?: emptyList()
            if (servers.isNotEmpty()) {
                _userSelectedServer.value = servers.firstOrNull { it.favorite } ?: servers.first()
            }
        }
    }

    fun selectServer(server: ServerEntity) {
        _userSelectedServer.value = server
        if (appState.value.connectionState == ConnectionState.CONNECTED) {
            // Reconnect to new server
            ProxyVpnService.startVpn(getApplication(), server)
        }
    }

    fun toggleConnection(onNeedVpnPermission: () -> Unit) {
        if (!authManager.isAuthenticated()) {
            _errorMessage.value = "Authentication expired. Please activate your key."
            return
        }

        val currentState = appState.value.connectionState
        if (currentState == ConnectionState.CONNECTED || currentState == ConnectionState.CONNECTING) {
            ProxyVpnService.stopVpn(getApplication())
        } else {
            val server = appState.value.selectedServer
            if (server == null) {
                _errorMessage.value = "Please select a server first."
                return
            }

            val vpnIntent = VpnService.prepare(getApplication())
            if (vpnIntent != null) {
                onNeedVpnPermission()
                return
            }

            _errorMessage.value = null
            ProxyVpnService.startVpn(getApplication(), server)
        }
    }

    fun startVpnWithSelectedServer() {
        val server = appState.value.selectedServer ?: return
        ProxyVpnService.startVpn(getApplication(), server)
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun pingSelectedServer() {
        val server = appState.value.selectedServer ?: return
        pingManager.testServerPing(server)
    }
}
