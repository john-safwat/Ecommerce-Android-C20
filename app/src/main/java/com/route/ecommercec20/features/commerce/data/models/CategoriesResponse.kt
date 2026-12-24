package com.route.ecommercec20.features.commerce.data.models


import com.google.gson.annotations.SerializedName

data class CategoriesResponse(
    @SerializedName("data")
    val data: List<CategoryDto?>?,
    @SerializedName("results")
    val results: Int?
) {
    data class CategoryDto(
        @SerializedName("createdAt")
        val createdAt: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("name")
        val name: String?,
        @SerializedName("slug")
        val slug: String?,
        @SerializedName("updatedAt")
        val updatedAt: String?
    )
}