package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ProxyConfig
import com.example.data.model.ProxyProtocol
import com.example.data.model.RoutingRuleEntity
import com.example.data.model.ServerEntity
import com.example.data.model.ServerGroupEntity
import com.example.data.model.SettingsEntity
import com.example.data.model.SubscriptionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ServerEntity::class,
        SubscriptionEntity::class,
        ServerGroupEntity::class,
        RoutingRuleEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serverDao(): ServerDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun serverGroupDao(): ServerGroupDao
    abstract fun routingRuleDao(): RoutingRuleDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexus_proxy_db"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch {
                        populateInitialData(database)
                    }
                }
            }

            private suspend fun populateInitialData(database: AppDatabase) {
                // Pre-populate Default Groups
                val groupDao = database.serverGroupDao()
                val allGroup = ServerGroupEntity(id = 1, name = "All Servers", isSystem = true, orderIndex = 0)
                val defaultGroup = ServerGroupEntity(id = 2, name = "Favorites", isSystem = true, orderIndex = 1)
                val premiumGroup = ServerGroupEntity(id = 3, name = "Premium Nodes", isSystem = false, orderIndex = 2)
                groupDao.insertGroup(allGroup)
                groupDao.insertGroup(defaultGroup)
                groupDao.insertGroup(premiumGroup)

                // Pre-populate default sample proxy servers (VLESS, VMess, Trojan, Shadowsocks)
                val serverDao = database.serverDao()
                val vlessConfig = ProxyConfig(
                    protocol = ProxyProtocol.VLESS,
                    serverAddress = "jp01.nexus-edge.net",
                    serverPort = 443,
                    uuid = "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d",
                    network = "tcp",
                    security = "reality",
                    sni = "gateway.cloudflare.com",
                    publicKey = "m_mJ8kX1T3p_z0a9v8u7t6s5r4q3p2o1n0m9l8k7j6i",
                    shortId = "6ba7b810",
                    flow = "xtls-rprx-vision"
                )
                val vmessConfig = ProxyConfig(
                    protocol = ProxyProtocol.VMESS,
                    serverAddress = "sg01.nexus-edge.net",
                    serverPort = 443,
                    uuid = "f47ac10b-58cc-4372-a567-0e02b2c3d479",
                    network = "ws",
                    path = "/vmess-ws",
                    host = "sg01.nexus-edge.net",
                    security = "tls",
                    sni = "sg01.nexus-edge.net"
                )
                val trojanConfig = ProxyConfig(
                    protocol = ProxyProtocol.TROJAN,
                    serverAddress = "de01.nexus-edge.net",
                    serverPort = 443,
                    password = "NexusSecurePassword2026",
                    network = "tcp",
                    security = "tls",
                    sni = "de01.nexus-edge.net"
                )
                val ssConfig = ProxyConfig(
                    protocol = ProxyProtocol.SHADOWSOCKS,
                    serverAddress = "us01.nexus-edge.net",
                    serverPort = 8388,
                    password = "NexusSecretSSKey!",
                    method = "chacha20-poly1305"
                )
                val wgConfig = ProxyConfig(
                    protocol = ProxyProtocol.WIREGUARD,
                    serverAddress = "uk01.nexus-edge.net",
                    serverPort = 51820,
                    wgPrivateKey = "aGVsbG93b3JsZHNlY3JldGtleTEyMzQ1Njc4OTA=",
                    wgPublicKey = "cHVibGlja2V5MTIzNDU2Nzg5MDEyMzQ1Njc4OTA=",
                    wgAddress = "10.14.0.2/32",
                    wgMtu = 1420
                )

                serverDao.insertServers(
                    listOf(
                        ServerEntity(
                            name = "Japan 01 • Tokyo Reality",
                            address = "jp01.nexus-edge.net",
                            port = 443,
                            protocol = "VLESS",
                            configJson = vlessConfig.toJson(),
                            groupId = 1,
                            favorite = true,
                            lastPing = 42
                        ),
                        ServerEntity(
                            name = "Singapore 01 • Ultra Fast WS",
                            address = "sg01.nexus-edge.net",
                            port = 443,
                            protocol = "VMESS",
                            configJson = vmessConfig.toJson(),
                            groupId = 1,
                            favorite = true,
                            lastPing = 68
                        ),
                        ServerEntity(
                            name = "Germany 01 • Frankfurt TLS",
                            address = "de01.nexus-edge.net",
                            port = 443,
                            protocol = "TROJAN",
                            configJson = trojanConfig.toJson(),
                            groupId = 1,
                            favorite = false,
                            lastPing = 135
                        ),
                        ServerEntity(
                            name = "US 01 • Los Angeles SS",
                            address = "us01.nexus-edge.net",
                            port = 8388,
                            protocol = "SHADOWSOCKS",
                            configJson = ssConfig.toJson(),
                            groupId = 1,
                            favorite = false,
                            lastPing = 175
                        ),
                        ServerEntity(
                            name = "UK 01 • London WireGuard",
                            address = "uk01.nexus-edge.net",
                            port = 51820,
                            protocol = "WIREGUARD",
                            configJson = wgConfig.toJson(),
                            groupId = 1,
                            favorite = false,
                            lastPing = 148
                        )
                    )
                )

                // Pre-populate Default Routing Rules
                val ruleDao = database.routingRuleDao()
                ruleDao.insertRules(
                    listOf(
                        RoutingRuleEntity(
                            name = "Bypass LAN & Private IP",
                            type = "IP_CIDR",
                            value = "10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16, 127.0.0.0/8",
                            outbound = "DIRECT",
                            orderIndex = 0
                        ),
                        RoutingRuleEntity(
                            name = "Block Ads & Malware",
                            type = "GEOSITE",
                            value = "category-ads-all, malware",
                            outbound = "BLOCK",
                            orderIndex = 1
                        ),
                        RoutingRuleEntity(
                            name = "Direct Domestic Traffic",
                            type = "GEOIP",
                            value = "private",
                            outbound = "DIRECT",
                            orderIndex = 2
                        ),
                        RoutingRuleEntity(
                            name = "Global Proxy Fallback",
                            type = "DOMAIN",
                            value = "all",
                            outbound = "PROXY",
                            orderIndex = 3
                        )
                    )
                )

                // Pre-populate Default Settings
                val settingsDao = database.settingsDao()
                settingsDao.setSetting(SettingsEntity("dns_provider", "Cloudflare"))
                settingsDao.setSetting(SettingsEntity("dns_servers", "1.1.1.1, 1.0.0.1, 2606:4700:4700::1111"))
                settingsDao.setSetting(SettingsEntity("dns_doh_url", "https://cloudflare-dns.com/dns-query"))
                settingsDao.setSetting(SettingsEntity("fake_dns", "true"))
                settingsDao.setSetting(SettingsEntity("ipv6_enabled", "true"))
                settingsDao.setSetting(SettingsEntity("routing_mode", "Rule Based"))
                settingsDao.setSetting(SettingsEntity("per_app_mode", "ALL"))
                settingsDao.setSetting(SettingsEntity("per_app_packages", ""))
                settingsDao.setSetting(SettingsEntity("mtu", "1500"))
                settingsDao.setSetting(SettingsEntity("start_on_boot", "false"))
                settingsDao.setSetting(SettingsEntity("auto_reconnect", "true"))
                settingsDao.setSetting(SettingsEntity("sniffing", "true"))
                settingsDao.setSetting(SettingsEntity("mux_enabled", "false"))
                settingsDao.setSetting(SettingsEntity("log_level", "warning"))
            }
        }
    }
}
