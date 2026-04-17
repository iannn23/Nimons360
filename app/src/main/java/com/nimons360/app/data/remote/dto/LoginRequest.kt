/**
 * Data yang dikirim ke backend saat login
 */
data class LoginRequest(
    val email: String,
    val password: String
)