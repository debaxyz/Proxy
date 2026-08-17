package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NexusApplication
import com.example.auth.RemainingTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AuthUiState(
    val activationKeyInput: String = "",
    val customApiUrl: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val remainingTime: RemainingTime = RemainingTime(0, 0, 0, 0, true),
    val userTier: String = "Pro",
    val isKeyVisible: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexusApplication
    private val authManager = app.authManager
    private val secureStorage = app.secureStorage

    private val _uiState = MutableStateFlow(
        AuthUiState(
            activationKeyInput = secureStorage.getActivationKey(),
            customApiUrl = secureStorage.getAuthApiUrl(),
            isAuthenticated = authManager.isAuthenticated(),
            remainingTime = authManager.getRemainingTime(),
            userTier = authManager.getUserTier()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        startCountdownTimer()
    }

    private fun startCountdownTimer() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val remaining = authManager.getRemainingTime()
                val isAuth = authManager.isAuthenticated()
                _uiState.value = _uiState.value.copy(
                    remainingTime = remaining,
                    isAuthenticated = isAuth,
                    userTier = authManager.getUserTier()
                )
            }
        }
    }

    fun updateKeyInput(key: String) {
        _uiState.value = _uiState.value.copy(activationKeyInput = key, errorMessage = null)
    }

    fun updateCustomApiUrl(url: String) {
        _uiState.value = _uiState.value.copy(customApiUrl = url)
    }

    fun toggleKeyVisibility() {
        _uiState.value = _uiState.value.copy(isKeyVisible = !_uiState.value.isKeyVisible)
    }

    fun activate() {
        val key = _uiState.value.activationKeyInput.trim()
        if (key.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please enter an activation key.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            val result = authManager.authenticate(key, _uiState.value.customApiUrl)
            result.onSuccess { response ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    successMessage = response.message ?: "Key activated successfully!",
                    remainingTime = authManager.getRemainingTime(),
                    userTier = response.tier ?: "Pro"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.localizedMessage ?: "Failed to activate key"
                )
            }
        }
    }

    fun logout() {
        authManager.clearAuthentication()
        _uiState.value = _uiState.value.copy(
            isAuthenticated = false,
            activationKeyInput = "",
            remainingTime = RemainingTime(0, 0, 0, 0, true)
        )
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
