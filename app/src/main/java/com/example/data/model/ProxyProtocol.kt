package com.example.data.model

enum class ProxyProtocol(val displayName: String, val scheme: String) {
    VLESS("VLESS", "vless"),
    VMESS("VMess", "vmess"),
    TROJAN("Trojan", "trojan"),
    SHADOWSOCKS("Shadowsocks", "ss"),
    WIREGUARD("WireGuard", "wireguard"),
    SOCKS("SOCKS5", "socks"),
    HTTP("HTTP", "http"),
    CUSTOM_JSON("Custom JSON", "json");

    companion object {
        fun fromScheme(scheme: String): ProxyProtocol {
            return entries.firstOrNull { it.scheme.equals(scheme, ignoreCase = true) } ?: VLESS
        }
    }
}
