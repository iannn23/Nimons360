package com.nimons360.app.ui.map.model

data class MemberUIState(
    val userId: Int,
    val fullName: String,
    val email: String,
    val latitude: Double,
    val longitude: Double,
    val rotation: Float,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val internetStatus: String,
    val lastSeen: Long = System.currentTimeMillis()
) {
    val isOnline: Boolean get() = System.currentTimeMillis() - lastSeen < 5000
}
