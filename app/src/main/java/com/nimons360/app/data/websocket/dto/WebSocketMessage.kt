package com.nimons360.app.data.websocket.dto

import com.google.gson.annotations.SerializedName

data class WebSocketMessage<T>(
    @SerializedName("type") val type: String,
    @SerializedName("payload") val payload: T,
    @SerializedName("timestamp") val timestamp: String
)

data class UpdatePresencePayload(
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("rotation") val rotation: Float,
    @SerializedName("batteryLevel") val batteryLevel: Int,
    @SerializedName("isCharging") val isCharging: Boolean,
    @SerializedName("internetStatus") val internetStatus: String,
    @SerializedName("metadata") val metadata: Map<String, Any> = emptyMap()
)

data class MemberPresencePayload(
    @SerializedName("userId") val userId: Int,
    @SerializedName("email") val email: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("rotation") val rotation: Float,
    @SerializedName("batteryLevel") val batteryLevel: Int,
    @SerializedName("isCharging") val isCharging: Boolean,
    @SerializedName("internetStatus") val internetStatus: String,
    @SerializedName("metadata") val metadata: Map<String, Any> = emptyMap()
)
