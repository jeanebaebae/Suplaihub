package com.example.suplaihub.data.repository

import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.UserApiService
import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.ProfileDto
import com.example.suplaihub.data.model.UpdateProfileData
import com.example.suplaihub.data.model.UpdateProfileRequest
import com.example.suplaihub.data.model.UploadAvatarData
import com.example.suplaihub.data.model.UploadAvatarRequest

class UserRepository(private val userApiService: UserApiService) {

    suspend fun getProfile(): Result<ApiResponse<ProfileDto>> {
        return ApiClient.safeApiCall { userApiService.getProfile() }
    }

    suspend fun updateProfile(
        fullName: String? = null,
        address: String? = null,
        companyName: String? = null,
        description: String? = null
    ): Result<ApiResponse<UpdateProfileData>> {
        return ApiClient.safeApiCall {
            userApiService.updateProfile(
                UpdateProfileRequest(
                    fullName = fullName?.trim()?.takeIf { it.isNotEmpty() },
                    address = address?.trim()?.takeIf { it.isNotEmpty() },
                    companyName = companyName?.trim()?.takeIf { it.isNotEmpty() },
                    description = description?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun uploadAvatar(
        imageBase64: String,
        mimeType: String,
        fileName: String? = null
    ): Result<ApiResponse<UploadAvatarData>> {
        return ApiClient.safeApiCall {
            userApiService.uploadAvatar(
                UploadAvatarRequest(
                    imageBase64 = imageBase64,
                    mimeType = mimeType,
                    fileName = fileName
                )
            )
        }
    }
}
