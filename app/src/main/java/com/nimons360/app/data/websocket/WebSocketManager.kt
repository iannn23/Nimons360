package com.nimons360.app.data.websocket

import okhttp3.WebSocket

class WebSocketManager {

    private var webSocket: WebSocket? = null

    fun connect() {
        // TODO: connect ke WS_URL
    }

    fun sendLocation(lat: Double, lng: Double) {
        // TODO: kirim data lokasi ke server
    }

    fun disconnect() {
        webSocket?.close(1000, null)
    }
}