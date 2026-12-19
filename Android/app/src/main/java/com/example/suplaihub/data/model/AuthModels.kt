package com.example.suplaihub.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name")
    val fullName: String,
    val role: String,
    @SerializedName("company_name")
    val companyName: String? = null,
    val description: String? = null
)

data class UserDto(
    val id: String,
    val email: String,
    @SerializedName("full_name")
    val fullName: String,
    val role: String
)

data class SupplierDto(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("company_name")
    val companyName: String,
    val description: String? = null,
    @SerializedName("category_id")
    val categoryId: String? = null
)

data class AuthData(
    val user: UserDto,
    val supplier: SupplierDto? = null,
    val token: String
)
