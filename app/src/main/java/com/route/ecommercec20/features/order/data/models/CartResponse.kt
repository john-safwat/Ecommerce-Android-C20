package com.route.ecommercec20.features.order.data.models


import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class CartResponse(
    @SerializedName("cartId")
    val cartId: String?,
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("numOfCartItems")
    val numOfCartItems: Int?,
    @SerializedName("status")
    val status: String?
) {
    data class Data(
        @SerializedName("cartOwner")
        val cartOwner: String?,
        @SerializedName("createdAt")
        val createdAt: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("products")
        val products: List<CartProductResponse?>?,
        @SerializedName("totalCartPrice")
        val totalCartPrice: Int?,
        @SerializedName("updatedAt")
        val updatedAt: String?,
    ) {
        data class CartProductResponse(
            @SerializedName("count")
            val count: Int?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("price")
            val price: Int?,
            @SerializedName("product")
            val product: JsonElement?
        )
    }
}