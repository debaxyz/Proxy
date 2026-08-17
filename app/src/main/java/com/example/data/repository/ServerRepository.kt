package com.example.data.repository

import com.example.data.database.ServerDao
import com.example.data.database.ServerGroupDao
import com.example.data.model.ServerEntity
import com.example.data.model.ServerGroupEntity
import kotlinx.coroutines.flow.Flow

class ServerRepository(
    private val serverDao: ServerDao,
    private val serverGroupDao: ServerGroupDao
) {
    val allServers: Flow<List<ServerEntity>> = serverDao.getAllServers()
    val allGroups: Flow<List<ServerGroupEntity>> = serverGroupDao.getAllGroups()
    val favoriteServers: Flow<List<ServerEntity>> = serverDao.getFavoriteServers()

    fun getServersByGroup(groupId: Long): Flow<List<ServerEntity>> {
        return if (groupId <= 1L) serverDao.getAllServers() else serverDao.getServersByGroup(groupId)
    }

    suspend fun getServerById(id: Long): ServerEntity? = serverDao.getServerById(id)

    suspend fun insertServer(server: ServerEntity): Long = serverDao.insertServer(server)

    suspend fun insertServers(servers: List<ServerEntity>): List<Long> = serverDao.insertServers(servers)

    suspend fun updateServer(server: ServerEntity) = serverDao.updateServer(server)

    suspend fun updatePing(id: Long, ping: Int) = serverDao.updatePing(id, ping)

    suspend fun toggleFavorite(id: Long, current: Boolean) = serverDao.updateFavorite(id, !current)

    suspend fun deleteServer(server: ServerEntity) = serverDao.deleteServer(server)

    suspend fun deleteServerById(id: Long) = serverDao.deleteServerById(id)

    suspend fun duplicateServer(server: ServerEntity): Long {
        val duplicated = server.copy(
            id = 0,
            name = "${server.name} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return serverDao.insertServer(duplicated)
    }

    suspend fun insertGroup(group: ServerGroupEntity): Long = serverGroupDao.insertGroup(group)

    suspend fun deleteGroup(group: ServerGroupEntity) = serverGroupDao.deleteGroup(group)
}
