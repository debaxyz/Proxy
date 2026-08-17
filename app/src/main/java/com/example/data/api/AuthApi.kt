package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class AuthRequest(
    @Json(name = "key") val key: String,
    @Json(name = "deviceId") val deviceId: String = "",
    @Json(name = "appVersion") val appVersion: String = "2.0.14"
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "token") val token: String? = null,
    @Json(name = "expiresAt") val expiresAt: Long? = null,
    @Json(name = "tier") val tier: String? = "Pro",
    @Json(name = "message") val message: String? = null,
    @Json(name = "servers") val servers: List<Map<String, Any>>? = null
)

@JsonClass(generateAdapter = true)
data class AuthRefreshRequest(
    @Json(name = "token") val token: String,
    @Json(name = "key") val key: String
)

@JsonClass(generateAdapter = true)
data class AuthStatusResponse(
    @Json(name = "valid") val valid: Boolean,
    @Json(name = "expiresAt") val expiresAt: Long,
    @Json(name = "status") val status: String
)

interface AuthApi {
    @POST("auth/validate")
    suspend fun validateKey(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshAuth(@Body request: AuthRefreshRequest): Response<AuthResponse>

    @GET("auth/status")
    suspend fun getStatus(@Header("Authorization") token: String): Response<AuthStatusResponse>
}

interface SubscriptionApi {
    @GET
    suspend fun fetchSubscription(
        @Url url: String,
        @Header("User-Agent") userAgent: String = "NexusProxy/2.0.14 v2ray/5.4.1"
    ): Response<ResponseBody>
}
