package com.example.service

import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.NexusApplication
import com.example.domain.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.N)
class ProxyTileService : TileService() {

    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val app = application as? NexusApplication ?: return
        val authManager = app.authManager

        if (!authManager.isAuthenticated()) {
            unlockAndRun {
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                if (intent != null) {
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivityAndCollapse(intent)
                }
            }
            return
        }

        val currentState = ProxyVpnService.connectionStateFlow.value
        if (currentState == ConnectionState.CONNECTED) {
            ProxyVpnService.stopVpn(this)
            updateTileState()
        } else if (currentState == ConnectionState.DISCONNECTED) {
            val vpnIntent = VpnService.prepare(this)
            if (vpnIntent != null) {
                // VPN permission dialog required
                unlockAndRun {
                    val intent = packageManager.getLaunchIntentForPackage(packageName)
                    if (intent != null) {
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivityAndCollapse(intent)
                    }
                }
                return
            }

            scope.launch {
                val serverRepo = app.serverRepository
                val servers = serverRepo.allServers.firstOrNull() ?: emptyList()
                val server = servers.firstOrNull { it.favorite } ?: servers.firstOrNull()
                if (server != null) {
                    ProxyVpnService.startVpn(this@ProxyTileService, server)
                }
                updateTileState()
            }
        }
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = ProxyVpnService.connectionStateFlow.value
        val server = ProxyVpnService.activeServerFlow.value

        when (state) {
            ConnectionState.CONNECTED -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = server?.name ?: "Nexus Connected"
                tile.contentDescription = "VPN is connected"
            }
            ConnectionState.CONNECTING, ConnectionState.STOPPING -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = if (state == ConnectionState.CONNECTING) "Connecting..." else "Stopping..."
                tile.contentDescription = "VPN is changing state"
            }
            ConnectionState.DISCONNECTED, ConnectionState.ERROR -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Nexus Proxy"
                tile.contentDescription = "VPN is disconnected"
            }
        }
        tile.updateTile()
    }
}
