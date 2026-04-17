package com.nimons360.app.ui.map

import WebSocketManager

/**
 * Mengelola data lokasi real-time
 */
class MapViewModel : ViewModel() {

    private val ws = WebSocketManager()

    fun startTracking() {
        ws.connect()
    }
}