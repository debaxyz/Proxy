package com.example.data.model

import org.json.JSONObject

data class ProxyConfig(
    val protocol: ProxyProtocol = ProxyProtocol.VLESS,
    val serverAddress: String = "",
    val serverPort: Int = 443,
    val uuid: String = "",
    val password: String = "",
    val method: String = "chacha20-poly1305", // For SS
    val flow: String = "xtls-rprx-vision", // For VLESS
    val alterId: Int = 0, // For VMess
    val network: String = "tcp", // tcp, ws, grpc, httpupgrade, xhttp
    val path: String = "/",
    val host: String = "",
    val serviceName: String = "", // For gRPC
    val security: String = "tls", // none, tls, reality
    val sni: String = "",
    val alpn: String = "h2,http/1.1",
    val allowInsecure: Boolean = false,
    val fingerprint: String = "chrome",
    // Reality settings
    val publicKey: String = "",
    val shortId: String = "",
    val spiderX: String = "",
    // WireGuard settings
    val wgPrivateKey: String = "",
    val wgPublicKey: String = "",
    val wgPresharedKey: String = "",
    val wgAddress: String = "10.0.0.2/32",
    val wgMtu: Int = 1420,
    val wgReserved: String = "",
    // Custom Raw JSON payload
    val rawJson: String = ""
) {
    fun toJson(): String {
        val obj = JSONObject()
        obj.put("protocol", protocol.name)
        obj.put("serverAddress", serverAddress)
        obj.put("serverPort", serverPort)
        obj.put("uuid", uuid)
        obj.put("password", password)
        obj.put("method", method)
        obj.put("flow", flow)
        obj.put("alterId", alterId)
        obj.put("network", network)
        obj.put("path", path)
        obj.put("host", host)
        obj.put("serviceName", serviceName)
        obj.put("security", security)
        obj.put("sni", sni)
        obj.put("alpn", alpn)
        obj.put("allowInsecure", allowInsecure)
        obj.put("fingerprint", fingerprint)
        obj.put("publicKey", publicKey)
        obj.put("shortId", shortId)
        obj.put("spiderX", spiderX)
        obj.put("wgPrivateKey", wgPrivateKey)
        obj.put("wgPublicKey", wgPublicKey)
        obj.put("wgPresharedKey", wgPresharedKey)
        obj.put("wgAddress", wgAddress)
        obj.put("wgMtu", wgMtu)
        obj.put("wgReserved", wgReserved)
        obj.put("rawJson", rawJson)
        return obj.toString()
    }

    companion object {
        fun fromJson(jsonStr: String): ProxyConfig {
            if (jsonStr.isBlank()) return ProxyConfig()
            return try {
                val obj = JSONObject(jsonStr)
                ProxyConfig(
                    protocol = try {
                        ProxyProtocol.valueOf(obj.optString("protocol", ProxyProtocol.VLESS.name))
                    } catch (e: Exception) {
                        ProxyProtocol.VLESS
                    },
                    serverAddress = obj.optString("serverAddress", ""),
                    serverPort = obj.optInt("serverPort", 443),
                    uuid = obj.optString("uuid", ""),
                    password = obj.optString("password", ""),
                    method = obj.optString("method", "chacha20-poly1305"),
                    flow = obj.optString("flow", "xtls-rprx-vision"),
                    alterId = obj.optInt("alterId", 0),
                    network = obj.optString("network", "tcp"),
                    path = obj.optString("path", "/"),
                    host = obj.optString("host", ""),
                    serviceName = obj.optString("serviceName", ""),
                    security = obj.optString("security", "tls"),
                    sni = obj.optString("sni", ""),
                    alpn = obj.optString("alpn", "h2,http/1.1"),
                    allowInsecure = obj.optBoolean("allowInsecure", false),
                    fingerprint = obj.optString("fingerprint", "chrome"),
                    publicKey = obj.optString("publicKey", ""),
                    shortId = obj.optString("shortId", ""),
                    spiderX = obj.optString("spiderX", ""),
                    wgPrivateKey = obj.optString("wgPrivateKey", ""),
                    wgPublicKey = obj.optString("wgPublicKey", ""),
                    wgPresharedKey = obj.optString("wgPresharedKey", ""),
                    wgAddress = obj.optString("wgAddress", "10.0.0.2/32"),
                    wgMtu = obj.optInt("wgMtu", 1420),
                    wgReserved = obj.optString("wgReserved", ""),
                    rawJson = obj.optString("rawJson", "")
                )
            } catch (e: Exception) {
                ProxyConfig()
            }
        }
    }
}
