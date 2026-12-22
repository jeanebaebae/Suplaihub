package com.example.suplaihub.data.model

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    val id: String,
    val name: String,
    val slug: String? = null
)

data class CategoryNameDto(
    val name: String
)

data class UserAddressDto(
    @SerializedName("full_name")
    val fullName: String? = null,
    val address: String? = null,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null
)

data class SupplierNameDto(
    val users: UserAddressDto? = null
)

data class ProductDto(
    val id: String,
    @SerializedName("supplier_id")
    val supplierId: String,
    @SerializedName("category_id")
    val categoryId: String? = null,
    val name: String,
    val description: String? = null,
    val price: Double,
    val stock: Int,
    val unit: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("is_active")
    val isActive: Boolean = true,
    @SerializedName("created_at")
    val createdAt: String? = null,
    val categories: CategoryNameDto? = null,
    val suppliers: SupplierNameDto? = null
)

data class CreateProductRequest(
    @SerializedName("category_id")
    val categoryId: String? = null,
    val name: String,
    val description: String? = null,
    val price: Double,
    val stock: Int,
    val unit: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null
)

data class UpdateProductRequest(
    @SerializedName("category_id")
    val categoryId: String? = null,
    val name: String? = null,
    val description: String? = null,
    val price: Double? = null,
    val stock: Int? = null,
    val unit: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("is_active")
    val isActive: Boolean? = null
)

data class UploadProductImageRequest(
    @SerializedName("image_base64")
    val imageBase64: String,
    @SerializedName("mime_type")
    val mimeType: String,
    @SerializedName("file_name")
    val fileName: String? = null
)

data class UploadProductImageData(
    @SerializedName("image_url")
    val imageUrl: String,
    @SerializedName("full_url")
    val fullUrl: String
)
