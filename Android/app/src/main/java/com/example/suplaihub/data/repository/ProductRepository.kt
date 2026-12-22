package com.example.suplaihub.data.repository

import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.ProductApiService
import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.CategoryDto
import com.example.suplaihub.data.model.CreateProductRequest
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.model.UpdateProductRequest
import com.example.suplaihub.data.model.UploadProductImageData
import com.example.suplaihub.data.model.UploadProductImageRequest

class ProductRepository(private val productApiService: ProductApiService) {

    suspend fun getProducts(): Result<ApiResponse<List<ProductDto>>> {
        return ApiClient.safeApiCall { productApiService.getProducts() }
    }

    suspend fun getCategories(): Result<ApiResponse<List<CategoryDto>>> {
        return ApiClient.safeApiCall { productApiService.getCategories() }
    }

    suspend fun getMyProducts(): Result<ApiResponse<List<ProductDto>>> {
        return ApiClient.safeApiCall { productApiService.getMyProducts() }
    }

    suspend fun uploadProductImage(
        imageBase64: String,
        mimeType: String,
        fileName: String? = null
    ): Result<ApiResponse<UploadProductImageData>> {
        return ApiClient.safeApiCall {
            productApiService.uploadProductImage(
                UploadProductImageRequest(
                    imageBase64 = imageBase64,
                    mimeType = mimeType,
                    fileName = fileName
                )
            )
        }
    }

    suspend fun addProduct(
        categoryId: String?,
        name: String,
        description: String? = null,
        price: Double,
        stock: Int,
        unit: String? = null,
        imageUrl: String? = null
    ): Result<ApiResponse<ProductDto>> {
        return ApiClient.safeApiCall {
            productApiService.addProduct(
                CreateProductRequest(
                    categoryId = categoryId,
                    name = name.trim(),
                    description = description?.trim()?.takeIf { it.isNotEmpty() },
                    price = price,
                    stock = stock,
                    unit = unit?.trim()?.takeIf { it.isNotEmpty() },
                    imageUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun editProduct(
        productId: String,
        request: UpdateProductRequest
    ): Result<ApiResponse<ProductDto>> {
        return ApiClient.safeApiCall { productApiService.editProduct(productId, request) }
    }

    suspend fun deleteProduct(productId: String): Result<ApiResponse<Unit>> {
        return ApiClient.safeApiCall(requireData = false) {
            productApiService.deleteProduct(productId)
        }
    }
}
