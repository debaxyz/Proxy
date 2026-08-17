package com.example

import android.app.Application
import com.example.auth.AuthManager
import com.example.data.database.AppDatabase
import com.example.data.repository.RoutingRepository
import com.example.data.repository.ServerRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.SubscriptionRepository
import com.example.domain.PingManager
import com.example.security.SecureStorage
import com.example.service.CoreAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class NexusApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val secureStorage by lazy { SecureStorage(this) }
    val authManager by lazy { AuthManager(this, secureStorage) }

    val serverRepository by lazy { ServerRepository(database.serverDao(), database.serverGroupDao()) }
    val subscriptionRepository by lazy { SubscriptionRepository(database.subscriptionDao(), database.serverDao()) }
    val settingsRepository by lazy { SettingsRepository(database.settingsDao()) }
    val routingRepository by lazy { RoutingRepository(database.routingRuleDao()) }

    val pingManager by lazy { PingManager(serverRepository, CoreAdapter()) }

    override fun onCreate() {
        super.onCreate()
    }
}
