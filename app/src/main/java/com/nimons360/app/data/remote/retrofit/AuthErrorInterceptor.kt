package com.nimons360.app.data.remote.retrofit

import android.content.Intent
import com.nimons360.app.MyApplication
import com.nimons360.app.ui.auth.LoginActivity
import okhttp3.Interceptor
import okhttp3.Response

class AuthErrorInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        
        // Sesuai spesifikasi: Token expired jika status code 409
        if (response.code == 409) {
            MyApplication.sessionManager.clearSession()
            val intent = Intent(MyApplication.sessionManager.context, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            MyApplication.sessionManager.context.startActivity(intent)
        }
        
        return response
    }
}
