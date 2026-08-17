package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.NexusApplication
import com.example.data.model.ProxyConfig
import com.example.data.model.ServerEntity
import com.example.domain.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ProxyVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var proxyCore: ProxyCore = CoreAdapter()
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var durationJob: Job? = null
    private var statsCollectorJob: Job? = null

    companion object {
        const val ACTION_CONNECT = "com.example.nexus.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.example.nexus.ACTION_DISCONNECT"
        const val EXTRA_CONFIG_JSON = "extra_config_json"
        const val EXTRA_SERVER_NAME = "extra_server_name"
        const val EXTRA_SERVER_ID = "extra_server_id"

        private const val NOTIFICATION_ID = 9901
        private const val CHANNEL_ID = "nexus_vpn_status_channel"

        private val _connectionStateFlow = MutableStateFlow(ConnectionState.DISCONNECTED)
        val connectionStateFlow: StateFlow<ConnectionState> = _connectionStateFlow.asStateFlow()

        private val _activeServerFlow = MutableStateFlow<ServerEntity?>(null)
        val activeServerFlow: StateFlow<ServerEntity?> = _activeServerFlow.asStateFlow()

        private val _durationSecondsFlow = MutableStateFlow(0L)
        val durationSecondsFlow: StateFlow<Long> = _durationSecondsFlow.asStateFlow()

        private val _trafficStatsFlow = MutableStateFlow(TrafficStats())
        val trafficStatsFlow: StateFlow<TrafficStats> = _trafficStatsFlow.asStateFlow()

        fun startVpn(context: Context, server: ServerEntity) {
            val intent = Intent(context, ProxyVpnService::class.java).apply {
                action = ACTION_CONNECT
                putExtra(EXTRA_CONFIG_JSON, server.configJson)
                putExtra(EXTRA_SERVER_NAME, server.name)
                putExtra(EXTRA_SERVER_ID, server.id)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopVpn(context: Context) {
            val intent = Intent(context, ProxyVpnService::class.java).apply {
                action = ACTION_DISCONNECT
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        proxyCore.initialize()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                val configJson = intent.getStringExtra(EXTRA_CONFIG_JSON) ?: ""
                val serverName = intent.getStringExtra(EXTRA_SERVER_NAME) ?: "Nexus Proxy Node"
                val serverId = intent.getLongExtra(EXTRA_SERVER_ID, 0L)

                val server = ServerEntity(
                    id = serverId,
                    name = serverName,
                    address = "",
                    port = 443,
                    protocol = "VLESS",
                    configJson = configJson
                )
                _activeServerFlow.value = server
                startTunnel(server)
            }
            ACTION_DISCONNECT -> {
                stopTunnel()
            }
        }
        return START_STICKY
    }

    private fun startTunnel(server: ServerEntity) {
        serviceScope.launch {
            _connectionStateFlow.value = ConnectionState.CONNECTING
            startForeground(NOTIFICATION_ID, buildNotification("Connecting to ${server.name}...", "Establishing secure encrypted tunnel"))

            try {
                // Read DNS & MTU settings
                val settingsRepo = (application as? NexusApplication)?.settingsRepository
                val dnsServers = settingsRepo?.getSettingDirect("dns_servers", "1.1.1.1") ?: "1.1.1.1"
                val mtuStr = settingsRepo?.getSettingDirect("mtu", "1500") ?: "1500"
                val mtu = mtuStr.toIntOrNull() ?: 1500

                val perAppMode = settingsRepo?.getSettingDirect("per_app_mode", "ALL") ?: "ALL"
                val perAppPackages = settingsRepo?.getSettingDirect("per_app_packages", "") ?: ""

                val builder = Builder()
                    .setSession("NexusProxy - ${server.name}")
                    .setMtu(mtu)
                    .addAddress("10.0.0.2", 24)
                    .addRoute("0.0.0.0", 0)

                // Add configured DNS
                val dnsList = dnsServers.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                for (dns in dnsList) {
                    try {
                        builder.addDnsServer(dns)
                    } catch (e: Exception) {
                        // Skip invalid DNS format
                    }
                }

                // Handle Per-App Proxy routing
                if (perAppPackages.isNotBlank()) {
                    val packages = perAppPackages.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    for (pkg in packages) {
                        try {
                            if (perAppMode == "ALLOW_SELECTED") {
                                builder.addAllowedApplication(pkg)
                            } else if (perAppMode == "EXCLUDE_SELECTED") {
                                builder.addDisallowedApplication(pkg)
                            }
                        } catch (e: Exception) {
                            // Package not installed or invalid
                        }
                    }
                }

                vpnInterface = builder.establish()
                val fd = vpnInterface?.fd

                // Start Core
                val proxyConfig = server.toProxyConfig()
                val started = proxyCore.start(proxyConfig, fd)

                if (started) {
                    _connectionStateFlow.value = ConnectionState.CONNECTED
                    startStatsAndDurationLoops(server.name)
                } else {
                    _connectionStateFlow.value = ConnectionState.ERROR
                    stopTunnel()
                }
            } catch (e: Exception) {
                _connectionStateFlow.value = ConnectionState.ERROR
                stopTunnel()
            }
        }
    }

    private fun startStatsAndDurationLoops(serverName: String) {
        _durationSecondsFlow.value = 0L

        durationJob?.cancel()
        durationJob = serviceScope.launch {
            while (isActive && _connectionStateFlow.value == ConnectionState.CONNECTED) {
                delay(1000)
                _durationSecondsFlow.value += 1
                updateForegroundNotification(serverName)
            }
        }

        statsCollectorJob?.cancel()
        statsCollectorJob = serviceScope.launch {
            proxyCore.getStats().collect { stats ->
                _trafficStatsFlow.value = stats
            }
        }
    }

    private fun stopTunnel() {
        serviceScope.launch {
            _connectionStateFlow.value = ConnectionState.STOPPING
            durationJob?.cancel()
            statsCollectorJob?.cancel()

            try {
                proxyCore.stop()
            } catch (e: Exception) {
                // Ignore
            }

            try {
                vpnInterface?.close()
                vpnInterface = null
            } catch (e: Exception) {
                // Ignore
            }

            _connectionStateFlow.value = ConnectionState.DISCONNECTED
            _durationSecondsFlow.value = 0L
            _trafficStatsFlow.value = TrafficStats()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "VPN Connection Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live connection status and data throughput"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateForegroundNotification(serverName: String) {
        val duration = _durationSecondsFlow.value
        val hours = duration / 3600
        val minutes = (duration % 3600) / 60
        val seconds = duration % 60
        val timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)

        val stats = _trafficStatsFlow.value
        val speedStr = "↓ ${TrafficStats.formatSpeed(stats.downloadSpeed)}  ↑ ${TrafficStats.formatSpeed(stats.uploadSpeed)}"

        val notification = buildNotification(
            title = "Connected: $serverName",
            content = "$timeStr • $speedStr"
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(title: String, content: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val disconnectIntent = Intent(this, ProxyVpnService::class.java).apply {
            action = ACTION_DISCONNECT
        }
        val disconnectPending = PendingIntent.getService(
            this,
            1,
            disconnectIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(openPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Disconnect", disconnectPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        durationJob?.cancel()
        statsCollectorJob?.cancel()
        try {
            vpnInterface?.close()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
