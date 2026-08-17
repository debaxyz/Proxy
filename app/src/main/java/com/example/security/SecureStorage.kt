package com.example.security

import android.content.Context
import android.content.SharedPreferences

class SecureStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "nexus_secure_vault"
        private const val KEY_ACTIVATION_KEY = "sec_act_key"
        private const val KEY_AUTH_TOKEN = "sec_auth_token"
        private const val KEY_EXPIRES_AT = "sec_expires_at"
        private const val KEY_AUTH_SERVER_URL = "sec_auth_api_url"
        private const val KEY_CONFIG_PAYLOAD = "sec_config_payload"
        private const val KEY_USER_TIER = "sec_user_tier"

        const val DEFAULT_AUTH_URL = "https://api.nexusproxy.io/v1"
    }

    fun saveActivation(
        key: String,
        token: String = "",
        expiresAt: Long,
        configJson: String = "",
        tier: String = "Pro"
    ) {
        val encKey = KeystoreCrypto.encrypt(key)
        val encToken = KeystoreCrypto.encrypt(token)
        val encConfig = KeystoreCrypto.encrypt(configJson)
        val encTier = KeystoreCrypto.encrypt(tier)

        prefs.edit()
            .putString(KEY_ACTIVATION_KEY, encKey)
            .putString(KEY_AUTH_TOKEN, encToken)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .putString(KEY_CONFIG_PAYLOAD, encConfig)
            .putString(KEY_USER_TIER, encTier)
            .apply()
    }

    fun getActivationKey(): String {
        val enc = prefs.getString(KEY_ACTIVATION_KEY, null) ?: return ""
        return KeystoreCrypto.decrypt(enc)
    }

    fun getAuthToken(): String {
        val enc = prefs.getString(KEY_AUTH_TOKEN, null) ?: return ""
        return KeystoreCrypto.decrypt(enc)
    }

    fun getExpiresAt(): Long {
        return prefs.getLong(KEY_EXPIRES_AT, 0L)
    }

    fun getConfigPayload(): String {
        val enc = prefs.getString(KEY_CONFIG_PAYLOAD, null) ?: return ""
        return KeystoreCrypto.decrypt(enc)
    }

    fun getUserTier(): String {
        val enc = prefs.getString(KEY_USER_TIER, null) ?: return "Standard"
        val tier = KeystoreCrypto.decrypt(enc)
        return tier.ifEmpty { "Standard" }
    }

    fun getAuthApiUrl(): String {
        return prefs.getString(KEY_AUTH_SERVER_URL, DEFAULT_AUTH_URL) ?: DEFAULT_AUTH_URL
    }

    fun setAuthApiUrl(url: String) {
        prefs.edit().putString(KEY_AUTH_SERVER_URL, url.trim()).apply()
    }

    fun clearActivation() {
        prefs.edit()
            .remove(KEY_ACTIVATION_KEY)
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_EXPIRES_AT)
            .remove(KEY_CONFIG_PAYLOAD)
            .remove(KEY_USER_TIER)
            .apply()
    }

    fun isActivated(): Boolean {
        val key = getActivationKey()
        val expiresAt = getExpiresAt()
        return key.isNotEmpty() && (expiresAt == -1L || expiresAt > System.currentTimeMillis())
    }
}
