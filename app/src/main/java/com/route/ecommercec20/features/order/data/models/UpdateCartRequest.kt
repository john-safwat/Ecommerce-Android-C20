package com.route.ecommercec20.features.order.data.models


import com.google.gson.annotations.SerializedName

data class UpdateCartRequest(
    @SerializedName("count")
    val count: Int?
)