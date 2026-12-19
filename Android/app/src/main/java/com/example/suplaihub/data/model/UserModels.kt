package com.example.suplaihub.data.model

import com.google.gson.annotations.SerializedName

data class ProfileDto(
    val id: String,
    val email: String,
    @SerializedName("full_name")
    val fullName: String,
    val phone: String? = null,
    val address: String? = null,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("full_name")
    val fullName: String? = null,
    val address: String? = null,
    @SerializedName("company_name")
    val companyName: String? = null,
    val description: String? = null
)

data class UpdateProfileData(
    val user: UserDto,
    val supplier: SupplierDto? = null
)
