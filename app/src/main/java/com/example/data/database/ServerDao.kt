package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ServerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {
    @Query("SELECT * FROM servers ORDER BY favorite DESC, updatedAt DESC")
    fun getAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE groupId = :groupId ORDER BY favorite DESC, updatedAt DESC")
    fun getServersByGroup(groupId: Long): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE subscriptionId = :subscriptionId")
    fun getServersBySubscription(subscriptionId: Long): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE id = :id")
    suspend fun getServerById(id: Long): ServerEntity?

    @Query("SELECT * FROM servers WHERE favorite = 1")
    fun getFavoriteServers(): Flow<List<ServerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: ServerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<ServerEntity>): List<Long>

    @Update
    suspend fun updateServer(server: ServerEntity)

    @Query("UPDATE servers SET lastPing = :ping WHERE id = :id")
    suspend fun updatePing(id: Long, ping: Int)

    @Query("UPDATE servers SET favorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, favorite: Boolean)

    @Delete
    suspend fun deleteServer(server: ServerEntity)

    @Query("DELETE FROM servers WHERE id = :id")
    suspend fun deleteServerById(id: Long)

    @Query("DELETE FROM servers WHERE subscriptionId = :subscriptionId")
    suspend fun deleteServersBySubscription(subscriptionId: Long)

    @Query("DELETE FROM servers")
    suspend fun deleteAllServers()
}
