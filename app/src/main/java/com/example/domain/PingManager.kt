package com.example.domain

import com.example.data.model.ServerEntity
import com.example.data.repository.ServerRepository
import com.example.service.ProxyCore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PingManager(
    private val serverRepository: ServerRepository,
    private val proxyCore: ProxyCore
) {
    private val _isTestingFlow = MutableStateFlow(false)
    val isTestingFlow: StateFlow<Boolean> = _isTestingFlow.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    fun testServerPing(server: ServerEntity, onResult: ((Int) -> Unit)? = null) {
        scope.launch {
            val ping = proxyCore.testConnection(server.address, server.port, 3000).toInt()
            serverRepository.updatePing(server.id, ping)
            onResult?.invoke(ping)
        }
    }

    suspend fun testAllServers(servers: List<ServerEntity>) = withContext(Dispatchers.IO) {
        if (servers.isEmpty()) return@withContext
        _isTestingFlow.value = true

        try {
            val jobs = servers.map { server ->
                async {
                    val ping = proxyCore.testConnection(server.address, server.port, 2500).toInt()
                    serverRepository.updatePing(server.id, ping)
                }
            }
            jobs.awaitAll()
        } finally {
            _isTestingFlow.value = false
        }
    }
}
