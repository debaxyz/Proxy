package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val port: Int,
    val protocol: String, // VLESS, VMESS, TROJAN, SHADOWSOCKS, WIREGUARD, SOCKS, HTTP
    val configJson: String,
    val groupId: Long = 0,
    val subscriptionId: Long = 0,
    val favorite: Boolean = false,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastPing: Int = -1 // in ms, -1 means untested or timeout
) {
    fun toProxyConfig(): ProxyConfig {
        return ProxyConfig.fromJson(configJson)
    }
}
