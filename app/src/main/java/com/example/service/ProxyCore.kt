package com.example.service

import kotlinx.coroutines.flow.Flow
import com.example.data.model.ProxyConfig

data class TrafficStats(
    val downloadSpeed: Long = 0L, // Bytes per second
    val uploadSpeed: Long = 0L,   // Bytes per second
    val totalDownload: Long = 0L, // Bytes total
    val totalUpload: Long = 0L    // Bytes total
) {
    companion object {
        fun formatSpeed(bytesPerSec: Long): String {
            val kb = bytesPerSec / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 1.0 -> String.format("%.1f MB/s", mb)
                kb >= 1.0 -> String.format("%.1f KB/s", kb)
                else -> "$bytesPerSec B/s"
            }
        }

        fun formatBytes(bytes: Long): String {
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            return when {
                gb >= 1.0 -> String.format("%.2f GB", gb)
                mb >= 1.0 -> String.format("%.1f MB", mb)
                kb >= 1.0 -> String.format("%.1f KB", kb)
                else -> "$bytes B"
            }
        }
    }
}

interface ProxyCore {
    fun initialize()
    suspend fun start(config: ProxyConfig, tunFd: Int? = null): Boolean
    suspend fun stop()
    suspend fun restart(config: ProxyConfig, tunFd: Int? = null): Boolean
    fun isRunning(): Boolean
    fun getStats(): Flow<TrafficStats>
    suspend fun testConnection(host: String, port: Int, timeoutMs: Int = 3000): Long
}
