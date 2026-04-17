import com.nimons360.app.data.remote.dto.LoginResponse

/**
 * Semua endpoint backend didefinisikan di sini
 */
interface ApiService {

    // AUTH
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // PROFILE
    @GET("profile/me")
    suspend fun getProfile(): ProfileResponse

    // FAMILY
    @GET("family")
    suspend fun getFamilies(): List<FamilyResponse>
}