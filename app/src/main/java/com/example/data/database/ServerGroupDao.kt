package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ServerGroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerGroupDao {
    @Query("SELECT * FROM server_groups ORDER BY orderIndex ASC, id ASC")
    fun getAllGroups(): Flow<List<ServerGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: ServerGroupEntity): Long

    @Update
    suspend fun updateGroup(group: ServerGroupEntity)

    @Delete
    suspend fun deleteGroup(group: ServerGroupEntity)

    @Query("DELETE FROM server_groups WHERE id = :id")
    suspend fun deleteGroupById(id: Long)
}
