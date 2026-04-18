package com.nimons360.app.utils

import android.content.Context
import com.nimons360.app.utils.Constants

/**
 * Mengelola session user:
 * - Simpan token JWT
 * - Ambil token
 * - Clear session (logout)
 */
class SessionManager(val context: Context) {

    private val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString(Constants.KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(Constants.KEY_TOKEN, null)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun saveUser(name: String, email: String) {
        prefs.edit()
            .putString("NAME", name)
            .putString("EMAIL", email)
            .apply()
    }

    fun getName(): String = prefs.getString("NAME", "") ?: ""
    fun getEmail(): String = prefs.getString("EMAIL", "") ?: ""
}