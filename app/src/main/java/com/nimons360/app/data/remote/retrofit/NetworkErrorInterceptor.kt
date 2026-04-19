package com.nimons360.app.data.remote.retrofit

import com.nimons360.app.MyApplication
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class NetworkErrorInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!MyApplication.networkMonitor.isConnected.value) {
            throw NoConnectivityException()
        }

        try {
            return chain.proceed(chain.request())
        } catch (e: Exception) {
            throw NoConnectivityException()
        }
    }
}

class NoConnectivityException : IOException() {
    override val message: String
        get() = "OFFLINE_SILENT"
}
