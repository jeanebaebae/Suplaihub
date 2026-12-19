package com.example.suplaihub.data.repository

import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.AuthApiService
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.AuthData
import com.example.suplaihub.data.model.LoginRequest
import com.example.suplaihub.data.model.RegisterRequest
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): Result<ApiResponse<AuthData>> {
        return executeAuthCall {
            authApiService.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: String,
        companyName: String? = null,
        description: String? = null
    ): Result<ApiResponse<AuthData>> {
        return executeAuthCall {
            authApiService.register(
                RegisterRequest(
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim(),
                    role = role.trim().lowercase(),
                    companyName = companyName?.trim()?.takeIf { it.isNotEmpty() },
                    description = description?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    private suspend fun executeAuthCall(
        call: suspend () -> Response<ApiResponse<AuthData>>
    ): Result<ApiResponse<AuthData>> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                val authData = body?.data
                if (body != null && body.status == "success" && authData != null) {
                    sessionManager.saveSession(
                        token = authData.token,
                        userId = authData.user.id,
                        email = authData.user.email,
                        fullName = authData.user.fullName,
                        role = authData.user.role
                    )
                    Result.success(body)
                } else {
                    val message = body?.message?.takeIf { it.isNotBlank() }
                        ?: "Response server tidak valid"
                    Result.failure(Exception(message))
                }
            } else {
                val message = ApiClient.parseErrorMessage(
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
