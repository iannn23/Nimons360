package com.nimons360.app.data.websocket

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.nimons360.app.data.websocket.dto.MemberPresencePayload
import com.nimons360.app.data.websocket.dto.WebSocketMessage
import okhttp3.*
import java.util.concurrent.TimeUnit

class WebSocketManager(
    private val gson: Gson,
    private val tokenProvider: () -> String?
) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var onMemberUpdate: ((MemberPresencePayload) -> Unit)? = null

    fun connect(url: String, onMemberUpdate: (MemberPresencePayload) -> Unit) {
        this.onMemberUpdate = onMemberUpdate
        val token = tokenProvider() ?: return
        
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $token")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("WebSocketManager", "WebSocket Opened")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("WebSocketManager", "Received: $text")
                try {
                    val jsonObject = gson.fromJson(text, JsonObject::class.java)
                    val type = jsonObject.get("type")?.asString

                    if (type == "member_presence_updated") {
                        val payload = jsonObject.get("payload")?.asJsonObject
                        if (payload != null) {
                            val memberPresence = gson.fromJson(payload, MemberPresencePayload::class.java)
                            onMemberUpdate(memberPresence)
                        }
                    } else if (type == "pong") {
                        Log.d("WebSocketManager", "Received PONG")
                    }
                } catch (e: Exception) {
                    Log.e("WebSocketManager", "Error parsing message: ${e.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("WebSocketManager", "WebSocket Failure: ${t.message}")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("WebSocketManager", "WebSocket Closed: $reason")
            }
        })
    }

    fun sendMessage(message: Any) {
        val json = gson.toJson(message)
        webSocket?.send(json)
    }

    fun disconnect() {
        webSocket?.close(1000, "User logout/Closing")
        webSocket = null
    }
}
