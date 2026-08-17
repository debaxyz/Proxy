package com.example.domain

import com.example.data.model.ServerEntity
import com.example.service.TrafficStats

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    STOPPING,
    ERROR;

    val isConnected: Boolean
        get() = this == CONNECTED

    val isBusy: Boolean
        get() = this == CONNECTING || this == STOPPING
}

data class AppState(
    val isAuthenticated: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val selectedServer: ServerEntity? = null,
    val trafficStats: TrafficStats = TrafficStats(),
    val connectionDurationSeconds: Long = 0L,
    val errorMessage: String? = null,
    val userTier: String = "Pro"
) {
    fun getFormattedDuration(): String {
        val seconds = connectionDurationSeconds % 60
        val minutes = (connectionDurationSeconds / 60) % 60
        val hours = connectionDurationSeconds / 3600
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
}
