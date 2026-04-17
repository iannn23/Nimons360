package com.nimons360.app.ui.map

import androidx.lifecycle.ViewModel
import com.nimons360.app.data.websocket.WebSocketManager

/**
 * Mengelola data lokasi real-time
 */
class MapViewModel : ViewModel() {

    private val ws = WebSocketManager()

    fun startTracking() {
        ws.connect()
    }
}