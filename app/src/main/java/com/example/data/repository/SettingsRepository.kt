package com.example.data.repository

import com.example.data.database.SettingsDao
import com.example.data.model.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val settingsDao: SettingsDao
) {
    val allSettings: Flow<List<SettingsEntity>> = settingsDao.getAllSettings()

    fun getSetting(key: String, defaultValue: String = ""): Flow<String> {
        return settingsDao.getSettingFlow(key).map { it ?: defaultValue }
    }

    suspend fun getSettingDirect(key: String, defaultValue: String = ""): String {
        return settingsDao.getSetting(key) ?: defaultValue
    }

    suspend fun setSetting(key: String, value: String) {
        settingsDao.setSetting(SettingsEntity(key, value))
    }

    suspend fun setBoolean(key: String, value: Boolean) {
        settingsDao.setSetting(SettingsEntity(key, value.toString()))
    }

    suspend fun getBoolean(key: String, default: Boolean = false): Boolean {
        val str = settingsDao.getSetting(key) ?: return default
        return str.toBooleanStrictOrNull() ?: default
    }
}
