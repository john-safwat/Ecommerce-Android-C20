package com.route.ecommercec20.features.commerce.data.models

import com.google.gson.annotations.SerializedName

data class ProductDetailsResponse(
    @SerializedName("data")
    val data: Data? = null,
) {
    data class Data(
        @SerializedName("_id")
        val mongoId: String? = null,
        @SerializedName("id")
        val id: String? = null,
        @SerializedName("title")
        val title: String? = null,
        @SerializedName("slug")
        val slug: String? = null,
        @SerializedName("description")
        val description: String? = null,
        @SerializedName("price")
        val price: Double? = null,
        @SerializedName("priceAfterDiscount")
        val priceAfterDiscount: Double? = null,
        @SerializedName("imageCover")
        val imageCover: String? = null,
        @SerializedName("images")
        val images: List<String?>? = null,
        @SerializedName("ratingsAverage")
        val ratingsAverage: Double? = null,
        @SerializedName("ratingsQuantity")
        val ratingsQuantity: Int? = null,
        @SerializedName("sold")
        val sold: Long? = null,
        @SerializedName("quantity")
        val quantity: Int? = null,
        @SerializedName("category")
        val category: ProductsResponse.Data.Category? = null,
        @SerializedName("brand")
        val brand: ProductsResponse.Data.Brand? = null,
    )
}
