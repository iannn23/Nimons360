package com.nimons360.app.ui.map.viewmodel

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimons360.app.data.websocket.WebSocketManager
import com.nimons360.app.data.websocket.dto.UpdatePresencePayload
import com.nimons360.app.data.websocket.dto.WebSocketMessage
import com.nimons360.app.ui.map.model.MemberUIState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MapViewModel(
    private val webSocketManager: WebSocketManager,
    private val sessionManager: com.nimons360.app.utils.SessionManager,
    private val context: Context
) : ViewModel(), SensorEventListener {

    private val _members = MutableLiveData<Map<Int, MemberUIState>>(emptyMap())
    val members: LiveData<Map<Int, MemberUIState>> = _members

    private var currentRotation = 0f
    private var lastLat = 0.0
    private var lastLng = 0.0
    
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var updateJob: Job? = null

    init {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun connectWebSocket() {
        Log.d("MapViewModel", "Connecting to WebSocket...")
        webSocketManager.connect("wss://mad.labpro.hmif.dev/ws/live") { payload ->
            Log.d("MapViewModel", "Received update for: ${payload.fullName} (ID: ${payload.userId}) at ${payload.latitude}, ${payload.longitude}")
            
            // Filter out current user to avoid marker duplication with myLocationOverlay
            if (payload.email == sessionManager.getEmail()) {
                Log.d("MapViewModel", "Ignoring update for self")
                return@connect
            }

            val currentMap = _members.value?.toMutableMap() ?: mutableMapOf()
            currentMap[payload.userId] = MemberUIState(
                userId = payload.userId,
                fullName = payload.fullName,
                email = payload.email,
                latitude = payload.latitude,
                longitude = payload.longitude,
                rotation = payload.rotation,
                batteryLevel = payload.batteryLevel,
                isCharging = payload.isCharging,
                internetStatus = payload.internetStatus,
                lastSeen = System.currentTimeMillis()
            )
            _members.postValue(currentMap)
        }
        startUpdatingPresence()
    }

    fun onLocationUpdate(lat: Double, lng: Double) {
        lastLat = lat
        lastLng = lng
    }

    private fun startUpdatingPresence() {
        updateJob = viewModelScope.launch {
            while (true) {
                try {
                    sendPresenceUpdate()
                    cleanupOfflineMembers()
                } catch (e: Exception) {
                    Log.e("MapViewModel", "Error in presence update loop: ${e.message}")
                }
                delay(1000)
            }
        }
    }

    private fun sendPresenceUpdate() {
        val token = sessionManager.getToken()
        if (lastLat == 0.0 || token == null) {
            Log.d("MapViewModel", "Skipping presence update: lat=$lastLat, hasToken=${token != null}")
            return
        }

        val batteryStatus = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (scale > 0) (level * 100 / scale.toFloat()).toInt() else -1
        val isCharging = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING

        val payload = UpdatePresencePayload(
            name = sessionManager.getName(),
            latitude = lastLat,
            longitude = lastLng,
            rotation = currentRotation,
            batteryLevel = batteryPct,
            isCharging = isCharging,
            internetStatus = "wifi",
            metadata = emptyMap()
        )

        val message = WebSocketMessage(
            type = "update_presence",
            payload = payload,
            timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        )

        Log.d("MapViewModel", "Sending presence update for ${sessionManager.getName()}: $payload")
        webSocketManager.sendMessage(message)
    }

    private fun cleanupOfflineMembers() {
        val currentMap = _members.value ?: return
        val now = System.currentTimeMillis()
        // Spec: If user info not updated in 5 seconds, consider offline
        val filteredMap = currentMap.filter { now - it.value.lastSeen < 5000 }
        if (filteredMap.size != currentMap.size) {
            _members.postValue(filteredMap)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)
            currentRotation = Math.toDegrees(orientation[0].toDouble()).toFloat()
            if (currentRotation < 0) currentRotation += 360
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCleared() {
        super.onCleared()
        updateJob?.cancel()
        sensorManager.unregisterListener(this)
        webSocketManager.disconnect()
        Log.d("MapViewModel", "ViewModel cleared, WebSocket disconnected")
    }
}
