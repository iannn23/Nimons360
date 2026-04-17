/**
 * Mengelola koneksi real-time ke server
 * - connect
 * - send lokasi
 * - receive update
 */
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