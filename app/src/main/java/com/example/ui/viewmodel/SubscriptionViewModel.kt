package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NexusApplication
import com.example.data.model.SubscriptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubscriptionUiState(
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val isUpdating: Boolean = false,
    val infoMessage: String? = null,
    val errorMessage: String? = null
)

class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexusApplication
    private val subRepo = app.subscriptionRepository

    private val _isUpdating = MutableStateFlow(false)
    private val _infoMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SubscriptionUiState> = combine(
        subRepo.allSubscriptions,
        _isUpdating,
        _infoMessage,
        _errorMessage
    ) { subs, updating, info, err ->
        SubscriptionUiState(
            subscriptions = subs,
            isUpdating = updating,
            infoMessage = info,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SubscriptionUiState()
    )

    fun addSubscription(name: String, url: String) {
        val cleanName = name.trim().ifEmpty { "Subscription ${System.currentTimeMillis() % 1000}" }
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://", ignoreCase = true) && !cleanUrl.startsWith("https://", ignoreCase = true)) {
            _errorMessage.value = "Subscription URL must start with http:// or https://"
            return
        }

        viewModelScope.launch {
            val sub = SubscriptionEntity(
                name = cleanName,
                url = cleanUrl,
                enabled = true,
                autoUpdate = true
            )
            val id = subRepo.insertSubscription(sub)
            _infoMessage.value = "Added subscription '$cleanName'"
            // Automatically trigger fetch
            updateSubscription(sub.copy(id = id))
        }
    }

    fun updateSubscription(subscription: SubscriptionEntity) {
        viewModelScope.launch {
            _isUpdating.value = true
            _errorMessage.value = null
            val result = subRepo.updateSubscriptionFeed(subscription)
            result.onSuccess { count ->
                _infoMessage.value = "Updated '${subscription.name}': imported $count servers"
            }.onFailure { e ->
                _errorMessage.value = "Failed to update '${subscription.name}': ${e.localizedMessage}"
            }
            _isUpdating.value = false
        }
    }

    fun updateAllSubscriptions() {
        val list = uiState.value.subscriptions
        if (list.isEmpty()) return

        viewModelScope.launch {
            _isUpdating.value = true
            var totalServers = 0
            for (sub in list) {
                if (sub.enabled) {
                    val res = subRepo.updateSubscriptionFeed(sub)
                    res.onSuccess { totalServers += it }
                }
            }
            _infoMessage.value = "Subscriptions updated: $totalServers servers active"
            _isUpdating.value = false
        }
    }

    fun deleteSubscription(subscription: SubscriptionEntity) {
        viewModelScope.launch {
            subRepo.deleteSubscription(subscription)
            _infoMessage.value = "Deleted subscription '${subscription.name}'"
        }
    }

    fun toggleSubscription(subscription: SubscriptionEntity) {
        viewModelScope.launch {
            subRepo.updateSubscription(subscription.copy(enabled = !subscription.enabled))
        }
    }

    fun clearMessages() {
        _infoMessage.value = null
        _errorMessage.value = null
    }
}
