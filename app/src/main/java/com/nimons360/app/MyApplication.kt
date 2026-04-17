package com.nimons360.app

import android.app.Application
import com.nimons360.app.utils.SessionManager

class MyApplication : Application() {
    companion object {
        lateinit var sessionManager: SessionManager
    }

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
    }
}
