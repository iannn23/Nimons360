package com.nimons360.app

import android.app.Application
import androidx.room.Room
import com.nimons360.app.data.local.db.AppDatabase
import com.nimons360.app.data.remote.api.ApiService
import com.nimons360.app.data.remote.retrofit.RetrofitClient
import com.nimons360.app.data.repository.AuthRepository
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.data.repository.ProfileRepository
import com.nimons360.app.utils.NetworkMonitor
import com.nimons360.app.utils.SessionManager

class MyApplication : Application() {
    companion object {
        lateinit var sessionManager: SessionManager
        lateinit var database: AppDatabase
        lateinit var familyRepository: FamilyRepository
        lateinit var authRepository: AuthRepository
        lateinit var profileRepository: ProfileRepository
        lateinit var networkMonitor: NetworkMonitor
    }

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        networkMonitor = NetworkMonitor(this)
        database = Room.databaseBuilder(this, AppDatabase::class.java, "nimons.db")
            .fallbackToDestructiveMigration()
            .build()

        val apiService = RetrofitClient.api
        familyRepository = FamilyRepository(apiService, database.familyDao())
        authRepository = AuthRepository(apiService)
        profileRepository = ProfileRepository(apiService)
    }
}
