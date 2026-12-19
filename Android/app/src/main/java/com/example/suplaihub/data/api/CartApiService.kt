package com.example.suplaihub.data.api

import com.example.suplaihub.data.model.AddToCartRequest
import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.CartDataDto
import com.example.suplaihub.data.model.CartItemResultDto
import com.example.suplaihub.data.model.UpdateCartQtyRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CartApiService {

    @GET("api/cart")
    suspend fun getCart(): Response<ApiResponse<CartDataDto>>

    @POST("api/cart/add")
    suspend fun addToCart(
        @Body request: AddToCartRequest
    ): Response<ApiResponse<CartItemResultDto>>

    @PUT("api/cart/item/{id}")
    suspend fun updateItemQuantity(
        @Path("id") cartItemId: String,
        @Body request: UpdateCartQtyRequest
    ): Response<ApiResponse<CartItemResultDto>>

    @DELETE("api/cart/item/{id}")
    suspend fun deleteCartItem(
        @Path("id") cartItemId: String
    ): Response<ApiResponse<Unit>>

    @POST("api/cart/checkout")
    suspend fun checkout(): Response<ApiResponse<Unit>>
}
