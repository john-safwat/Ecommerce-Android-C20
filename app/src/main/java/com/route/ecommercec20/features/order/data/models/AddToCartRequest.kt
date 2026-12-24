package com.route.ecommercec20.features.order.data.models


import com.google.gson.annotations.SerializedName

data class AddToCartRequest(
    @SerializedName("productId")
    val productId: String?
)