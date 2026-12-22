package com.example.suplaihub.data.api

import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.CategoryDto
import com.example.suplaihub.data.model.CreateProductRequest
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.model.UpdateProductRequest
import com.example.suplaihub.data.model.UploadProductImageData
import com.example.suplaihub.data.model.UploadProductImageRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProductApiService {

    @GET("api/products")
    suspend fun getProducts(): Response<ApiResponse<List<ProductDto>>>

    @GET("api/products/categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>

    @GET("api/products/my-products")
    suspend fun getMyProducts(): Response<ApiResponse<List<ProductDto>>>

    @POST("api/products/upload-image")
    suspend fun uploadProductImage(
        @Body request: UploadProductImageRequest
    ): Response<ApiResponse<UploadProductImageData>>

    @POST("api/products")
    suspend fun addProduct(
        @Body request: CreateProductRequest
    ): Response<ApiResponse<ProductDto>>

    @PUT("api/products/{id}")
    suspend fun editProduct(
        @Path("id") productId: String,
        @Body request: UpdateProductRequest
    ): Response<ApiResponse<ProductDto>>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(
        @Path("id") productId: String
    ): Response<ApiResponse<Unit>>
}
