package com.example.suplaihub.data.api

import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.ProfileDto
import com.example.suplaihub.data.model.UpdateProfileData
import com.example.suplaihub.data.model.UpdateProfileRequest
import com.example.suplaihub.data.model.UploadAvatarData
import com.example.suplaihub.data.model.UploadAvatarRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface UserApiService {

    @GET("api/users/me")
    suspend fun getProfile(): Response<ApiResponse<ProfileDto>>

    @PUT("api/users/me")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ApiResponse<UpdateProfileData>>

    @POST("api/users/me/avatar")
    suspend fun uploadAvatar(
        @Body request: UploadAvatarRequest
    ): Response<ApiResponse<UploadAvatarData>>
}
