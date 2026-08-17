package com.example.data.parser

import android.net.Uri
import android.util.Base64
import com.example.data.model.ProxyConfig
import com.example.data.model.ProxyProtocol
import com.example.data.model.ServerEntity
import org.json.JSONObject
import java.net.URLDecoder

object UriParser {

    fun parse(rawUri: String): ServerEntity? {
        val trimmed = rawUri.trim()
        if (trimmed.isEmpty()) return null

        return try {
            when {
                trimmed.startsWith("vless://", ignoreCase = true) -> parseVless(trimmed)
                trimmed.startsWith("vmess://", ignoreCase = true) -> parseVmess(trimmed)
                trimmed.startsWith("trojan://", ignoreCase = true) -> parseTrojan(trimmed)
                trimmed.startsWith("ss://", ignoreCase = true) -> parseShadowsocks(trimmed)
                trimmed.startsWith("wireguard://", ignoreCase = true) || trimmed.contains("[Interface]") -> parseWireguard(trimmed)
                trimmed.startsWith("{") && trimmed.endsWith("}") -> parseJsonConfig(trimmed)
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun parseSubscriptionContent(content: String): List<ServerEntity> {
        val servers = mutableListOf<ServerEntity>()
        if (content.isBlank()) return servers

        // Try decoding base64 if it's not starting with protocol scheme
        val decoded = try {
            val cleanContent = content.replace("\r", "").replace("\n", "").trim()
            val bytes = Base64.decode(cleanContent, Base64.DEFAULT)
            String(bytes, Charsets.UTF_8)
        } catch (e: Exception) {
            content
        }

        val lines = decoded.split("\n", "\r\n")
        for (line in lines) {
            val server = parse(line)
            if (server != null) {
                servers.add(server)
            }
        }
        return servers
    }

    private fun parseVless(uriStr: String): ServerEntity {
        val uri = Uri.parse(uriStr)
        val userInfo = uri.userInfo ?: ""
        val host = uri.host ?: ""
        val port = if (uri.port != -1) uri.port else 443
        val rawFragment = uri.fragment ?: ""
        val name = try {
            URLDecoder.decode(rawFragment, "UTF-8")
        } catch (e: Exception) {
            rawFragment
        }.ifEmpty { "VLESS Node ($host:$port)" }

        val type = uri.getQueryParameter("type") ?: "tcp"
        val security = uri.getQueryParameter("security") ?: "none"
        val path = uri.getQueryParameter("path") ?: "/"
        val sni = uri.getQueryParameter("sni") ?: ""
        val flow = uri.getQueryParameter("flow") ?: ""
        val pbk = uri.getQueryParameter("pbk") ?: ""
        val sid = uri.getQueryParameter("sid") ?: ""
        val fp = uri.getQueryParameter("fp") ?: "chrome"
        val alpn = uri.getQueryParameter("alpn") ?: ""
        val hostParam = uri.getQueryParameter("host") ?: ""
        val serviceName = uri.getQueryParameter("serviceName") ?: ""

        val config = ProxyConfig(
            protocol = ProxyProtocol.VLESS,
            serverAddress = host,
            serverPort = port,
            uuid = userInfo,
            network = type,
            security = security,
            path = path,
            sni = sni,
            flow = flow,
            publicKey = pbk,
            shortId = sid,
            fingerprint = fp,
            alpn = alpn,
            host = hostParam,
            serviceName = serviceName
        )

        return ServerEntity(
            name = name,
            address = host,
            port = port,
            protocol = ProxyProtocol.VLESS.name,
            configJson = config.toJson()
        )
    }

    private fun parseVmess(uriStr: String): ServerEntity {
        val rawBase64 = uriStr.removePrefix("vmess://").removePrefix("VMESS://").trim()
        val decodedJson = try {
            String(Base64.decode(rawBase64, Base64.DEFAULT), Charsets.UTF_8)
        } catch (e: Exception) {
            rawBase64
        }

        val json = JSONObject(decodedJson)
        val name = json.optString("ps", "VMess Node").ifEmpty { "VMess Node" }
        val add = json.optString("add", "")
        val port = json.optInt("port", 443)
        val id = json.optString("id", "")
        val aid = json.optInt("aid", 0)
        val net = json.optString("net", "tcp")
        val path = json.optString("path", "/")
        val host = json.optString("host", "")
        val tls = json.optString("tls", "")
        val sni = json.optString("sni", host)
        val alpn = json.optString("alpn", "")
        val fp = json.optString("fp", "")

        val config = ProxyConfig(
            protocol = ProxyProtocol.VMESS,
            serverAddress = add,
            serverPort = port,
            uuid = id,
            alterId = aid,
            network = net,
            path = path,
            host = host,
            security = if (tls.equals("tls", true)) "tls" else "none",
            sni = sni,
            alpn = alpn,
            fingerprint = fp
        )

        return ServerEntity(
            name = name,
            address = add,
            port = port,
            protocol = ProxyProtocol.VMESS.name,
            configJson = config.toJson()
        )
    }

    private fun parseTrojan(uriStr: String): ServerEntity {
        val uri = Uri.parse(uriStr)
        val password = uri.userInfo ?: ""
        val host = uri.host ?: ""
        val port = if (uri.port != -1) uri.port else 443
        val rawFragment = uri.fragment ?: ""
        val name = try {
            URLDecoder.decode(rawFragment, "UTF-8")
        } catch (e: Exception) {
            rawFragment
        }.ifEmpty { "Trojan Node ($host:$port)" }

        val sni = uri.getQueryParameter("sni") ?: host
        val security = uri.getQueryParameter("security") ?: "tls"
        val type = uri.getQueryParameter("type") ?: "tcp"
        val path = uri.getQueryParameter("path") ?: "/"
        val alpn = uri.getQueryParameter("alpn") ?: ""
        val allowInsecure = uri.getQueryParameter("allowInsecure")?.toBoolean() ?: false

        val config = ProxyConfig(
            protocol = ProxyProtocol.TROJAN,
            serverAddress = host,
            serverPort = port,
            password = password,
            security = security,
            sni = sni,
            network = type,
            path = path,
            alpn = alpn,
            allowInsecure = allowInsecure
        )

        return ServerEntity(
            name = name,
            address = host,
            port = port,
            protocol = ProxyProtocol.TROJAN.name,
            configJson = config.toJson()
        )
    }

    private fun parseShadowsocks(uriStr: String): ServerEntity {
        val withoutScheme = uriStr.removePrefix("ss://").removePrefix("SS://")
        val hashIdx = withoutScheme.indexOf('#')
        val mainPart = if (hashIdx != -1) withoutScheme.substring(0, hashIdx) else withoutScheme
        val fragment = if (hashIdx != -1) withoutScheme.substring(hashIdx + 1) else ""
        val name = try {
            URLDecoder.decode(fragment, "UTF-8")
        } catch (e: Exception) {
            fragment
        }.ifEmpty { "Shadowsocks Node" }

        val atIdx = mainPart.indexOf('@')
        var method = "chacha20-poly1305"
        var password = ""
        var host = ""
        var port = 8388

        if (atIdx != -1) {
            val userPart = mainPart.substring(0, atIdx)
            val serverPart = mainPart.substring(atIdx + 1)

            val decodedUser = try {
                String(Base64.decode(userPart, Base64.DEFAULT), Charsets.UTF_8)
            } catch (e: Exception) {
                userPart
            }

            val colonIdx = decodedUser.indexOf(':')
            if (colonIdx != -1) {
                method = decodedUser.substring(0, colonIdx)
                password = decodedUser.substring(colonIdx + 1)
            }

            val serverSplit = serverPart.split(":")
            if (serverSplit.isNotEmpty()) host = serverSplit[0]
            if (serverSplit.size > 1) port = serverSplit[1].toIntOrNull() ?: 8388
        } else {
            // Whole string is base64 encoded
            val decoded = try {
                String(Base64.decode(mainPart, Base64.DEFAULT), Charsets.UTF_8)
            } catch (e: Exception) {
                ""
            }
            if (decoded.isNotEmpty() && decoded.contains("@")) {
                val subAt = decoded.indexOf('@')
                val userPart = decoded.substring(0, subAt)
                val serverPart = decoded.substring(subAt + 1)
                val colonIdx = userPart.indexOf(':')
                if (colonIdx != -1) {
                    method = userPart.substring(0, colonIdx)
                    password = userPart.substring(colonIdx + 1)
                }
                val serverSplit = serverPart.split(":")
                if (serverSplit.isNotEmpty()) host = serverSplit[0]
                if (serverSplit.size > 1) port = serverSplit[1].toIntOrNull() ?: 8388
            }
        }

        val config = ProxyConfig(
            protocol = ProxyProtocol.SHADOWSOCKS,
            serverAddress = host,
            serverPort = port,
            method = method,
            password = password
        )

        return ServerEntity(
            name = name,
            address = host,
            port = port,
            protocol = ProxyProtocol.SHADOWSOCKS.name,
            configJson = config.toJson()
        )
    }

    private fun parseWireguard(content: String): ServerEntity {
        var privateKey = ""
        var address = "10.0.0.2/32"
        var publicKey = ""
        var endpoint = ""
        var port = 51820

        val lines = content.lines()
        for (line in lines) {
            val trimmed = line.trim()
            when {
                trimmed.startsWith("PrivateKey", true) -> privateKey = trimmed.substringAfter("=").trim()
                trimmed.startsWith("Address", true) -> address = trimmed.substringAfter("=").trim()
                trimmed.startsWith("PublicKey", true) -> publicKey = trimmed.substringAfter("=").trim()
                trimmed.startsWith("Endpoint", true) -> {
                    val ep = trimmed.substringAfter("=").trim()
                    val parts = ep.split(":")
                    if (parts.isNotEmpty()) endpoint = parts[0]
                    if (parts.size > 1) port = parts[1].toIntOrNull() ?: 51820
                }
            }
        }

        val config = ProxyConfig(
            protocol = ProxyProtocol.WIREGUARD,
            serverAddress = endpoint,
            serverPort = port,
            wgPrivateKey = privateKey,
            wgPublicKey = publicKey,
            wgAddress = address
        )

        return ServerEntity(
            name = "WireGuard ($endpoint:$port)",
            address = endpoint,
            port = port,
            protocol = ProxyProtocol.WIREGUARD.name,
            configJson = config.toJson()
        )
    }

    private fun parseJsonConfig(jsonStr: String): ServerEntity {
        val json = JSONObject(jsonStr)
        val name = json.optString("name", "Custom Server Config")
        val config = ProxyConfig.fromJson(jsonStr)
        return ServerEntity(
            name = name,
            address = config.serverAddress.ifEmpty { "127.0.0.1" },
            port = config.serverPort,
            protocol = config.protocol.name,
            configJson = config.toJson()
        )
    }
}
