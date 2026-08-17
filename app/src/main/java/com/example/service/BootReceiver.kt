package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.example.NexusApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as? NexusApplication ?: return
            val authManager = app.authManager
            val settingsRepo = app.settingsRepository

            CoroutineScope(Dispatchers.IO).launch {
                val startOnBoot = settingsRepo.getBoolean("start_on_boot", false)
                if (startOnBoot && authManager.isAuthenticated()) {
                    val vpnIntent = VpnService.prepare(context)
                    if (vpnIntent == null) {
                        // Already has VPN permission
                        val servers = app.serverRepository.allServers.firstOrNull() ?: emptyList()
                        val server = servers.firstOrNull { it.favorite } ?: servers.firstOrNull()
                        if (server != null) {
                            ProxyVpnService.startVpn(context, server)
                        }
                    }
                }
            }
        }
    }
}
