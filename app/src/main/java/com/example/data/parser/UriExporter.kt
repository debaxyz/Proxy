package com.example.data.parser

import android.net.Uri
import android.util.Base64
import com.example.data.model.ProxyProtocol
import com.example.data.model.ServerEntity
import org.json.JSONObject
import java.net.URLEncoder

object UriExporter {

    fun exportToUri(server: ServerEntity): String {
        val config = server.toProxyConfig()
        val encodedName = try {
            URLEncoder.encode(server.name, "UTF-8").replace("+", "%20")
        } catch (e: Exception) {
            server.name
        }

        return when (config.protocol) {
            ProxyProtocol.VLESS -> {
                val uriBuilder = Uri.Builder()
                    .scheme("vless")
                    .encodedAuthority("${config.uuid}@${config.serverAddress}:${config.serverPort}")
                    .appendQueryParameter("type", config.network)
                    .appendQueryParameter("security", config.security)
                    .appendQueryParameter("path", config.path)
                    .appendQueryParameter("sni", config.sni)
                    .appendQueryParameter("flow", config.flow)
                    .appendQueryParameter("fp", config.fingerprint)

                if (config.security == "reality") {
                    uriBuilder.appendQueryParameter("pbk", config.publicKey)
                    uriBuilder.appendQueryParameter("sid", config.shortId)
                    uriBuilder.appendQueryParameter("spx", config.spiderX)
                }
                if (config.alpn.isNotBlank()) {
                    uriBuilder.appendQueryParameter("alpn", config.alpn)
                }
                if (config.host.isNotBlank()) {
                    uriBuilder.appendQueryParameter("host", config.host)
                }

                "${uriBuilder.build()}#$encodedName"
            }

            ProxyProtocol.VMESS -> {
                val json = JSONObject().apply {
                    put("v", "2")
                    put("ps", server.name)
                    put("add", config.serverAddress)
                    put("port", config.serverPort)
                    put("id", config.uuid)
                    put("aid", config.alterId)
                    put("net", config.network)
                    put("type", "none")
                    put("host", config.host)
                    put("path", config.path)
                    put("tls", if (config.security == "tls") "tls" else "")
                    put("sni", config.sni)
                    put("alpn", config.alpn)
                    put("fp", config.fingerprint)
                }
                val base64 = Base64.encodeToString(json.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                "vmess://$base64"
            }

            ProxyProtocol.TROJAN -> {
                val uriBuilder = Uri.Builder()
                    .scheme("trojan")
                    .encodedAuthority("${config.password}@${config.serverAddress}:${config.serverPort}")
                    .appendQueryParameter("security", config.security)
                    .appendQueryParameter("sni", config.sni)
                    .appendQueryParameter("type", config.network)
                    .appendQueryParameter("path", config.path)

                if (config.alpn.isNotBlank()) {
                    uriBuilder.appendQueryParameter("alpn", config.alpn)
                }
                if (config.allowInsecure) {
                    uriBuilder.appendQueryParameter("allowInsecure", "1")
                }

                "${uriBuilder.build()}#$encodedName"
            }

            ProxyProtocol.SHADOWSOCKS -> {
                val userPass = "${config.method}:${config.password}"
                val encodedUserPass = Base64.encodeToString(userPass.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                "ss://$encodedUserPass@${config.serverAddress}:${config.serverPort}#$encodedName"
            }

            ProxyProtocol.WIREGUARD -> {
                """
                [Interface]
                PrivateKey = ${config.wgPrivateKey}
                Address = ${config.wgAddress}
                DNS = 1.1.1.1
                MTU = ${config.wgMtu}

                [Peer]
                PublicKey = ${config.wgPublicKey}
                Endpoint = ${config.serverAddress}:${config.serverPort}
                AllowedIPs = 0.0.0.0/0, ::/0
                """.trimIndent()
            }

            else -> config.toJson()
        }
    }

    fun exportToJson(server: ServerEntity): String {
        val root = JSONObject()
        root.put("name", server.name)
        root.put("protocol", server.protocol)
        root.put("config", JSONObject(server.configJson))
        return root.toString(2)
    }
}
