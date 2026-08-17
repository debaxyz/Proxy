package com.example.data.repository

import com.example.data.api.ApiClient
import com.example.data.database.ServerDao
import com.example.data.database.SubscriptionDao
import com.example.data.model.SubscriptionEntity
import com.example.data.parser.UriParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SubscriptionRepository(
    private val subscriptionDao: SubscriptionDao,
    private val serverDao: ServerDao
) {
    val allSubscriptions: Flow<List<SubscriptionEntity>> = subscriptionDao.getAllSubscriptions()

    suspend fun insertSubscription(subscription: SubscriptionEntity): Long =
        subscriptionDao.insertSubscription(subscription)

    suspend fun updateSubscription(subscription: SubscriptionEntity) =
        subscriptionDao.updateSubscription(subscription)

    suspend fun deleteSubscription(subscription: SubscriptionEntity) {
        serverDao.deleteServersBySubscription(subscription.id)
        subscriptionDao.deleteSubscription(subscription)
    }

    suspend fun updateSubscriptionFeed(subscription: SubscriptionEntity): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.subscriptionApi.fetchSubscription(subscription.url)
            if (!response.isSuccessful || response.body() == null) {
                val errorMsg = "HTTP Error ${response.code()}: ${response.message()}"
                subscriptionDao.updateSubscription(subscription.copy(lastError = errorMsg))
                return@withContext Result.failure(Exception(errorMsg))
            }

            val bodyString = response.body()?.string() ?: ""
            val parsedServers = UriParser.parseSubscriptionContent(bodyString)
            if (parsedServers.isEmpty()) {
                val errorMsg = "No valid proxy servers found in subscription response."
                subscriptionDao.updateSubscription(subscription.copy(lastError = errorMsg))
                return@withContext Result.failure(Exception(errorMsg))
            }

            // Remove previous servers associated with this subscription
            serverDao.deleteServersBySubscription(subscription.id)

            // Insert new servers mapped to this subscription
            val serversToInsert = parsedServers.map {
                it.copy(subscriptionId = subscription.id)
            }
            serverDao.insertServers(serversToInsert)

            val updatedSub = subscription.copy(
                lastUpdated = System.currentTimeMillis(),
                serverCount = serversToInsert.size,
                lastError = ""
            )
            subscriptionDao.updateSubscription(updatedSub)

            Result.success(serversToInsert.size)
        } catch (e: Exception) {
            val errorMsg = e.localizedMessage ?: "Failed to connect to subscription server"
            subscriptionDao.updateSubscription(subscription.copy(lastError = errorMsg))
            Result.failure(e)
        }
    }
}
