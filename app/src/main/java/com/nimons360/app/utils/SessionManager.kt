import com.nimons360.app.utils.Constants

/**
 * Mengelola session user:
 * - Simpan token JWT
 * - Ambil token
 * - Clear session (logout)
 */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("TOKEN", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("TOKEN", null)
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
}