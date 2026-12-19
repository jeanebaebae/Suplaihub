package com.example.suplaihub.data.api

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.suplaihub.data.model.ApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    // Port default sesuai backend/src/server.ts (process.env.PORT || 3000)
    const val BASE_URL = "http://127.0.0.1:3000/"

    private val gson = Gson()

    @Volatile
    private var retrofit: Retrofit? = null

    fun getRetrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            retrofit ?: buildRetrofit(context.applicationContext).also { retrofit = it }
        }
    }

    fun getAuthApiService(context: Context): AuthApiService {
        return getRetrofit(context).create(AuthApiService::class.java)
    }

    fun getUserApiService(context: Context): UserApiService {
        return getRetrofit(context).create(UserApiService::class.java)
    }

    fun getProductApiService(context: Context): ProductApiService {
        return getRetrofit(context).create(ProductApiService::class.java)
    }

    fun getCartApiService(context: Context): CartApiService {
        return getRetrofit(context).create(CartApiService::class.java)
    }

    private fun buildRetrofit(appContext: Context): Retrofit {
        val isDebuggable = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (isDebuggable) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val sessionManager = SessionManager(appContext)
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun parseErrorMessage(response: Response<*>, fallback: String = "Terjadi kesalahan"): String {
        val errorBody = response.errorBody()?.string()
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = gson.fromJson(errorBody, ApiResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun <T> safeApiCall(
        requireData: Boolean = true,
        call: suspend () -> Response<ApiResponse<T>>
    ): Result<ApiResponse<T>> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.status == "success" && (!requireData || body.data != null)) {
                    Result.success(body)
                } else {
                    val message = body?.message?.takeIf { it.isNotBlank() }
                        ?: "Response server tidak valid"
                    Result.failure(Exception(message))
                }
            } else {
                val message = parseErrorMessage(
                    response,
                    fallback = "Permintaan gagal (kode ${response.code()})"
                )
                Result.failure(Exception(message))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi backend."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga"))
        }
    }
}
