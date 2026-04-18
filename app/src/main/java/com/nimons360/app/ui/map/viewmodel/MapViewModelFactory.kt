package com.nimons360.app.ui.map.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.nimons360.app.data.websocket.WebSocketManager
import com.nimons360.app.utils.SessionManager

class MapViewModelFactory(
    private val context: Context,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MapViewModel::class.java)) {
            val webSocketManager = WebSocketManager(Gson()) {
                sessionManager.getToken()
            }
            @Suppress("UNCHECKED_CAST")
            return MapViewModel(webSocketManager, sessionManager, context.applicationContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
