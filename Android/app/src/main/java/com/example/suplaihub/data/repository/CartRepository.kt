package com.example.suplaihub.data.repository

import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.CartApiService
import com.example.suplaihub.data.model.AddToCartRequest
import com.example.suplaihub.data.model.ApiResponse
import com.example.suplaihub.data.model.CartDataDto
import com.example.suplaihub.data.model.CartItemResultDto
import com.example.suplaihub.data.model.UpdateCartQtyRequest

class CartRepository(private val cartApiService: CartApiService) {

    suspend fun getCart(): Result<ApiResponse<CartDataDto>> {
        return ApiClient.safeApiCall { cartApiService.getCart() }
    }

    suspend fun addToCart(productId: String, quantity: Int): Result<ApiResponse<CartItemResultDto>> {
        return ApiClient.safeApiCall {
            cartApiService.addToCart(AddToCartRequest(productId = productId, quantity = quantity))
        }
    }

    suspend fun updateQuantity(cartItemId: String, quantity: Int): Result<ApiResponse<CartItemResultDto>> {
        return ApiClient.safeApiCall {
            cartApiService.updateItemQuantity(cartItemId, UpdateCartQtyRequest(quantity = quantity))
        }
    }

    suspend fun deleteItem(cartItemId: String): Result<ApiResponse<Unit>> {
        return ApiClient.safeApiCall(requireData = false) {
            cartApiService.deleteCartItem(cartItemId)
        }
    }

    suspend fun checkout(): Result<ApiResponse<Unit>> {
        return ApiClient.safeApiCall(requireData = false) {
            cartApiService.checkout()
        }
    }
}
