package com.nimons360.app.data.remote.retrofit

import com.nimons360.app.utils.Constants

/**
 * Konfigurasi Retrofit:
 * - Base URL
 * - Logging
 * - Interceptor (token)
 */
object RetrofitClient {

    val api: ApiService by lazy {

        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val request = chain.request()
                // TODO: tambahkan token nanti
                chain.proceed(request)
            }
            .build()

        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}