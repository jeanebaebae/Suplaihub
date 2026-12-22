package com.example.suplaihub.data.model

import com.google.gson.annotations.SerializedName

data class CartProductDto(
    val id: String,
    val name: String,
    val price: Double,
    val stock: Int,
    val unit: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val suppliers: SupplierNameDto? = null
)

data class CartItemDto(
    val id: String,
    val quantity: Int,
    val products: CartProductDto? = null
)

data class CartDataDto(
    @SerializedName("cart_id")
    val cartId: String,
    val items: List<CartItemDto> = emptyList()
)

data class AddToCartRequest(
    @SerializedName("product_id")
    val productId: String,
    val quantity: Int
)

data class UpdateCartQtyRequest(
    val quantity: Int
)

data class CartItemResultDto(
    val id: String,
    @SerializedName("cart_id")
    val cartId: String,
    @SerializedName("product_id")
    val productId: String,
    val quantity: Int
)
